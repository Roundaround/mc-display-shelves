package me.roundaround.displayshelves.gametest;

import me.roundaround.trove.gametest.GameTestAssertionException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.world.level.block.entity.ShelfBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

final class ShelfTestSupport {
  private ShelfTestSupport() {
  }

  static ShelfBlockEntity placeShelf(ServerLevel level, BlockPos pos) {
    level.setBlockAndUpdate(pos, Blocks.OAK_SHELF.defaultBlockState().setValue(ShelfBlock.FACING, Direction.SOUTH));
    if (!(level.getBlockEntity(pos) instanceof ShelfBlockEntity shelf)) {
      throw new GameTestAssertionException("no shelf block entity at " + pos.toShortString());
    }
    return shelf;
  }

  /** Use the main hand on {@code slot} (0–2, left to right) of a south-facing shelf, like a player's click. */
  static InteractionResult click(ServerPlayer player, BlockPos pos, int slot, boolean sneaking) {
    Vec3 hit = new Vec3(pos.getX() + (slot + 0.5) / 3.0, pos.getY() + 0.5, pos.getZ() + 1.0);
    player.setShiftKeyDown(sneaking);
    try {
      return player.gameMode.useItemOn(
          player,
          player.level(),
          player.getMainHandItem(),
          InteractionHand.MAIN_HAND,
          new BlockHitResult(hit, Direction.SOUTH, pos, false)
      );
    } finally {
      player.setShiftKeyDown(false);
    }
  }

  static void hold(ServerPlayer player, ItemStack stack) {
    player.setItemInHand(InteractionHand.MAIN_HAND, stack);
  }

  static void checkSlot(ShelfBlockEntity shelf, int slot, ItemStack expected, String message) {
    ItemStack actual = shelf.getItem(slot);
    if (!ItemStack.matches(actual, expected)) {
      throw new GameTestAssertionException(message + " (slot " + slot + " holds " + actual + ", expected " + expected + ")");
    }
  }

  static void check(boolean condition, String message) {
    if (!condition) {
      throw new GameTestAssertionException(message);
    }
  }
}
