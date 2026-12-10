package me.roundaround.displayshelves.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import me.roundaround.allay.api.MixinEnv;
import me.roundaround.displayshelves.ShelfClicks;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@MixinEnv(MixinEnv.Env.CLIENT)
@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
  @ModifyExpressionValue(
      method = "performUseItemOn", at = @At(
      value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSecondaryUseActive()Z"
  )
  )
  private boolean letSneakReachShelf(
      boolean sneaking,
      @Local(argsOnly = true) LocalPlayer player,
      @Local(argsOnly = true) InteractionHand hand,
      @Local(argsOnly = true) BlockHitResult hit
  ) {
    return sneaking && !ShelfClicks.sneakReachesShelf(player.level(), player, hand, hit);
  }
}
