package dev.loqor.lwa.client;

import dev.loqor.lwa.client.config.LWAClientConfig;
import dev.loqor.lwa.client.renderers.WeepingAngelRenderer;
import dev.loqor.lwa.core.LWAEntities;
import dev.loqor.lwa.core.angels.AngelRegistry;
import dev.amble.lib.register.AmbleRegistries;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class LoqorsWeepingAngelsClient implements ClientModInitializer {

	public static LWAClientConfig CONFIG;
	private final ClientHeartbeatController heartbeatController = new ClientHeartbeatController();

	@Override
	public void onInitializeClient() {
		LWAClientConfig.INSTANCE.load();
		CONFIG = LWAClientConfig.INSTANCE.instance();

		AmbleRegistries.getInstance().registerAll(
				AngelRegistry.getInstance()
		);
		registerEntityRenderers();
		HudRenderCallback.EVENT.register(new AngelOverlay());
		ClientTickEvents.END_CLIENT_TICK.register(heartbeatController::tick);
	}

	public void registerEntityRenderers() {
		EntityRendererRegistry.register(LWAEntities.WEEPING_ANGEL, WeepingAngelRenderer::new);
	}
}