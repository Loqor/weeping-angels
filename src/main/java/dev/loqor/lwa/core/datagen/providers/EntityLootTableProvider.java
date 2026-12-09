package dev.loqor.lwa.core.datagen.providers;

import dev.loqor.lwa.LoqorsWeepingAngels;
import dev.loqor.lwa.core.LWAItemTags;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableProvider;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextType;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.loot.entry.TagEntry;
import net.minecraft.util.Identifier;

import java.util.function.BiConsumer;

public class EntityLootTableProvider extends SimpleFabricLootTableProvider {

    public EntityLootTableProvider(FabricDataOutput output, LootContextType lootContextType) {
        super(output, lootContextType);
    }

    @Override
    public void accept(BiConsumer<Identifier, LootTable.Builder> exporter) {
        exporter.accept(LoqorsWeepingAngels.id("entities/weeping_angel"),
                new LootTable.Builder().type(LootContextTypes.ENTITY)
                .pool(LootPool.builder().with(TagEntry.expandBuilder(LWAItemTags.ANGEL_DROPS))
                        .build()));
    }
}
