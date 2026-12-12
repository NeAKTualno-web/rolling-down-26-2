package dev.enjarai.rollingupinthesky.mixin;

import dev.enjarai.rollingupinthesky.FlightPoseState;
import dev.enjarai.rollingupinthesky.RollingUpInTheSky;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class ClientFlightPoseMixin {
    /// While free-flying, the local player counts as swimming: lying body, small hitbox.
    @Inject(method = "isSwimming", at = @At("RETURN"), cancellable = true)
    private void rollingUpInTheSky$flyingPose(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof LocalPlayer) {
            FlightPoseState.enabled = RollingUpInTheSky.enabled();
            if (!cir.getReturnValueZ() && RollingUpInTheSky.shouldFly()) {
                cir.setReturnValue(true);
            }
        }
    }
}
