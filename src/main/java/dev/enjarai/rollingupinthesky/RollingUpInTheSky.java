package dev.enjarai.rollingupinthesky;

import dev.enjarai.rollingupinthesky.config.FlightConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.SmoothDouble;
import nl.enjarai.cicada.api.util.ProperLogger;
import nl.enjarai.doabarrelroll.api.RollEntity;
import nl.enjarai.doabarrelroll.api.event.RollEvents;
import nl.enjarai.doabarrelroll.api.event.RollGroup;
import nl.enjarai.doabarrelroll.config.ModConfig;
import nl.enjarai.doabarrelroll.flight.RotationModifiers;
import nl.enjarai.doabarrelroll.math.MagicNumbers;
import org.joml.Matrix3d;
import org.joml.Vector3f;
import org.slf4j.Logger;

public class RollingUpInTheSky implements ClientModInitializer {
    public static final String MOD_ID = "rolling_up_in_the_sky";
    public static final Logger LOGGER = ProperLogger.getLogger(MOD_ID);

    public static final RollGroup FLY_GROUP = RollGroup.of(id("flying"));
    public static final RollGroup DABR_GROUP = RollGroup.of(Identifier.fromNamespaceAndPath("do_a_barrel_roll", "fall_flying"));

    public static final SmoothDouble YAW_SMOOTHER = new SmoothDouble();
    public static final SmoothDouble PITCH_SMOOTHER = new SmoothDouble();
    public static final SmoothDouble ROLL_SMOOTHER = new SmoothDouble();

    @Override
    public void onInitializeClient() {
        FlightConfig.touch();

        ClientTickEvents.END_CLIENT_TICK.register(FlightKeybindings::clientTick);
        KeyMappingHelper.registerKeyMapping(FlightKeybindings.TOGGLE_ENABLED);
        KeyMappingHelper.registerKeyMapping(FlightKeybindings.FAST_TURN);
        KeyMappingHelper.registerKeyMapping(FlightKeybindings.OPEN_CONFIG);

        FLY_GROUP.trueIf(RollingUpInTheSky::shouldFly);

        RollEvents.EARLY_CAMERA_MODIFIERS.register(context -> context
                        .useModifier(CameraModifiers::configureRotation),
                1000, () -> FLY_GROUP.get() && !DABR_GROUP.get());
        RollEvents.EARLY_CAMERA_MODIFIERS.register(context -> context
                        .useModifier(StrafeRollModifiers::applyStrafeRoll),
                2000, () -> FLY_GROUP.get() && !DABR_GROUP.get());
        RollEvents.LATE_CAMERA_MODIFIERS.register(context -> context
                        .useModifier(RotationModifiers.smoothing(
                                PITCH_SMOOTHER,
                                YAW_SMOOTHER,
                                ROLL_SMOOTHER,
                                FlightConfig.INSTANCE.smoothing.values
                        )),
                3000, () -> FLY_GROUP.get() && !DABR_GROUP.get() && FlightConfig.INSTANCE.smoothing.smoothingEnabled);
    }

    public static Vector3f movementInputToVelocity(LocalPlayer player, Vector3f moveInput, float speed) {
        Minecraft client = Minecraft.getInstance();
        Matrix3d matrix = new Matrix3d()
                .rotateY(-player.getYRot() * MagicNumbers.TORAD)
                .rotateX(player.getXRot() * MagicNumbers.TORAD)
                .rotateZ(((RollEntity) player).doABarrelRoll$getRoll() * MagicNumbers.TORAD);

        if (!FlightConfig.INSTANCE.strafeDoStrafe) moveInput.x = 0f;

        // Jump and sneak are handled by vanilla creative flying (straight up/down in the world),
        // so only the horizontal input is turned into a camera-relative thrust here.
        moveInput.mul(matrix);

        if (moveInput.lengthSquared() > 1f) {
            moveInput.normalize();
        }

        moveInput.mul(speed);

        return moveInput;
    }

    /// True while the local player is flying in creative (or spectator) mode in the air
    public static boolean shouldFly() {
        var player = Minecraft.getInstance().player;
        return enabled() && player != null
                && player.getAbilities().flying
                && !player.onGround()
                && !player.isPassenger()
                && !player.isFallFlying()
                && !player.isInWater()
                && !player.isInLava();
    }

    public static boolean enabled() {
        // The addon is also off whenever Do a Barrel Roll itself is disabled
        return FlightConfig.INSTANCE.enabled && ModConfig.INSTANCE.getModEnabled();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
