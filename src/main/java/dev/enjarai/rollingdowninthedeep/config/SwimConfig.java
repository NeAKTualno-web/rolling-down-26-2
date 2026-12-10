package dev.enjarai.rollingdowninthedeep.config;

import net.fabricmc.loader.api.FabricLoader;
import nl.enjarai.cicada.api.util.AbstractModConfig;
import nl.enjarai.doabarrelroll.config.Sensitivity;

public class SwimConfig extends AbstractModConfig {
    public static final SwimConfig INSTANCE = loadConfigFile(
        FabricLoader.getInstance().getConfigDir().resolve("rolling_down_in_the_deep-client.json"), new SwimConfig());

    public static void touch() {
    }

    public boolean enabled = true;
    public boolean persistentSwimming = true;
    public boolean swapYawAndRoll = false;

    /// Touching the bottom ends persistent swimming, so the player can walk there like in vanilla
    public boolean standOnBottom = true;
    /// Scale swimming speed with the player's movement speed (beacon, speed potions, armor, ...)
    public boolean applySpeedEffects = true;

    public double mouseSensitivityPitch = 1.0;
    public double mouseSensitivityYaw = 1.0;
    public double mouseSensitivityRoll = 1.0;
    public double keyTurnSensitivity = 1.0;

    /// When true, jump/sneak move up/down relative to where the camera points (looking down makes sneak swim backwards)
    public boolean verticalKeysFollowCamera = false;

    /// Multiplier for all mouse turning while swimming
    public double turnSpeed = 1.0;
    /// Extra multiplier applied while the "fast turn" key is held
    public double fastTurnMultiplier = 2.5;
    /// By default Do a Barrel Roll's own mouse sensitivity (its yaw defaults to 0.4) is divided out,
    /// so the swimming sensitivities above are absolute. Enable to stack both again.
    public boolean useDabrSensitivity = false;

    public double strafeRollStrength = 0.2;
    public double strafeYawStrength = 1;

    public boolean strafeDoStrafe = true;

    public boolean velocityEnable = true;
    public double velocityMin = 0.4;
    public double velocityMax = 1.0;
    public double velocityScale = 8.65;

    public static class Smoothing {
        public boolean smoothingEnabled = true;
        public boolean strafeSmoothingEnabled = true;

        public Sensitivity values = new Sensitivity(.5, .5, .5);
    }

    public Smoothing smoothing = new Smoothing();
}
