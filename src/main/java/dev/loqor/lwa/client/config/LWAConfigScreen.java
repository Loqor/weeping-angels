package dev.loqor.lwa.client.config;

import dev.loqor.lwa.config.LWAServerConfig;
import dev.loqor.lwa.core.util.DependencyChecker;
import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;

import java.util.List;

public class LWAConfigScreen {

    private static final String AIT_CATEGORY_KEY = "yacl3.config.loqors-weeping-angels:server.category." + LWAServerConfig.AIT_CATEGORY;

    public static Screen create(Screen parent) {
        return YetAnotherConfigLib.create(
                LWAServerConfig.INSTANCE, (defaults, config, builder) -> builder
                        .title(Text.translatable("text.loqors-weeping-angels.config.title"))
                        .category(ConfigCategory.createBuilder()
                                .name(Text.translatable("text.loqors-weeping-angels.config.categories"))
                                .option(ButtonOption.createBuilder()
                                        .name(Text.translatable("category.loqors-weeping-angels.config.client"))
                                        .action((yaclScreen, buttonOption) -> MinecraftClient.getInstance().setScreen(
                                                LWAClientConfig.INSTANCE.generateGui().generateScreen(yaclScreen))
                                        ).build())
                                .option(ButtonOption.createBuilder()
                                        .name(Text.translatable("category.loqors-weeping-angels.config.server"))
                                        .action((yaclScreen, buttonOption) -> MinecraftClient.getInstance().setScreen(
                                                serverGui().generateScreen(yaclScreen))
                                        ).build())
                                .build())
        ).generateScreen(parent);
    }

    private static YetAnotherConfigLib serverGui() {
        YetAnotherConfigLib gui = LWAServerConfig.INSTANCE.generateGui();

        if (DependencyChecker.isAITPresent())
            return gui;

        List<ConfigCategory> categories = gui.categories().stream()
                .filter(category -> !(category.name().getContent() instanceof TranslatableTextContent content
                        && content.getKey().equals(AIT_CATEGORY_KEY)))
                .toList();

        return YetAnotherConfigLib.createBuilder()
                .title(gui.title())
                .categories(categories)
                .save(gui.saveFunction())
                .screenInit(gui.initConsumer())
                .build();
    }
}
