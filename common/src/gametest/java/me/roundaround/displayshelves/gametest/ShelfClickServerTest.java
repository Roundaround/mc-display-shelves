package me.roundaround.displayshelves.gametest;

import me.roundaround.allay.api.gametest.ServerGameTest;
import me.roundaround.trove.gametest.ServerTest;
import me.roundaround.trove.gametest.ServerTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ShelfBlockEntity;

import static me.roundaround.displayshelves.gametest.ShelfTestSupport.check;
import static me.roundaround.displayshelves.gametest.ShelfTestSupport.checkSlot;
import static me.roundaround.displayshelves.gametest.ShelfTestSupport.click;
import static me.roundaround.displayshelves.gametest.ShelfTestSupport.hold;
import static me.roundaround.displayshelves.gametest.ShelfTestSupport.placeShelf;

/**
 * Sneak + use puts one item on the clicked slot and hands back what was there; honeycomb seals the
 * shelf, after which nothing goes on or comes off by hand until an axe scrapes the wax off.
 */
@ServerGameTest
public class ShelfClickServerTest implements ServerTest {
  private static final BlockPos SHELF = new BlockPos(8, 200, 40);

  @Override
  public void runTest(ServerTestContext context) {
    context.forceLoadChunk(SHELF);
    context.onCleanup(() -> context.setBlock(SHELF, Blocks.AIR));
    ServerPlayer player = context.spawnPlayer();

    context.runOnServer((server) -> {
      ShelfBlockEntity shelf = placeShelf(server.overworld(), SHELF);

      hold(player, new ItemStack(Items.APPLE, 16));
      check(click(player, SHELF, 1, true).consumesAction(), "sneak + use with an item should reach the shelf");
      checkSlot(shelf, 1, new ItemStack(Items.APPLE), "sneak + use should place a single apple");
      check(player.getMainHandItem().getCount() == 15, "sneak + use should take only one apple from the hand");

      click(player, SHELF, 1, true);
      checkSlot(shelf, 1, new ItemStack(Items.APPLE), "a second sneak-click with the same item should change nothing");
      check(player.getMainHandItem().getCount() == 15, "a second sneak-click with the same item should keep the hand");

      hold(player, new ItemStack(Items.STICK, 4));
      click(player, SHELF, 1, true);
      checkSlot(shelf, 1, new ItemStack(Items.STICK), "sneak + use on a filled slot should swap down to one stick");
      check(player.getMainHandItem().getCount() == 3, "the swap should take one stick from the hand");
      check(player.getInventory().countItem(Items.APPLE) == 1, "the swapped-out apple should go back to the inventory");

      click(player, SHELF, 0, false);
      checkSlot(shelf, 0, new ItemStack(Items.STICK, 3), "a plain click should still put the whole stack on, as in vanilla");
      check(player.getMainHandItem().isEmpty(), "a plain click should still empty the hand, as in vanilla");

      hold(player, new ItemStack(Items.HONEYCOMB, 2));
      click(player, SHELF, 2, true);
      checkSlot(shelf, 2, new ItemStack(Items.HONEYCOMB), "sneak + use with honeycomb should place it, not seal");
      check(!shelf.displayshelves$isSealed(), "sneak + use with honeycomb should not seal the shelf");
      click(player, SHELF, 1, false);
      check(shelf.displayshelves$isSealed(), "using honeycomb on the shelf should seal it");
      check(player.getMainHandItem().isEmpty(), "sealing should use up one honeycomb");
      checkSlot(shelf, 1, new ItemStack(Items.STICK), "sealing should leave the shelf's items alone");

      hold(player, new ItemStack(Items.APPLE, 5));
      click(player, SHELF, 1, false);
      click(player, SHELF, 1, true);
      check(player.getMainHandItem().getCount() == 5, "a sealed shelf should refuse items from the hand");
      checkSlot(shelf, 1, new ItemStack(Items.STICK), "a sealed shelf should keep its items");

      hold(player, ItemStack.EMPTY);
      click(player, SHELF, 1, false);
      check(player.getMainHandItem().isEmpty(), "an empty hand should not take from a sealed shelf");
      checkSlot(shelf, 1, new ItemStack(Items.STICK), "an empty hand should not take from a sealed shelf");

      hold(player, new ItemStack(Items.HONEYCOMB));
      click(player, SHELF, 1, false);
      check(player.getMainHandItem().getCount() == 1, "honeycomb on a sealed shelf should not be used up");

      hold(player, new ItemStack(Items.IRON_AXE));
      click(player, SHELF, 1, false);
      check(!shelf.displayshelves$isSealed(), "an axe should scrape the wax off");
      check(player.getMainHandItem().getDamageValue() == 1, "scraping the wax off should cost the axe one durability");

      hold(player, ItemStack.EMPTY);
      click(player, SHELF, 1, false);
      check(player.getMainHandItem().is(Items.STICK), "an unsealed shelf should hand its items back again");
    });
  }
}
