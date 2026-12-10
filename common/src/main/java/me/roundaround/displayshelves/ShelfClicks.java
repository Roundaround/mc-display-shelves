package me.roundaround.displayshelves;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.world.level.block.entity.ShelfBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

import java.util.OptionalInt;

/**
 * What a main-hand click on one of a shelf's three slots does: sneak + use places a single item,
 * honeycomb seals the shelf, an axe unseals it, and a sealed shelf refuses everything else.
 */
public final class ShelfClicks {
  private ShelfClicks() {
  }

  /** Whether a sneaking click should still reach the shelf, instead of going straight to the held item. */
  public static boolean sneakReachesShelf(Level level, Player player, InteractionHand hand, BlockHitResult hit) {
    return hand == InteractionHand.MAIN_HAND &&
           !player.getMainHandItem().isEmpty() &&
           hitSlot(level.getBlockState(hit.getBlockPos()), hit).isPresent();
  }

  /** The outcome of a click on a shelf's slots, or null to leave it to vanilla. */
  public static @Nullable InteractionResult route(
      ItemStack held,
      BlockState state,
      Level level,
      BlockPos pos,
      Player player,
      InteractionHand hand,
      BlockHitResult hit
  ) {
    if (hand != InteractionHand.MAIN_HAND || !(level.getBlockEntity(pos) instanceof ShelfBlockEntity shelf)) {
      return null;
    }
    OptionalInt slot = hitSlot(state, hit);
    if (slot.isEmpty()) {
      return null;
    }

    boolean sneaking = player.isSecondaryUseActive();
    boolean placeOne = sneaking && !held.isEmpty();
    if (!(level instanceof ServerLevel serverLevel)) {
      // only the server knows whether the shelf is sealed
      return placeOne ? InteractionResult.CONSUME : null;
    }

    if (shelf.displayshelves$isSealed()) {
      return held.is(ItemTags.AXES) && player.mayBuild() ?
          unseal(serverLevel, pos, state, shelf, held, player) :
          refuse(serverLevel, pos);
    }
    if (!sneaking && held.is(Items.HONEYCOMB) && player.mayBuild()) {
      return seal(serverLevel, pos, state, shelf, held, player);
    }
    return placeOne ? placeOne(serverLevel, pos, shelf, slot.getAsInt(), held, player) : null;
  }

  private static InteractionResult placeOne(
      ServerLevel level,
      BlockPos pos,
      ShelfBlockEntity shelf,
      int slot,
      ItemStack held,
      Player player
  ) {
    ItemStack current = shelf.getItem(slot);
    if (current.getCount() == 1 && ItemStack.isSameItemSameComponents(current, held)) {
      return InteractionResult.CONSUME;
    }

    ItemStack previous = shelf.swapItemNoUpdate(slot, held.consumeAndReturn(1, player));
    if (!previous.isEmpty()) {
      player.getInventory().placeItemBackInInventory(previous, Prediction.SERVER_ONLY);
    }
    shelf.setChanged(GameEvent.ITEM_INTERACT_FINISH);
    level.playSound(
        null,
        pos,
        previous.isEmpty() ? SoundEvents.SHELF_PLACE_ITEM : SoundEvents.SHELF_SINGLE_SWAP,
        SoundSource.BLOCKS,
        1f,
        1f
    );
    return InteractionResult.SUCCESS_SERVER;
  }

  private static InteractionResult seal(
      ServerLevel level,
      BlockPos pos,
      BlockState state,
      ShelfBlockEntity shelf,
      ItemStack held,
      Player player
  ) {
    shelf.displayshelves$setSealed(true);
    player.awardStat(Stats.ITEM_USED.get(held.getItem()));
    held.consume(1, player);
    level.levelEvent(null, LevelEvent.PARTICLES_WAX_ON, pos, 0);
    level.playSound(null, pos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1f, 1f);
    level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
    return InteractionResult.SUCCESS_SERVER;
  }

  private static InteractionResult unseal(
      ServerLevel level,
      BlockPos pos,
      BlockState state,
      ShelfBlockEntity shelf,
      ItemStack held,
      Player player
  ) {
    shelf.displayshelves$setSealed(false);
    held.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
    level.levelEvent(null, LevelEvent.PARTICLES_WAX_OFF, pos, 0);
    level.playSound(null, pos, SoundEvents.AXE_WAX_OFF.value(), SoundSource.BLOCKS, 1f, 1f);
    level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
    return InteractionResult.SUCCESS_SERVER;
  }

  private static InteractionResult refuse(ServerLevel level, BlockPos pos) {
    level.playSound(null, pos, SoundEvents.WAXED_SIGN_INTERACT_FAIL, SoundSource.BLOCKS);
    return InteractionResult.SUCCESS_SERVER;
  }

  private static OptionalInt hitSlot(BlockState state, BlockHitResult hit) {
    return state.getBlock() instanceof ShelfBlock shelf ?
        shelf.getHitSlot(hit, state.getValue(ShelfBlock.FACING)) :
        OptionalInt.empty();
  }
}
