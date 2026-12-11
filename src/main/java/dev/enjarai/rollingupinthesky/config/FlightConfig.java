package dev.enjarai.rollingupinthesky.config;

import net.fabricmc.loader.api.FabricLoader;
import nl.enjarai.cicada.api.util.AbstractModConfig;
import nl.enjarai.doabarrelroll.config.Sensitivity;

public class FlightConfig extends AbstractModConfig {
    public static final FlightConfig INSTANCE = loadConfigFile(
        FabricLoader.getInstance().getConfigDir().resolve("rolling_up_in_the_sky-client.json"), new FlightConfig());

    public static void touch() {
    }

    public boolean enabled = true;
    /// Multiplier for the camera-relative flying thrust (1.0 is about vanilla creative speed)
    public double flySpeedMultiplier = 1.0;
    public boolean swapYawAndRoll = false;


    public double mouseSensitivityPitch = 1.0;
    public double mouseSensitivityYaw = 1.0;
    public double mouseSensitivityRoll = 1.0;
    public double keyTurnSensitivity = 1.0;

    /// Multiplier for all mouse turning while flying
    public double turnSpeed = 1.0;
    /// Extra multiplier applied while the "fast turn" key is held
    public double fastTurnMultiplier = 2.5;
    /// By default Do a Barrel Roll's own mouse sensitivity (its yaw defaults to 0.4) is divided out,
    /// so the flying sensitivities above are absolute. Enable to stack both again.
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
