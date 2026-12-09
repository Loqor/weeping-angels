package dev.loqor.lwa.core.datagen;

import dev.loqor.lwa.core.LWAEntities;
import dev.loqor.lwa.core.LWAItemTags;
import dev.loqor.lwa.core.LWAItems;
import dev.amble.lib.datagen.lang.AmbleLanguageProvider;
import dev.amble.lib.datagen.lang.LanguageType;
import dev.amble.lib.datagen.sound.AmbleSoundProvider;
import dev.loqor.lwa.core.datagen.providers.EntityLootTableProvider;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.item.Items;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;

public class LoqorsWeepingAngelsDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
		generateENUSLanguage(pack);
		generateSoundData(pack);
		generateItemTags(pack);
		addLootTableProvider(pack);
	}

	public void generateENUSLanguage(FabricDataGenerator.Pack pack) {
		pack.addProvider(
				((output, registriesFuture) -> addEnglishTranslations(output, LanguageType.EN_US)));
	}

	public void generateSoundData(FabricDataGenerator.Pack pack) {
		pack.addProvider((((output, registriesFuture) -> new AmbleSoundProvider(output))));
	}

	public AmbleLanguageProvider addEnglishTranslations(FabricDataOutput output,
														LanguageType languageType) {
		AmbleLanguageProvider provider = new AmbleLanguageProvider(output, languageType);

		provider.addTranslation(LWAItems.ANGEL_SPAWNER_ITEM, "Angel Spawner");
		provider.addTranslation(LWAEntities.WEEPING_ANGEL.getTranslationKey(), "Weeping Angel");
		provider.addTranslation("death.attack.angel_neck_snap_damage_type.player", "%1$s had their neck snapped by a Weeping Angel!");

		// YACL Config Translations
		provider.addTranslation("text.loqors-weeping-angels.config.title", "Loqor's Weeping Angels Options");
		provider.addTranslation("text.loqors-weeping-angels.config.categories", "Categories");
		provider.addTranslation("category.loqors-weeping-angels.config.client", "Client Options");
		provider.addTranslation("category.loqors-weeping-angels.config.server", "Server Options");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:client.category.client", "Client Options");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:server.category.server", "Server Options");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:client.doScreenEffects", "Do Screen Effects");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:client.dangerEffectDistance", "Danger Effect Distance");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:client.doHeartbeat", "Heartbeat Sound");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:client.heartbeatDistance", "Heartbeat Distance");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:client.heartbeatVolume", "Heartbeat Volume");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:client.dynamicEyeIntensity", "Dynamic Eye Intensity");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:client.eyeAnchor", "Eye Anchor");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:client.eyeScale", "Eye Scale");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:server.angelSpawnRate", "Angel Spawn Rate");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:server.angelGazeAngleDegrees", "Angel Gaze Angle (Degrees)");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:server.angelsTargetTardises", "Angels Target TARDISes");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:server.angelTardisSearchRange", "TARDIS Search Range");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:server.angelTardisDrainPerSecond", "TARDIS Drain Per Second");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:server.angelTardisPlayerAggroRange", "TARDIS Player Aggro Range");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:server.category.ait", "AIT (TARDIS) Options");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:server.angelTardisSearchIntervalTicks", "TARDIS Search Interval (Ticks)");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:server.angelTardisInsideDrainMultiplier", "Inside Drain Multiplier");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:server.angelTardisMaxSurrounding", "Max Angels Surrounding");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:server.angelTardisMaxInside", "Max Angels Inside");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:server.angelTardisConsoleReach", "Console Reach");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:server.angelTardisWalkSpeed", "TARDIS Walk Speed");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:server.angelTardisGiveUpTicks", "Give Up After (Ticks)");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:server.angelTardisRetryCooldownTicks", "Retry Cooldown (Ticks)");
		provider.addTranslation("yacl3.config.loqors-weeping-angels:server.angelTardisAlarmIntervalTicks", "Alarm Interval (Ticks)");
		return provider;
	}

	public void generateItemTags(FabricDataGenerator.Pack pack) {
		pack.addProvider(this::addItemTags);
	}

	public FabricTagProvider.ItemTagProvider addItemTags(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> completableFuture) {
        return new FabricTagProvider.ItemTagProvider(output, completableFuture) {
            @Override
            protected void configure(RegistryWrapper.WrapperLookup arg) {
                this.getOrCreateTagBuilder(LWAItemTags.ANGEL_DROPS)
				.add(Items.STONE)
				.add(Items.COBBLESTONE)
				.add(Items.STONE_BRICKS)
				.add(Items.MOSSY_COBBLESTONE)
				.add(Items.DEEPSLATE)
				.add(Items.DEEPSLATE_BRICKS)
				.add(Items.DEEPSLATE_TILES)
				.add(Items.OAK_SAPLING) // THE ANGELS ARE FULL OF FORESTS - Loqor
				.add(Items.COBBLED_DEEPSLATE)
				.add(Items.ANDESITE)
				.add(Items.POLISHED_ANDESITE)
				.add(Items.GRANITE)
				.add(Items.POLISHED_GRANITE)
				.add(Items.DIORITE)
				.add(Items.POLISHED_DIORITE);
            }
        };
	}

	public void addLootTableProvider(FabricDataGenerator.Pack pack) {
		pack.addProvider((output, _e) -> new EntityLootTableProvider(output, LootContextTypes.ENTITY));
	}
}
