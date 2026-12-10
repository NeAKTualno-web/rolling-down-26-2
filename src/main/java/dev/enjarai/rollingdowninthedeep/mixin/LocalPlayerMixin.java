package dev.enjarai.rollingdowninthedeep.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.enjarai.rollingdowninthedeep.RollingDownInTheDeep;
import dev.enjarai.rollingdowninthedeep.config.SwimConfig;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @Shadow
    public abstract boolean isUnderWater();

    @ModifyArg(
            method = "sendIsSprintingIfNeeded",
            at = @At(
                    value = "INVOKE",
                    target = "net/minecraft/network/protocol/game/ServerboundPlayerCommandPacket.<init>(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/network/protocol/game/ServerboundPlayerCommandPacket$Action;)V"
            ),
            index = 1
    )
    private ServerboundPlayerCommandPacket.Action rollingDownInTheDeep$modifySprintPacket(ServerboundPlayerCommandPacket.Action action) {
        // Modify the packet that would normally tell the server we've stopped sprinting.
        // This lets us trick the server into letting us stay in swimming mode without having to move constantly.
        if (rollingDownInTheDeep$shouldForceSprint()) {
            if (action == ServerboundPlayerCommandPacket.Action.STOP_SPRINTING) {
                // Remember that the server now believes we are sprinting although we are not
                rollingDownInTheDeep$serverSprintForced = true;
            }
            return ServerboundPlayerCommandPacket.Action.START_SPRINTING;
        }
        return action;
    }

    /// The server must not keep thinking we are sprinting after the trick above ends: otherwise it keeps
    /// the swimming pose (and with it a wrong, flipped model for other players, and no crouching)
    /// while we are actually standing, wading or walking on land.
    @Inject(method = "sendIsSprintingIfNeeded", at = @At("HEAD"))
    private void rollingDownInTheDeep$resyncSprint(CallbackInfo ci) {
        if (rollingDownInTheDeep$serverSprintForced && !rollingDownInTheDeep$shouldForceSprint()) {
            rollingDownInTheDeep$serverSprintForced = false;
            LocalPlayer self = (LocalPlayer) (Object) this;
            if (!self.isSprinting()) {
                self.connection.send(new ServerboundPlayerCommandPacket(self, ServerboundPlayerCommandPacket.Action.STOP_SPRINTING));
            }
        }
    }

    @Unique
    private boolean rollingDownInTheDeep$serverSprintForced;

    @Unique
    private boolean rollingDownInTheDeep$shouldForceSprint() {
        return RollingDownInTheDeep.shouldRoll() && isUnderWater() && SwimConfig.INSTANCE.persistentSwimming;
    }

    /// Cancel the downwards velocity added by holding sneak
    @WrapWithCondition(
            method = "aiStep",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;goDownInWater()V")
    )
    private boolean rollingDownInTheDeep$cancelDownwardsSwim(LocalPlayer instance) {
        return !RollingDownInTheDeep.shouldRoll();
    }
}
