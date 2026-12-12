#!/bin/bash
# Static check: every mixin injection point must exist in the real Minecraft 26.2 bytecode.
CP=$(find .gradle/loom-cache/minecraftMaven -name '*.jar' ! -name '*sources*' 2>/dev/null | tr '\n' ':')
echo "classpath jars:"; echo "$CP" | tr ':' '\n'
jp() { javap -c -p -cp "$CP" "$@" 2>&1; }
# prints lines of the given method body that contain a fragment
body() { # class methodRegex fragment
  jp "$1" | awk -v m="$2" '/^  [a-zA-Z].*\(.*\).*;$/ {p=($0 ~ m)} p' | grep -F "$3"
}
sig() { jp -cp "$CP" "$1" | grep -E "$2"; }
echo; echo "### LocalPlayer.aiStep -> goDownInWater"; body net.minecraft.client.player.LocalPlayer ' aiStep[(]' 'goDownInWater'
echo; echo "### LocalPlayer.sendIsSprintingIfNeeded -> packet ctor"; body net.minecraft.client.player.LocalPlayer 'sendIsSprintingIfNeeded' 'ServerboundPlayerCommandPacket."<init>"'
echo; echo "### Entity.updateSwimming -> isSprinting"; body net.minecraft.world.entity.Entity ' updateSwimming[(]' 'isSprinting'
echo; echo "### LivingEntity.aiStep -> jumpInLiquid"; body net.minecraft.world.entity.LivingEntity ' aiStep[(]' 'jumpInLiquid'
echo; echo "### Player.travel -> setDeltaMovement"; body net.minecraft.world.entity.player.Player ' travel[(]' 'setDeltaMovement'
echo; echo "### LivingEntity members used by @Shadow / @Inject"
jp net.minecraft.world.entity.LivingEntity | grep -E ' (getWaterSlowDown|getSpeed|hasEffect|onClimbable|getAttributeValue|jumpOutOfFluid|travelInWater)\('
echo; echo "### LocalPlayer.isUnderWater"; jp net.minecraft.client.player.LocalPlayer | grep -E ' isUnderWater\('
echo; echo "### AvatarRenderer.setupRotations"; jp net.minecraft.client.renderer.entity.player.AvatarRenderer | grep -E ' setupRotations\('
echo; echo "### AvatarRenderState swimming field"; jp net.minecraft.client.renderer.entity.state.AvatarRenderState | grep -E 'isVisuallySwimming'
echo; echo "### Player ledge-related methods"; jp net.minecraft.world.entity.player.Player | grep -i -E 'BackOff|Edge|StayingOn|clipAt'
echo; echo "### Player.maybeBackOffFromEdge body (calls)"; body net.minecraft.world.entity.player.Player 'maybeBackOffFromEdge' 'invoke'
echo; echo "### Entity.isStayingOnGroundSurface"; jp net.minecraft.world.entity.Entity | grep -E 'isStayingOnGroundSurface|isShiftKeyDown'
echo; echo "### LocalPlayer.connection field"; jp net.minecraft.client.player.LocalPlayer | grep -E ' connection;'
echo; echo "### ServerboundPlayerCommandPacket.Action constants"; jp 'net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket$Action' | grep -E 'STOP_SPRINTING|START_SPRINTING'
echo; echo "### ServerboundPlayerCommandPacket ctor"; jp net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket | grep -E 'ServerboundPlayerCommandPacket\('
echo; echo "######## CREATIVE FLIGHT DIAGNOSTICS ########"
echo; echo "### methods named travel* / getFlyingSpeed"; jp net.minecraft.world.entity.LivingEntity | grep -E ' (travel[A-Za-z]*|getFlyingSpeed|getFrictionInfluencedSpeed|moveRelative)\('; jp net.minecraft.world.entity.player.Player | grep -E ' (travel[A-Za-z]*|getFlyingSpeed|getSpeed)\('
echo; echo "### Player.travel invokes"; body net.minecraft.world.entity.player.Player ' travel[(]' 'invoke'
echo; echo "### LocalPlayer.aiStep: flying/abilities/getFlyingSpeed/setDeltaMovement"; body net.minecraft.client.player.LocalPlayer ' aiStep[(]' 'Abilities'; body net.minecraft.client.player.LocalPlayer ' aiStep[(]' 'getFlyingSpeed'; body net.minecraft.client.player.LocalPlayer ' aiStep[(]' 'setDeltaMovement'
echo; echo "### Player.aiStep: flying related"; body net.minecraft.world.entity.player.Player ' aiStep[(]' 'Abilities'; body net.minecraft.world.entity.player.Player ' aiStep[(]' 'getFlyingSpeed'
echo; echo "### LivingEntity.travel invokes"; body net.minecraft.world.entity.LivingEntity ' travel[(]' 'invoke'
echo; echo "### LivingEntity.travelInAir invokes"; body net.minecraft.world.entity.LivingEntity ' travelInAir[(]' 'invoke'
echo; echo "### Abilities members"; jp net.minecraft.world.entity.player.Abilities | grep -E 'flying|getFlyingSpeed|mayfly'
echo; echo "### Player: any flying-speed override"; jp net.minecraft.world.entity.player.Player | grep -E 'getFlyingSpeed|isFlying'
echo; echo "######## POSE DIAGNOSTICS ########"
echo "### Entity: swimming methods"; jp net.minecraft.world.entity.Entity | grep -E ' (updateSwimming|setSwimming|isSwimming|isVisuallySwimming)\('
echo; echo "### ServerPlayer present"; jp net.minecraft.server.level.ServerPlayer | head -2
echo; echo "### AvatarRenderer.setupRotations"; jp net.minecraft.client.renderer.entity.player.AvatarRenderer | grep -E 'setupRotations'
echo; echo "### AvatarRenderState.isVisuallySwimming"; jp net.minecraft.client.renderer.entity.state.AvatarRenderState net.minecraft.client.renderer.entity.state.LivingEntityRenderState | grep -E 'isVisuallySwimming'
echo; echo "######## SWIM STATE FLOW DIAGNOSTICS ########"
for C in net.minecraft.world.entity.Entity net.minecraft.world.entity.LivingEntity net.minecraft.world.entity.Avatar net.minecraft.world.entity.player.Player net.minecraft.client.player.AbstractClientPlayer net.minecraft.client.player.LocalPlayer net.minecraft.server.level.ServerPlayer net.minecraft.client.player.RemotePlayer; do
  echo; echo "### $C : defines updateSwimming/updatePlayerPose/isSwimming/setSwimming/updateSwimAmount?"
  jp $C | grep -E ' (updateSwimming|updatePlayerPose|isSwimming|setSwimming|updateSwimAmount|isVisuallySwimming|getDefaultDimensions|isUnderWater)\(' | head
  echo "  -- methods that call setSwimming:"
  jp $C | awk '/^  [a-zA-Z].*\(.*\).*;$/ {m=$0} /setSwimming/ && !/^  [a-zA-Z]/ {print "   in: " m "\n      " $0}' | head -12
done
echo; echo "### Player.updatePlayerPose body (invokes)"; body net.minecraft.world.entity.player.Player ' updatePlayerPose[(]' 'invoke'
echo; echo "### Entity.updateSwimming body (invokes)"; body net.minecraft.world.entity.Entity ' updateSwimming[(]' 'invoke'
echo; echo "### Player.tick body (invokes)"; body net.minecraft.world.entity.player.Player ' tick[(]' 'invoke' | head -30
echo; echo "### callers of updateSwimming"; for C in net.minecraft.world.entity.Entity net.minecraft.world.entity.LivingEntity net.minecraft.world.entity.player.Player net.minecraft.client.player.LocalPlayer; do jp $C | awk -v c=$C '/^  [a-zA-Z].*\(.*\).*;$/ {m=$0} /updateSwimming/ && !/^  [a-zA-Z]/ {print c ": in " m}' | head -3; done
exit 0
