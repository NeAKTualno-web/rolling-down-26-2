package dev.enjarai.rollingupinthesky.mixin;

import dev.enjarai.rollingupinthesky.RollingUpInTheSky;
import dev.enjarai.rollingupinthesky.config.FlightConfig;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin {
    /// Vanilla creative flight drags vertical speed with 0.6 and horizontal speed with 0.91.
    /// Thrust that points up or down is scaled so every direction reaches the same top speed.
    private static final float rollingUpInTheSky$VERTICAL_COMPENSATION = (1.0F - 0.6F) / (1.0F - 0.91F);

    /// Replaces vanilla creative flight for the local player: WASD thrust follows the camera
    /// (pitch and roll included). Jump and sneak still go straight up/down through vanilla.
    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void rollingUpInTheSky$freeFly(Vec3 input, CallbackInfo ci) {
        if (!((Object) this instanceof LocalPlayer player) || !RollingUpInTheSky.shouldFly()) {
            return;
        }

        float speed = player.getAbilities().getFlyingSpeed() * (float) FlightConfig.INSTANCE.flySpeedMultiplier;
        if (player.isSprinting()) {
            speed *= 2.0F;
        }

        Vector3f thrust = RollingUpInTheSky.movementInputToVelocity(
                player, new Vector3f((float) input.x, 0.0F, (float) input.z), speed);

        Vec3 velocity = player.getDeltaMovement();
        player.setDeltaMovement(
                velocity.x + thrust.x,
                velocity.y + thrust.y * rollingUpInTheSky$VERTICAL_COMPENSATION,
                velocity.z + thrust.z);
        player.move(MoverType.SELF, player.getDeltaMovement());

        Vec3 moved = player.getDeltaMovement();
        player.setDeltaMovement(moved.x * 0.91, moved.y * 0.6, moved.z * 0.91);
        player.resetFallDistance();
        ci.cancel();
    }
}
