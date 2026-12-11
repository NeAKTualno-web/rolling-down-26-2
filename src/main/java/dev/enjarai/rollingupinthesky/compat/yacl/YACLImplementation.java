package dev.enjarai.rollingupinthesky.compat.yacl;

import dev.enjarai.rollingupinthesky.RollingUpInTheSky;
import dev.enjarai.rollingupinthesky.FlightKeybindings;
import dev.enjarai.rollingupinthesky.config.FlightConfig;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.DoubleSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;

public class YACLImplementation {
    public static Screen generateConfigScreen(Screen parent) {
        return YetAnotherConfigLib.createBuilder()
                .title(getText("title"))
                .category(ConfigCategory.createBuilder()
                        .name(getText("general"))
                        .option(getBooleanOption("general", "mod_enabled", false, false)
                                .description(OptionDescription.createBuilder()
                                        .text(Component.translatable("config.rolling_up_in_the_sky.general.mod_enabled.description",
                                                FlightKeybindings.TOGGLE_ENABLED.getTranslatedKeyMessage()))
                                        .build())
                                .binding(true, () -> FlightConfig.INSTANCE.enabled, value -> FlightConfig.INSTANCE.enabled = value)
                                .build())
                        .option(getOption(Double.class, "general", "fly_speed", true, false)
                                .controller(option -> getDoubleSlider(option, 0.2, 5, 0.05))
                                .binding(1.0, () -> FlightConfig.INSTANCE.flySpeedMultiplier, value -> FlightConfig.INSTANCE.flySpeedMultiplier = value)
                                .build())
                        .option(getBooleanOption("general", "swap_yaw_and_roll", true, false)
                                .binding(false, () -> FlightConfig.INSTANCE.swapYawAndRoll, value -> FlightConfig.INSTANCE.swapYawAndRoll = value)
                                .build())
                        .group(OptionGroup.createBuilder()
                                .name(getText("general", "sensitivity"))
                                .option(getOption(Double.class, "general.sensitivity", "mouse_pitch", false, false)
                                        .controller(option -> getDoubleSlider(option, 0.1, 5, 0.05))
                                        .binding(1.0, () -> FlightConfig.INSTANCE.mouseSensitivityPitch, value -> FlightConfig.INSTANCE.mouseSensitivityPitch = value)
                                        .build())
                                .option(getOption(Double.class, "general.sensitivity", "mouse_yaw", false, false)
                                        .controller(option -> getDoubleSlider(option, 0.1, 5, 0.05))
                                        .binding(1.0, () -> FlightConfig.INSTANCE.mouseSensitivityYaw, value -> FlightConfig.INSTANCE.mouseSensitivityYaw = value)
                                        .build())
                                .option(getOption(Double.class, "general.sensitivity", "mouse_roll", false, false)
                                        .controller(option -> getDoubleSlider(option, 0.1, 5, 0.05))
                                        .binding(1.0, () -> FlightConfig.INSTANCE.mouseSensitivityRoll, value -> FlightConfig.INSTANCE.mouseSensitivityRoll = value)
                                        .build())
                                .option(getOption(Double.class, "general.sensitivity", "turn_speed", true, false)
                                        .controller(option -> getDoubleSlider(option, 0.2, 5, 0.05))
                                        .binding(1.0, () -> FlightConfig.INSTANCE.turnSpeed, value -> FlightConfig.INSTANCE.turnSpeed = value)
                                        .build())
                                .option(getOption(Double.class, "general.sensitivity", "fast_turn", true, false)
                                        .controller(option -> getDoubleSlider(option, 1, 10, 0.1))
                                        .binding(2.5, () -> FlightConfig.INSTANCE.fastTurnMultiplier, value -> FlightConfig.INSTANCE.fastTurnMultiplier = value)
                                        .build())
                                .option(getBooleanOption("general.sensitivity", "use_dabr_sensitivity", true, false)
                                        .binding(false, () -> FlightConfig.INSTANCE.useDabrSensitivity, value -> FlightConfig.INSTANCE.useDabrSensitivity = value)
                                        .build())
                                .option(getOption(Double.class, "general.sensitivity", "key_turn", true, false)
                                        .controller(option -> getDoubleSlider(option, 0.1, 10, 0.1))
                                        .binding(1.0, () -> FlightConfig.INSTANCE.keyTurnSensitivity, value -> FlightConfig.INSTANCE.keyTurnSensitivity = value)
                                        .build())
                                .build())
                        .group(OptionGroup.createBuilder()
                                .name(getText("general", "strafing"))
                                .option(getOption(Double.class, "general.strafing", "yaw_strength", false, false)
                                        .controller(option -> getDoubleSlider(option, 0.1, 10, 0.1))
                                        .binding(1.0, () -> FlightConfig.INSTANCE.strafeYawStrength, value -> FlightConfig.INSTANCE.strafeYawStrength = value)
                                        .build())
                                .option(getOption(Double.class, "general.strafing", "roll_strength", false, false)
                                        .controller(option -> getDoubleSlider(option, 0.1, 10, 0.1))
                                        .binding(0.2, () -> FlightConfig.INSTANCE.strafeRollStrength, value -> FlightConfig.INSTANCE.strafeRollStrength = value)
                                        .build())
                                .option(getBooleanOption("general.strafing", "do_strafe", true, false)
                                        .binding(true, () -> FlightConfig.INSTANCE.strafeDoStrafe, value -> FlightConfig.INSTANCE.strafeDoStrafe = value)
                                        .build())
                                .build())
                        .group(OptionGroup.createBuilder()
                                .name(getText("general", "strafe_velocity"))
                                .option(getBooleanOption("general.strafe_velocity", "do_velocity", true, false)
                                        .binding(true, () -> FlightConfig.INSTANCE.velocityEnable, value -> FlightConfig.INSTANCE.velocityEnable = value)
                                        .build())
                                .option(getOption(Double.class, "general.strafe_velocity", "clamp_min", false, false)
                                        .controller(option -> getDoubleSlider(option, 0.0, 4, 0.05))
                                        .binding(0.4, () -> FlightConfig.INSTANCE.velocityMin, value -> FlightConfig.INSTANCE.velocityMin = value)
                                        .build())
                                .option(getOption(Double.class, "general.strafe_velocity", "clamp_max", false, false)
                                        .controller(option -> getDoubleSlider(option, 0.0, 4, 0.05))
                                        .binding(1.0, () -> FlightConfig.INSTANCE.velocityMax, value -> FlightConfig.INSTANCE.velocityMax = value)
                                        .build())
                                .option(getOption(Double.class, "general.strafe_velocity", "scale", false, false)
                                        .controller(option -> getDoubleSlider(option, 0.0, 90, 0.05))
                                        .binding(8.65, () -> FlightConfig.INSTANCE.velocityScale, value -> FlightConfig.INSTANCE.velocityScale = value)
                                        .build())
                                .build())
                        .build()
                )
                .category(ConfigCategory.createBuilder()
                        .name(getText("smoothing"))
                        .option(getBooleanOption("smoothing", "enabled", false, false)
                                .binding(true, () -> FlightConfig.INSTANCE.smoothing.smoothingEnabled, value -> FlightConfig.INSTANCE.smoothing.smoothingEnabled = value)
                                .build())
                        .option(getBooleanOption("smoothing", "strafe_enabled", false, false)
                                .binding(true, () -> FlightConfig.INSTANCE.smoothing.strafeSmoothingEnabled, value -> FlightConfig.INSTANCE.smoothing.strafeSmoothingEnabled = value)
                                .build())
                        .group(OptionGroup.createBuilder()
                                .name(getText("smoothing", "strength"))
                                .option(getOption(Double.class, "smoothing.strength", "pitch", false, false)
                                        .controller(option -> getDoubleSlider(option, 0.1, 5, 0.1))
                                        .binding(.5, () -> FlightConfig.INSTANCE.smoothing.values.pitch, value -> FlightConfig.INSTANCE.smoothing.values.pitch = value)
                                        .build())
                                .option(getOption(Double.class, "smoothing.strength", "yaw", false, false)
                                        .controller(option -> getDoubleSlider(option, 0.1, 5, 0.1))
                                        .binding(.5, () -> FlightConfig.INSTANCE.smoothing.values.yaw, value -> FlightConfig.INSTANCE.smoothing.values.yaw = value)
                                        .build())
                                .option(getOption(Double.class, "smoothing.strength", "roll", false, false)
                                        .controller(option -> getDoubleSlider(option, 0.1, 5, 0.1))
                                        .binding(.5, () -> FlightConfig.INSTANCE.smoothing.values.roll, value -> FlightConfig.INSTANCE.smoothing.values.roll = value)
                                        .build())
                                .build())
                        .build()
                )
                .save(FlightConfig.INSTANCE::save)
                .build()
                .generateScreen(parent);
    }

    private static <T> Option.Builder<T> getOption(Class<T> clazz, String category, String key, boolean description, boolean image) {
        Option.Builder<T> builder = Option.<T>createBuilder()
                .name(getText(category, key));
        var descBuilder = OptionDescription.createBuilder();
        if (description) {
            descBuilder.text(getText(category, key + ".description"));
        }
        if (image) {
            descBuilder.image(RollingUpInTheSky.id("textures/gui/config/images/" + category + "/" + key + ".png"), 480, 275);
        }
        builder.description(descBuilder.build());
        return builder;
    }

    private static Option.Builder<Boolean> getBooleanOption(String category, String key, boolean description, boolean image) {
        return getOption(Boolean.class, category, key, description, image)
                .controller(TickBoxControllerBuilder::create);
    }

    private static MutableComponent getText(String category, String key) {
        return Component.translatable("config.rolling_up_in_the_sky." + category + "." + key);
    }

    private static MutableComponent getText(String key) {
        return Component.translatable("config.rolling_up_in_the_sky." + key);
    }

    private static DoubleSliderControllerBuilder getDoubleSlider(Option<Double> option, double min, double max, double step) {
        return DoubleSliderControllerBuilder.create(option)
                .range(min, max)
                .step(step);
    }
}
