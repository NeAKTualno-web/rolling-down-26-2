package dev.enjarai.rollingupinthesky;

import com.mojang.blaze3d.platform.InputConstants;
import dev.enjarai.rollingupinthesky.config.FlightConfig;
import dev.enjarai.rollingupinthesky.config.FlightConfigScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class FlightKeybindings {
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(RollingUpInTheSky.id("main"));

    public static final KeyMapping TOGGLE_ENABLED = new KeyMapping(
        "key.rolling_up_in_the_sky.toggle_enabled",
        GLFW.GLFW_KEY_O,
        CATEGORY
    );
    public static final KeyMapping FAST_TURN = new KeyMapping(
        "key.rolling_up_in_the_sky.fast_turn",
        GLFW.GLFW_KEY_V,
        CATEGORY
    );
    public static final KeyMapping OPEN_CONFIG = new KeyMapping(
        "key.rolling_up_in_the_sky.open_config",
        InputConstants.UNKNOWN.getValue(),
        CATEGORY
    );

    public static void clientTick(Minecraft client) {
        while (TOGGLE_ENABLED.consumeClick()) {
            FlightConfig.INSTANCE.enabled = !FlightConfig.INSTANCE.enabled;
            FlightConfig.INSTANCE.save();

            if (client.player != null) {
                client.player.sendOverlayMessage(
                    Component.translatable(
                        "key.rolling_up_in_the_sky." +
                            (FlightConfig.INSTANCE.enabled ? "toggle_enabled.enable" : "toggle_enabled.disable")
                    )
                );
            }
        }

        while (OPEN_CONFIG.consumeClick()) {
            client.gui.setScreen(FlightConfigScreen.create(client.gui.screen()));
        }
    }
}
