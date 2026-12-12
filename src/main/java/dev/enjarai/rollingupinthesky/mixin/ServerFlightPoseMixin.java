package dev.enjarai.rollingupinthesky.mixin;

import dev.enjarai.rollingupinthesky.FlightPoseState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class ServerFlightPoseMixin {
    /// Creative flyers in the air get the swimming pose on the server too. That gives them the small
    /// (0.6 block high) hitbox, so the server accepts flying through one-block gaps, and everybody else
    /// sees them lying flat like a swimmer.
    @Inject(method = "updateSwimming", at = @At("TAIL"))
    private void rollingUpInTheSky$flyingPose(CallbackInfo ci) {
        if (FlightPoseState.enabled
                && (Object) this instanceof ServerPlayer player
                && player.getAbilities().flying
                && !player.onGround()
                && !player.isPassenger()
                && !player.isFallFlying()
                && !player.isInWater()
                && !player.isInLava()) {
            player.setSwimming(true);
        }
    }
}
