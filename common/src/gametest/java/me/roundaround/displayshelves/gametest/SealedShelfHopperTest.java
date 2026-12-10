package me.roundaround.displayshelves.gametest;

import me.roundaround.allay.api.gametest.ServerGameTest;
import me.roundaround.trove.gametest.ServerTest;
import me.roundaround.trove.gametest.ServerTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.ShelfBlockEntity;

import static me.roundaround.displayshelves.gametest.ShelfTestSupport.check;
import static me.roundaround.displayshelves.gametest.ShelfTestSupport.checkSlot;
import static me.roundaround.displayshelves.gametest.ShelfTestSupport.placeShelf;

/** Hoppers neither fill nor drain a sealed shelf, and work again once it is unsealed. */
@ServerGameTest
public class SealedShelfHopperTest implements ServerTest {
  private static final BlockPos SHELF = new BlockPos(8, 200, 56);
  private static final BlockPos ABOVE = SHELF.above();
  private static final BlockPos BELOW = SHELF.below();
  private static final int TIMEOUT = 100;

  @Override
  public void runTest(ServerTestContext context) {
    context.forceLoadChunk(SHELF);
    context.onCleanup(() -> {
      for (BlockPos pos : new BlockPos[]{ABOVE, SHELF, BELOW}) {
        context.setBlock(pos, Blocks.AIR);
      }
    });

    context.runOnServer((server) -> {
      ServerLevel level = server.overworld();
      ShelfBlockEntity shelf = placeShelf(level, SHELF);
      shelf.setItem(0, new ItemStack(Items.APPLE));
      shelf.displayshelves$setSealed(true);

      check(!shelf.canPlaceItem(1, new ItemStack(Items.STICK)), "a sealed shelf should refuse items from containers");
      check(!shelf.canTakeItem(shelf, 0, shelf.getItem(0)), "a sealed shelf should not give items to containers");

      level.setBlockAndUpdate(ABOVE, Blocks.HOPPER.defaultBlockState());
      level.setBlockAndUpdate(BELOW, Blocks.HOPPER.defaultBlockState());
      hopper(level, ABOVE).setItem(0, new ItemStack(Items.STICK));
    });

    context.waitTicks(40);
    context.runOnServer((server) -> {
      ServerLevel level = server.overworld();
      ShelfBlockEntity shelf = (ShelfBlockEntity) level.getBlockEntity(SHELF);
      checkSlot(shelf, 0, new ItemStack(Items.APPLE), "a hopper should not drain a sealed shelf");
      checkSlot(shelf, 1, ItemStack.EMPTY, "a hopper should not fill a sealed shelf");
      check(hopper(level, BELOW).isEmpty(), "the hopper under a sealed shelf should stay empty");
      check(hopper(level, ABOVE).countItem(Items.STICK) == 1, "the hopper over a sealed shelf should keep its stick");

      shelf.displayshelves$setSealed(false);
    });

    context.waitFor((server) -> hopper(server.overworld(), BELOW).countItem(Items.APPLE) == 1, TIMEOUT);
    context.waitFor((server) -> hopper(server.overworld(), ABOVE).isEmpty(), TIMEOUT);
  }

  private static Container hopper(ServerLevel level, BlockPos pos) {
    return (HopperBlockEntity) level.getBlockEntity(pos);
  }
}
