package dev.enjarai.rollingdowninthedeep;

import dev.enjarai.rollingdowninthedeep.config.SwimConfig;
import net.minecraft.util.SmoothDouble;
import nl.enjarai.doabarrelroll.api.event.RollContext;
import nl.enjarai.doabarrelroll.api.rotation.RotationInstant;
import nl.enjarai.doabarrelroll.config.ModConfig;

public class CameraModifiers {
    public static final SmoothDouble YAW_SMOOTHER = new SmoothDouble();
    public static final SmoothDouble PITCH_SMOOTHER = new SmoothDouble();
    public static final SmoothDouble ROLL_SMOOTHER = new SmoothDouble();

    public static RotationInstant smoothCamera(RotationInstant rotationInstant, RollContext context) {
        double smoothedYaw = YAW_SMOOTHER.getNewDeltaValue(rotationInstant.yaw(), ModConfig.INSTANCE.getSmoothing().yaw * context.getRenderDelta());
        double smoothedPitch = PITCH_SMOOTHER.getNewDeltaValue(rotationInstant.pitch(), ModConfig.INSTANCE.getSmoothing().pitch * context.getRenderDelta());

        return RotationInstant.of(
            smoothedPitch,
            smoothedYaw,
            rotationInstant.roll()
        );
    }

    public static RotationInstant configureRotation(RotationInstant rotationInstant, RollContext context) {
        var pitch = rotationInstant.pitch();
        var yaw = rotationInstant.yaw();
        var roll = rotationInstant.roll();

        if (!SwimConfig.INSTANCE.swapYawAndRoll) {
            var temp = yaw;
            yaw = roll;
            roll = temp;
        }

        if (ModConfig.INSTANCE.getInvertPitch()) {
            pitch = -pitch;
        }

        double turn = SwimConfig.INSTANCE.turnSpeed;
        if (SwimKeybindings.FAST_TURN.isDown()) {
            turn *= SwimConfig.INSTANCE.fastTurnMultiplier;
        }

        pitch *= SwimConfig.INSTANCE.mouseSensitivityPitch * turn;
        yaw *= SwimConfig.INSTANCE.mouseSensitivityYaw * turn;
        roll *= SwimConfig.INSTANCE.mouseSensitivityRoll * turn;

        if (!SwimConfig.INSTANCE.useDabrSensitivity) {
            // Do a Barrel Roll multiplies the result by its own desktop sensitivity afterwards
            // (yaw is 0.4 by default, which makes swimming turns feel stiff). Cancel it out.
            var dabr = ModConfig.INSTANCE.getDesktopSensitivity();
            pitch /= nonZero(dabr.pitch);
            yaw /= nonZero(dabr.yaw);
            roll /= nonZero(dabr.roll);
        }

        return RotationInstant.of(pitch, yaw, roll);
    }

    private static double nonZero(double value) {
        return Math.abs(value) < 1.0E-3 ? 1.0 : value;
    }
}
