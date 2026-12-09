package dev.loqor.lwa;

import dev.loqor.lwa.config.LWAServerConfig;
import dev.loqor.lwa.core.LWAEntities;
import dev.loqor.lwa.core.LWAItems;
import dev.loqor.lwa.core.angels.AngelRegistry;
import dev.loqor.lwa.core.compat.ait.AngelTardisBehaviour;
import dev.loqor.lwa.core.entities.WeepingAngelEntity;
import dev.loqor.lwa.core.util.DependencyChecker;
import dev.loqor.lwa.core.world.LWASounds;
import dev.loqor.lwa.core.world.gen.LWASpawns;
import dev.amble.lib.container.RegistryContainer;
import dev.amble.lib.register.AmbleRegistries;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoqorsWeepingAngels implements ModInitializer {
	public static final String MOD_ID = "loqors-weeping-angels";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static Identifier id(String path) {
		return new Identifier(MOD_ID, path);
	}
	public static LWAServerConfig CONFIG;

	@Override
	public void onInitialize() {
		LWAServerConfig.INSTANCE.load();
		CONFIG = LWAServerConfig.INSTANCE.instance();

		LOGGER.info("Loqor's Weeping Angels mod is initializing...");

		// This registers the entity types and item classes
		RegistryContainer.register(LWAEntities.class, MOD_ID);
		RegistryContainer.register(LWAItems.class, MOD_ID);
		AmbleRegistries.getInstance().registerAll(
				AngelRegistry.getInstance()
		);;
		LWASounds.init();

		// This is for spawning the Weeping Angels in different biomes
		LWASpawns.addSpawns();

		registerEntityAttributes();

		if (DependencyChecker.isAITPresent()) {
			AngelTardisBehaviour.init();
		}

	}

	// This is for registering the entity attributes
	public void registerEntityAttributes() {
		FabricDefaultAttributeRegistry.register(LWAEntities.WEEPING_ANGEL,
				WeepingAngelEntity.getAngelAttributes());
	}
}