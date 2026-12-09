package dev.loqor.lwa.core.compat.ait;

import dev.amble.ait.api.tardis.link.v2.TardisRef;
import dev.amble.ait.core.blockentities.ExteriorBlockEntity;
import dev.amble.ait.core.blocks.ExteriorBlock;
import dev.amble.ait.core.tardis.ServerTardis;
import dev.amble.ait.core.tardis.handler.DoorHandler;
import dev.amble.ait.core.tardis.handler.FuelHandler;
import dev.amble.ait.core.tardis.handler.ServerAlarmHandler;
import dev.amble.ait.core.tardis.handler.travel.TravelHandlerBase;
import dev.amble.ait.core.tardis.util.TardisUtil;
import dev.amble.ait.core.world.TardisServerWorld;
import dev.loqor.lwa.LoqorsWeepingAngels;
import dev.loqor.lwa.config.LWAServerConfig;
import dev.loqor.lwa.core.LWAEntities;
import dev.loqor.lwa.core.entities.WeepingAngelEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.ai.brain.BlockPosLookTarget;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.WalkTarget;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationPropertyHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class AngelTardisBehaviour {

    private static final int SIDES = 4;

    private static final double SLOT_DISTANCE = 1.5;
    private static final double ARRIVE_DISTANCE_SQ = 0.75 * 0.75;
    private static final double DOOR_REACH_SQ = 1.5 * 1.5;

    private static final Map<UUID, WeepingAngelEntity[]> SLOTS = new HashMap<>();
    private static final Map<UUID, Long> LAST_ALARM = new HashMap<>();

    private AngelTardisBehaviour() {
    }

    private static LWAServerConfig config() {
        return LoqorsWeepingAngels.CONFIG;
    }

    public static void init() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            SLOTS.clear();
            LAST_ALARM.clear();
        });
    }

    public static boolean tick(WeepingAngelEntity angel) {
        LWAServerConfig config = LoqorsWeepingAngels.CONFIG;

        if (!config.angelsTargetTardises || !(angel.getWorld() instanceof ServerWorld world) || angel.isAiDisabled()) {
            release(angel);
            return false;
        }

        if (hasPlayerNearby(angel, world, config.angelTardisPlayerAggroRange)) {
            release(angel);
            return false;
        }

        boolean busy = world instanceof TardisServerWorld interior
                ? tickInside(angel, interior)
                : tickOutside(angel, world, config);

        if (busy) {
            angel.getBrain().forget(MemoryModuleType.ATTACK_TARGET);
        }

        return busy;
    }

    private static boolean tickOutside(WeepingAngelEntity angel, ServerWorld world, LWAServerConfig config) {
        Exterior found = resolveTarget(angel, world, config.angelTardisSearchRange);

        if (found == null) {
            release(angel);
            return false;
        }

        if (gaveUp(angel, world)) {
            release(angel);
            angel.tardisRetryAt = world.getTime() + config().angelTardisRetryCooldownTicks;
            return false;
        }

        ServerTardis tardis = found.tardis();
        BlockPos exterior = found.pos();
        Vec3d center = Vec3d.ofBottomCenter(exterior);
        Vec3d out = found.out();

        if (canEnter(tardis)) {
            freeSlot(angel);
            angel.tardisFacing = null;

            BlockPos front = slotPos(exterior, out);

            if (horizontalDistanceSq(angel, front) < DOOR_REACH_SQ && Math.abs(angel.getY() - front.getY()) < 1.5) {
                DoorHandler door = tardis.door();

                if (!door.isOpen())
                    door.openDoors();

                if (angel.isNotStone())
                    TardisUtil.teleportInside(tardis, angel);

                return true;
            }

            walkTo(angel, front, 1);
            return true;
        }

        Vec3d[] sides = sides(out);
        int slot = claimSlot(angel, world, tardis, exterior, sides);

        if (slot < 0) {
            release(angel);
            return false;
        }

        BlockPos target = slotPos(exterior, sides[slot]);

        if (horizontalDistanceSq(angel, target) < ARRIVE_DISTANCE_SQ && Math.abs(angel.getY() - target.getY()) < 1.5) {
            angel.tardisFacing = center;
            angel.getBrain().forget(MemoryModuleType.WALK_TARGET);
            drain(tardis, config.angelTardisDrainPerSecond, angel);
            return true;
        }

        angel.tardisFacing = null;
        walkTo(angel, target, 0);
        return true;
    }

    private record Exterior(ServerTardis tardis, BlockPos pos, Vec3d out) {
    }

    @Nullable private static Exterior resolveTarget(WeepingAngelEntity angel, ServerWorld world, int range) {
        if (angel.tardisExterior != null) {
            Exterior current = inRange(angel, angel.tardisExterior, range) ? exteriorAt(world, angel.tardisExterior) : null;

            if (current != null) {
                angel.tardisTarget = current.tardis().getUuid();
                return current;
            }

            release(angel);
        }

        if (world.getTime() < angel.tardisRetryAt || (angel.age + angel.getId()) % config().angelTardisSearchIntervalTicks != 0)
            return null;

        Exterior best = null;
        double bestDist = Double.MAX_VALUE;
        double rangeSq = (double) range * range;

        int minX = ChunkSectionPos.getSectionCoord(angel.getBlockX() - range);
        int maxX = ChunkSectionPos.getSectionCoord(angel.getBlockX() + range);
        int minZ = ChunkSectionPos.getSectionCoord(angel.getBlockZ() - range);
        int maxZ = ChunkSectionPos.getSectionCoord(angel.getBlockZ() + range);

        for (int cx = minX; cx <= maxX; cx++) {
            for (int cz = minZ; cz <= maxZ; cz++) {
                WorldChunk chunk = world.getChunkManager().getWorldChunk(cx, cz);

                if (chunk == null)
                    continue;

                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (!(blockEntity instanceof ExteriorBlockEntity))
                        continue;

                    BlockPos pos = blockEntity.getPos();
                    double dist = angel.squaredDistanceTo(Vec3d.ofBottomCenter(pos));

                    if (dist > rangeSq || dist >= bestDist)
                        continue;

                    Exterior exterior = exteriorAt(world, pos);

                    if (exterior == null || (!canEnter(exterior.tardis()) && freeSlots(world, exterior) <= 0))
                        continue;

                    best = exterior;
                    bestDist = dist;
                }
            }
        }

        if (best != null) {
            angel.tardisExterior = best.pos();
            angel.tardisTarget = best.tardis().getUuid();
        }

        return best;
    }

    @Nullable private static Exterior exteriorAt(ServerWorld world, BlockPos pos) {
        if (!world.isChunkLoaded(pos) || !(world.getBlockEntity(pos) instanceof ExteriorBlockEntity exterior))
            return null;

        TardisRef ref = exterior.tardis();

        if (ref == null || ref.isEmpty())
            return null;

        ServerTardis tardis = ref.get().asServer();

        if (tardis.isRemoved() || tardis.travel().getState() != TravelHandlerBase.State.LANDED || tardis.siege().isActive())
            return null;

        BlockState state = exterior.getCachedState();

        if (!state.contains(ExteriorBlock.ROTATION))
            return null;

        return new Exterior(tardis, pos, facing(state.get(ExteriorBlock.ROTATION)));
    }

    private static boolean inRange(WeepingAngelEntity angel, BlockPos pos, int range) {
        return angel.squaredDistanceTo(Vec3d.ofBottomCenter(pos)) <= (double) range * range;
    }

    private static boolean canEnter(ServerTardis tardis) {
        DoorHandler door = tardis.door();

        if (!door.isOpen() && door.locked())
            return false;

        return countInside(tardis) < config().angelTardisMaxInside;
    }

    private static int countInside(ServerTardis tardis) {
        TardisServerWorld interior = tardis.world();

        if (interior == null)
            return Integer.MAX_VALUE;

        return interior.getEntitiesByType(LWAEntities.WEEPING_ANGEL, WeepingAngelEntity::isAlive).size();
    }

    private static int claimSlot(WeepingAngelEntity angel, ServerWorld world, ServerTardis tardis, BlockPos exterior, Vec3d[] sides) {
        WeepingAngelEntity[] slots = cleanSlots(tardis.getUuid());

        if (angel.tardisSlot >= 0 && slots[angel.tardisSlot] == angel && isStandable(world, slotPos(exterior, sides[angel.tardisSlot])))
            return angel.tardisSlot;

        freeSlot(angel);

        if (occupied(slots) >= config().angelTardisMaxSurrounding)
            return -1;

        int best = -1;
        double bestDist = Double.MAX_VALUE;

        for (int i = 0; i < SIDES; i++) {
            if (slots[i] != null)
                continue;

            BlockPos pos = slotPos(exterior, sides[i]);

            if (!isStandable(world, pos))
                continue;

            double dist = angel.squaredDistanceTo(Vec3d.ofBottomCenter(pos));

            if (dist < bestDist) {
                bestDist = dist;
                best = i;
            }
        }

        if (best >= 0) {
            slots[best] = angel;
            angel.tardisSlot = best;
        }

        return best;
    }

    private static int freeSlots(ServerWorld world, Exterior exterior) {
        WeepingAngelEntity[] slots = cleanSlots(exterior.tardis().getUuid());
        Vec3d[] sides = sides(exterior.out());
        int free = 0;

        for (int i = 0; i < SIDES; i++) {
            if (slots[i] == null && isStandable(world, slotPos(exterior.pos(), sides[i])))
                free++;
        }

        return Math.min(free, config().angelTardisMaxSurrounding - occupied(slots));
    }

    private static int occupied(WeepingAngelEntity[] slots) {
        int count = 0;

        for (WeepingAngelEntity occupant : slots) {
            if (occupant != null)
                count++;
        }

        return count;
    }

    private static WeepingAngelEntity[] cleanSlots(UUID tardis) {
        WeepingAngelEntity[] slots = SLOTS.computeIfAbsent(tardis, id -> new WeepingAngelEntity[SIDES]);

        for (int i = 0; i < slots.length; i++) {
            WeepingAngelEntity occupant = slots[i];

            if (occupant != null && (occupant.isRemoved() || !occupant.isAlive()
                    || !tardis.equals(occupant.tardisTarget) || occupant.tardisSlot != i))
                slots[i] = null;
        }

        return slots;
    }

    private static void freeSlot(WeepingAngelEntity angel) {
        if (angel.tardisTarget != null && angel.tardisSlot >= 0) {
            WeepingAngelEntity[] slots = SLOTS.get(angel.tardisTarget);

            if (slots != null && slots[angel.tardisSlot] == angel)
                slots[angel.tardisSlot] = null;
        }

        angel.tardisSlot = -1;
    }

    private static void release(WeepingAngelEntity angel) {
        if (angel.tardisTarget == null && angel.tardisExterior == null && angel.tardisFacing == null)
            return;

        if (angel.tardisFacing != null && angel.isNotStone())
            angel.setAngelPose(WeepingAngelEntity.AngelPose.MOVING);

        freeSlot(angel);
        angel.tardisTarget = null;
        angel.tardisExterior = null;
        angel.tardisFacing = null;
    }

    private static boolean tickInside(WeepingAngelEntity angel, TardisServerWorld interior) {
        ServerTardis tardis = interior.getTardis();

        if (tardis == null || tardis.isRemoved()) {
            angel.tardisFacing = null;
            return false;
        }

        angel.tardisTarget = tardis.getUuid();
        angel.tardisSlot = -1;

        BlockPos console = nearestConsole(angel, tardis);

        if (console == null) {
            angel.tardisFacing = null;
            return false;
        }

        if (angel.squaredDistanceTo(Vec3d.ofBottomCenter(console)) <= config().angelTardisConsoleReach * config().angelTardisConsoleReach) {
            angel.tardisFacing = Vec3d.ofBottomCenter(console);
            angel.getBrain().forget(MemoryModuleType.WALK_TARGET);
            drain(tardis, config().angelTardisDrainPerSecond * config().angelTardisInsideDrainMultiplier, angel);
            return true;
        }

        angel.tardisFacing = null;
        walkTo(angel, console, 1);
        return true;
    }

    @Nullable private static BlockPos nearestConsole(WeepingAngelEntity angel, ServerTardis tardis) {
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;

        for (BlockPos pos : tardis.getDesktop().getConsolePos()) {
            double dist = angel.squaredDistanceTo(Vec3d.ofBottomCenter(pos));

            if (dist < bestDist) {
                bestDist = dist;
                best = pos;
            }
        }

        return best;
    }

    private static void drain(ServerTardis tardis, double perSecond, WeepingAngelEntity angel) {
        long time = angel.getWorld().getTime();

        if (tardis.alarm().hostilePresence().get() && !tardis.alarm().isEnabled()) {
            Long last = LAST_ALARM.get(tardis.getUuid());

            if (last == null || time - last >= config().angelTardisAlarmIntervalTicks) {
                LAST_ALARM.put(tardis.getUuid(), time);
                tardis.alarm().enable(ServerAlarmHandler.AlarmType.HOSTILE_PRESENCE);
            }
        }

        if (perSecond <= 0 || (angel.age + angel.getId()) % 20 != 0)
            return;

        FuelHandler fuel = tardis.fuel();

        if (fuel.getCurrentFuel() > 0)
            fuel.setCurrentFuel(fuel.getCurrentFuel() - perSecond);

        if (fuel.getCurrentFuel() <= 0 && fuel.hasPower())
            fuel.disablePower();
    }

    private static void walkTo(WeepingAngelEntity angel, BlockPos pos, int completionRange) {
        if (angel.isNotStone() && angel.getAngelPose() != WeepingAngelEntity.AngelPose.MOVING)
            angel.setAngelPose(WeepingAngelEntity.AngelPose.MOVING);

        Optional<WalkTarget> current = angel.getBrain().getOptionalRegisteredMemory(MemoryModuleType.WALK_TARGET);

        if (current.isPresent() && current.get().getLookTarget().getBlockPos().equals(pos))
            return;

        angel.getBrain().remember(MemoryModuleType.WALK_TARGET, new WalkTarget(pos, (float) config().angelTardisWalkSpeed, completionRange));
        angel.getBrain().remember(MemoryModuleType.LOOK_TARGET, new BlockPosLookTarget(pos));
    }

    private static boolean gaveUp(WeepingAngelEntity angel, ServerWorld world) {
        if (angel.tardisFacing != null)
            return false;

        return angel.getBrain().getOptionalRegisteredMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)
                .map(since -> world.getTime() - since > config().angelTardisGiveUpTicks)
                .orElse(false);
    }

    private static boolean hasPlayerNearby(WeepingAngelEntity angel, ServerWorld world, double range) {
        if (range <= 0)
            return false;

        PlayerEntity player = world.getClosestPlayer(angel.getX(), angel.getY(), angel.getZ(), range,
                entity -> entity instanceof PlayerEntity p && angel.canTarget(p)
                        && WeepingAngelEntity.NOT_WEARING_GAZE_DISGUISE_PREDICATE.test(p));

        return player != null;
    }

    private static boolean isStandable(ServerWorld world, BlockPos pos) {
        return world.getBlockState(pos).getCollisionShape(world, pos).isEmpty()
                && world.getBlockState(pos.up()).getCollisionShape(world, pos.up()).isEmpty();
    }

    private static Vec3d facing(int rotation) {
        float rad = RotationPropertyHelper.toDegrees(rotation) * MathHelper.RADIANS_PER_DEGREE;
        return new Vec3d(MathHelper.sin(rad), 0, -MathHelper.cos(rad));
    }

    private static Vec3d[] sides(Vec3d out) {
        Vec3d side = new Vec3d(-out.z, 0, out.x);
        return new Vec3d[]{out, side, out.negate(), side.negate()};
    }

    private static BlockPos slotPos(BlockPos exterior, Vec3d dir) {
        return BlockPos.ofFloored(exterior.getX() + 0.5 + dir.x * SLOT_DISTANCE, exterior.getY(),
                exterior.getZ() + 0.5 + dir.z * SLOT_DISTANCE);
    }

    private static double horizontalDistanceSq(WeepingAngelEntity angel, BlockPos pos) {
        double dx = angel.getX() - (pos.getX() + 0.5);
        double dz = angel.getZ() - (pos.getZ() + 0.5);
        return dx * dx + dz * dz;
    }
}
