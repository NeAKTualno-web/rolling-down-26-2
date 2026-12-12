package dev.enjarai.rollingupinthesky.mixin;

import dev.enjarai.rollingupinthesky.FlightPoseState;
import dev.enjarai.rollingupinthesky.RollingUpInTheSky;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class ClientEntityMixin {
    /// While free-flying, put the local player into the swimming pose: lying body, small hitbox.
    @Inject(method = "updateSwimming", at = @At("TAIL"))
    private void rollingUpInTheSky$flyingPose(CallbackInfo ci) {
        if ((Object) this instanceof LocalPlayer player) {
            FlightPoseState.enabled = RollingUpInTheSky.enabled();
            if (RollingUpInTheSky.shouldFly()) {
                player.setSwimming(true);
            }
        }
    }
}
