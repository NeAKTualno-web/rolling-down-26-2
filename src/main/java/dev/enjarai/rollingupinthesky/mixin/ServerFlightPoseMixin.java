package dev.enjarai.rollingupinthesky.mixin;

import dev.enjarai.rollingupinthesky.FlightPoseState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class ServerFlightPoseMixin {
    /// Vanilla players never count as swimming while their abilities say they are flying. Creative flyers
    /// in the air are reported as swimming here instead, so the server gives them the swimming pose:
    /// the small (0.6 block high) hitbox that lets them pass one-block gaps, and a body lying flat
    /// that every other player can see.
    @Inject(method = "isSwimming", at = @At("RETURN"), cancellable = true)
    private void rollingUpInTheSky$flyingPose(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()
                && FlightPoseState.enabled
                && (Object) this instanceof ServerPlayer player
                && player.getAbilities().flying
                && !player.isSpectator()
                && !player.onGround()
                && !player.isPassenger()
                && !player.isFallFlying()
                && !player.isInWater()
                && !player.isInLava()) {
            cir.setReturnValue(true);
        }
    }
}
