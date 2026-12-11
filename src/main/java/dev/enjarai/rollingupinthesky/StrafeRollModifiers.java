package dev.enjarai.rollingupinthesky;

import dev.enjarai.rollingupinthesky.config.FlightConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.SmoothDouble;
import nl.enjarai.doabarrelroll.api.event.RollContext;
import nl.enjarai.doabarrelroll.api.rotation.RotationInstant;

public class StrafeRollModifiers {
    public static final SmoothDouble STRAFE_ROLL_SMOOTHER = new SmoothDouble();
    public static final SmoothDouble STRAFE_YAW_SMOOTHER = new SmoothDouble();

    public static RotationInstant applyStrafeRoll(RotationInstant rotationInstant, RollContext context) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return rotationInstant;

        Options options = Minecraft.getInstance().options;

        double rollDelta = 0;
        double yawDelta = 0;
        double speedMult;

        if (FlightConfig.INSTANCE.velocityEnable) {
            speedMult = 1 + (Math.clamp(
                // 0.5 / Base Velocity = 2.835
                player.getDeltaMovement().length() * 2.835,
                FlightConfig.INSTANCE.velocityMin,
                FlightConfig.INSTANCE.velocityMax
            ) * FlightConfig.INSTANCE.velocityScale);
        } else {
            speedMult = 1.0;
        }

        double velocityStrength = 50 * speedMult * FlightConfig.INSTANCE.keyTurnSensitivity;

        if (options.keyLeft.isDown() && !options.keyRight.isDown()) {
            rollDelta = -FlightConfig.INSTANCE.strafeRollStrength;
            yawDelta = -FlightConfig.INSTANCE.strafeYawStrength;
        } else if (options.keyRight.isDown() && !options.keyLeft.isDown()) {
            rollDelta = FlightConfig.INSTANCE.strafeRollStrength;
            yawDelta = FlightConfig.INSTANCE.strafeYawStrength;
        }

        rollDelta *= velocityStrength;
        yawDelta *= velocityStrength;

        if (FlightConfig.INSTANCE.smoothing.strafeSmoothingEnabled) {
            rollDelta = STRAFE_ROLL_SMOOTHER.getNewDeltaValue(rollDelta,
                1 / FlightConfig.INSTANCE.smoothing.values.roll * context.getRenderDelta());
            yawDelta = STRAFE_YAW_SMOOTHER.getNewDeltaValue(yawDelta,
                1 / FlightConfig.INSTANCE.smoothing.values.yaw * context.getRenderDelta());
        }

        return rotationInstant.add(0, yawDelta * context.getRenderDelta(), rollDelta * context.getRenderDelta());
    }
}
