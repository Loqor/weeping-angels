package dev.loqor.lwa.core;

import dev.loqor.lwa.LoqorsWeepingAngels;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;

public class LWAItemTags {
    public static final TagKey<Item> ANGEL_DROPS = TagKey.of(RegistryKeys.ITEM, LoqorsWeepingAngels.id("angel_drops"));
}
