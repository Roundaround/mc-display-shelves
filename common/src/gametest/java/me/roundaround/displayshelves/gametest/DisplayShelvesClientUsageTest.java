package me.roundaround.displayshelves.gametest;

import me.roundaround.allay.api.gametest.ClientGameTest;
import me.roundaround.trove.gametest.ClientTest;
import me.roundaround.trove.gametest.ClientTestContext;
import me.roundaround.trove.gametest.ClientWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

import static me.roundaround.displayshelves.gametest.ShelfTestSupport.check;

/**
 * In single player: sneak + use puts one apple on the shelf, honeycomb seals it, and the sealed
 * shelf then refuses a plain click.
 */
@ClientGameTest
public class DisplayShelvesClientUsageTest implements ClientTest {
  private static final BlockPos SHELF = new BlockPos(0, 65, 0);

  @Override
  public void runTest(ClientTestContext context) {
    try (ClientWorld world = context.worldBuilder().survival().stopTime(true).create()) {
      world.setBlock(SHELF, "minecraft:oak_shelf[facing=south]");
      world.teleport(0.5, 65.0, 3.5);
      context.waitTicks(2);

      world.setMainHandItem("minecraft:apple", 16);
      sneaking(context, world, () -> world.useItemOn(SHELF));
      world.settle();
      List<ItemStack> items = world.containerSnapshot(SHELF);
      check(items.get(1).is(Items.APPLE) && items.get(1).getCount() == 1,
          "sneak + use should put a single apple on the shelf, found " + items);
      check(world.computeOnServerPlayer((player) -> player.getMainHandItem().getCount()) == 15,
          "sneak + use should take only one apple from the hand");

      world.setMainHandItem("minecraft:honeycomb");
      world.useItemOn(SHELF);
      world.settle();
      check(world.computeOnServerPlayer((player) -> player.getMainHandItem().isEmpty()),
          "using honeycomb on the shelf should seal it and use the honeycomb up");

      world.setMainHandItem("minecraft:stick", 4);
      world.useItemOn(SHELF);
      world.settle();
      check(world.containerSnapshot(SHELF).get(1).is(Items.APPLE), "a sealed shelf should keep its apple");
      check(world.computeOnServerPlayer((player) -> player.getMainHandItem().getCount()) == 4,
          "a sealed shelf should refuse the sticks");
    }
  }

  static void sneaking(ClientTestContext context, ClientWorld world, Runnable action) {
    context.runOnClient((mc) -> mc.options.keyShift.setDown(true));
    try {
      context.waitTick();
      world.settle();
      action.run();
    } finally {
      context.runOnClient((mc) -> mc.options.keyShift.setDown(false));
      context.waitTick();
    }
  }
}
