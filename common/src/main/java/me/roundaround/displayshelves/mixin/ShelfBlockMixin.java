package me.roundaround.displayshelves.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.roundaround.displayshelves.ShelfClicks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ShelfBlock.class)
public abstract class ShelfBlockMixin {
  @WrapMethod(method = "useItemOn")
  private InteractionResult routeShelfClick(
      ItemStack stack,
      BlockState state,
      Level level,
      BlockPos pos,
      Player player,
      InteractionHand hand,
      BlockHitResult hit,
      Operation<InteractionResult> original
  ) {
    InteractionResult result = ShelfClicks.route(stack, state, level, pos, player, hand, hit);
    return result != null ? result : original.call(stack, state, level, pos, player, hand, hit);
  }
}
