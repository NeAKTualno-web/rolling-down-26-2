package dev.enjarai.rollingdowninthedeep.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.enjarai.rollingdowninthedeep.RollingDownInTheDeep;
import dev.enjarai.rollingdowninthedeep.config.SwimConfig;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @WrapOperation(
            method = "updateSwimming",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;isSprinting()Z",
                    ordinal = 0
            )
    )
    private boolean rollingDownInTheDeep$disableSprintCheck(Entity instance, Operation<Boolean> original) {
        if (SwimConfig.INSTANCE.persistentSwimming) {
            // Override a client-side check that would usually send a packet to
            // stop the player from being in swim mode without sprinting.
            // With "stand on bottom" enabled, the player drops out of swim mode when touching the ground.
            return instance instanceof LocalPlayer &&
                    RollingDownInTheDeep.enabled() &&
                    (!SwimConfig.INSTANCE.standOnBottom || !instance.onGround()) ||
                    original.call(instance);
        } else {
            return original.call(instance);
        }
    }

    @SuppressWarnings("ConstantValue")
    @Inject(
        method = "moveRelative",
        at = @At("HEAD"),
        cancellable = true
    )
    private void rollingDownInTheDeep$useCustomVelocity(float speed, Vec3 movementInput, CallbackInfo ci) {
        if ((Object) this instanceof LocalPlayer clientPlayer && RollingDownInTheDeep.shouldRoll()) {
            if (SwimConfig.INSTANCE.applySpeedEffects) {
                // Scale swim speed by movement speed effects (speed, slowness) relative to the base walking speed.
                double base = clientPlayer.isSprinting() ? 0.13 : 0.1;
                double factor = clientPlayer.getAttributeValue(Attributes.MOVEMENT_SPEED) / base;
                speed *= (float) Math.clamp(factor, 0.25, 4.0);
            }
            clientPlayer.setDeltaMovement(clientPlayer.getDeltaMovement().add(
                new Vec3(RollingDownInTheDeep.movementInputToVelocity(
                    clientPlayer, movementInput.toVector3f(), speed)
                ))
            );
            ci.cancel();
        }
    }
}
