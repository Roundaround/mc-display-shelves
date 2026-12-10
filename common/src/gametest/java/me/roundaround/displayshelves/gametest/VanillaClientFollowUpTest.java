package me.roundaround.displayshelves.gametest;

import me.roundaround.allay.api.gametest.ClientGameTest;
import me.roundaround.trove.gametest.ClientTest;
import me.roundaround.trove.gametest.ClientTestContext;
import me.roundaround.trove.gametest.ClientWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

import static me.roundaround.displayshelves.gametest.DisplayShelvesClientUsageTest.sneaking;
import static me.roundaround.displayshelves.gametest.ShelfTestSupport.check;

/**
 * A client without the mod follows a sneak-click with use-item packets for both hands. After the
 * server has put one item on the shelf for that click, those follow-ups must not also throw the
 * held snowball or place the off hand's block; a later, separate use still works.
 */
@ClientGameTest
public class VanillaClientFollowUpTest implements ClientTest {
  private static final BlockPos SHELF = new BlockPos(0, 65, 0);

  @Override
  public void runTest(ClientTestContext context) {
    try (ClientWorld world = context.worldBuilder().survival().stopTime(true).create()) {
      world.setBlock(SHELF, "minecraft:oak_shelf[facing=south]");
      world.teleport(0.5, 65.0, 3.5);
      world.lookAt(SHELF);
      context.waitTicks(2);

      world.setMainHandItem("minecraft:snowball", 16);
      world.setOffHandItem("minecraft:dirt", 8);
      BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(SHELF), Direction.SOUTH, SHELF, false);
      sneaking(context, world, () -> context.runOnClient((mc) -> {
        // the packets a vanilla client sends for one sneak-click, in order
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
        mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        mc.gameMode.useItemOn(mc.player, InteractionHand.OFF_HAND, hit);
        mc.gameMode.useItem(mc.player, InteractionHand.OFF_HAND);
      }));
      world.settle();

      List<ItemStack> items = world.containerSnapshot(SHELF);
      check(items.get(1).is(Items.SNOWBALL) && items.get(1).getCount() == 1,
          "the sneak-click should put a single snowball on the shelf, found " + items);
      check(world.getStat(Stats.ITEM_USED.get(Items.SNOWBALL)) == 0, "the follow-up use should not throw a snowball");
      check(world.computeOnServerPlayer((player) -> player.getMainHandItem().getCount()) == 15,
          "only the snowball on the shelf should leave the hand");
      check(world.getStat(Stats.ITEM_USED.get(Items.DIRT)) == 0, "the off hand's follow-up should not place dirt");
      check(world.computeOnServerPlayer((player) -> player.level().getBlockState(SHELF.south()).isAir()),
          "the off hand's follow-up should not place dirt in front of the shelf");
      check(world.computeOnServerPlayer((player) -> player.getOffhandItem().getCount()) == 8,
          "the off hand should keep its dirt");

      context.waitTicks(5);
      world.useItem();
      world.settle();
      check(world.getStat(Stats.ITEM_USED.get(Items.SNOWBALL)) == 1, "a later, separate use should still throw");
      check(world.computeOnServerPlayer((player) -> player.getMainHandItem().getCount()) == 14,
          "a later, separate use should take a snowball");
    }
  }
}
