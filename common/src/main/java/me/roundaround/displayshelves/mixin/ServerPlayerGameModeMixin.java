package me.roundaround.displayshelves.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import me.roundaround.displayshelves.ShelfClicks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {
  @ModifyExpressionValue(
      method = "useItemOn", at = @At(
      value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;isSecondaryUseActive()Z"
  )
  )
  private boolean letSneakReachShelf(
      boolean sneaking,
      @Local(argsOnly = true) ServerPlayer player,
      @Local(argsOnly = true) Level level,
      @Local(argsOnly = true) InteractionHand hand,
      @Local(argsOnly = true) BlockHitResult hit
  ) {
    return sneaking && !ShelfClicks.sneakReachesShelf(level, player, hand, hit);
  }
}
