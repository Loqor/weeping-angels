package dev.loqor.lwa.config;

import dev.loqor.lwa.LoqorsWeepingAngels;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.autogen.*;
import dev.isxander.yacl3.config.v2.api.autogen.Boolean;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import dev.isxander.yacl3.platform.YACLPlatform;

public class LWAServerConfig {

    public static final String CATEGORY = "server";
    public static final String AIT_CATEGORY = "ait";

    public static final ConfigClassHandler<LWAServerConfig> INSTANCE = ConfigClassHandler.createBuilder(LWAServerConfig.class)
            .id(YACLPlatform.rl(LoqorsWeepingAngels.MOD_ID, "server"))
            .serializer(config -> GsonConfigSerializerBuilder.create(config)
                    .setPath(YACLPlatform.getConfigDir().resolve("loqors-weeping-angels-server.json5"))
                    .setJson5(true)
                    .build())
            .build();

    @AutoGen(category = CATEGORY)
    @Boolean(formatter = Boolean.Formatter.YES_NO, colored = true)
    @CustomDescription("Enable or disable the Angel's teleporting of players, and force neck-snapping every time. Default is true.")
    @SerialEntry public boolean shouldTeleportOnAttack = true;

    @AutoGen(category = CATEGORY)
    @IntField(min = 1)
    @CustomDescription("The spawn rate of angels in the world. This is a spawn weight: higher values mean more spawns relative to other monsters. Default 5 is recommended.")
    @SerialEntry public int angelSpawnRate = 5;

    @AutoGen(category = CATEGORY)
    @DoubleField(min = 0.1D)
    @CustomDescription("The speed of the angels. Default is 0.7D.")
    @SerialEntry public double angelSpeed = 0.7d;

    @AutoGen(category = CATEGORY)
    @DoubleField(min = 1.0D, max = 90.0D)
    @CustomDescription("Maximum angle in degrees within which a player's gaze freezes an angel. Lower = tighter cone, harder to freeze. Default is 30.")
    @SerialEntry public double angelGazeAngleDegrees = 30.0D;

    @AutoGen(category = AIT_CATEGORY)
    @Boolean(formatter = Boolean.Formatter.YES_NO, colored = true)
    @CustomDescription("Whether angels seek out TARDISes, surround them, set off their alarms and drain their power. Default is true.")
    @SerialEntry public boolean angelsTargetTardises = true;

    @AutoGen(category = AIT_CATEGORY)
    @IntField(min = 4, max = 128)
    @CustomDescription("How far away, in blocks, an angel can sense a TARDIS exterior. Default is 32.")
    @SerialEntry public int angelTardisSearchRange = 32;

    @AutoGen(category = AIT_CATEGORY)
    @IntField(min = 1, max = 1200)
    @CustomDescription("How often, in ticks, an idle angel looks for a TARDIS. Lower is more responsive but costs more. Default is 40.")
    @SerialEntry public int angelTardisSearchIntervalTicks = 40;

    @AutoGen(category = AIT_CATEGORY)
    @DoubleField(min = 0.0D)
    @CustomDescription("Artron drained per second by each angel surrounding a TARDIS. A full TARDIS holds 50000. Default is 10.")
    @SerialEntry public double angelTardisDrainPerSecond = 10.0D;

    @AutoGen(category = AIT_CATEGORY)
    @DoubleField(min = 0.0D)
    @CustomDescription("Multiplier on the drain for angels at a console inside the TARDIS. Default is 3.")
    @SerialEntry public double angelTardisInsideDrainMultiplier = 3.0D;

    @AutoGen(category = AIT_CATEGORY)
    @IntField(min = 1, max = 4)
    @CustomDescription("Maximum angels surrounding a TARDIS, one per side. Default is 4.")
    @SerialEntry public int angelTardisMaxSurrounding = 4;

    @AutoGen(category = AIT_CATEGORY)
    @IntField(min = 0, max = 32)
    @CustomDescription("Maximum angels inside a TARDIS at once. 0 stops them entering at all. Default is 4.")
    @SerialEntry public int angelTardisMaxInside = 4;

    @AutoGen(category = AIT_CATEGORY)
    @DoubleField(min = 1.0D, max = 8.0D)
    @CustomDescription("How close, in blocks, an angel must be to a console to drain it. Default is 2.5.")
    @SerialEntry public double angelTardisConsoleReach = 2.5D;

    @AutoGen(category = AIT_CATEGORY)
    @DoubleField(min = 0.1D, max = 2.0D)
    @CustomDescription("Walk speed multiplier for angels heading to a TARDIS or console. Default is 0.8.")
    @SerialEntry public double angelTardisWalkSpeed = 0.8D;

    @AutoGen(category = AIT_CATEGORY)
    @DoubleField(min = 0.0D, max = 64.0D)
    @CustomDescription("If a player comes within this many blocks, an angel abandons the TARDIS to hunt them. Default is 8.")
    @SerialEntry public double angelTardisPlayerAggroRange = 8.0D;

    @AutoGen(category = AIT_CATEGORY)
    @IntField(min = 1, max = 72000)
    @CustomDescription("Ticks an angel keeps trying to reach a spot it can't path to before giving up. Default is 200.")
    @SerialEntry public int angelTardisGiveUpTicks = 200;

    @AutoGen(category = AIT_CATEGORY)
    @IntField(min = 0, max = 72000)
    @CustomDescription("Ticks an angel waits after giving up before looking for a TARDIS again. Default is 400.")
    @SerialEntry public int angelTardisRetryCooldownTicks = 400;

    @AutoGen(category = AIT_CATEGORY)
    @IntField(min = 1, max = 72000)
    @CustomDescription("Minimum ticks between angels re-triggering a TARDIS's alarm. Default is 60.")
    @SerialEntry public int angelTardisAlarmIntervalTicks = 60;
}
