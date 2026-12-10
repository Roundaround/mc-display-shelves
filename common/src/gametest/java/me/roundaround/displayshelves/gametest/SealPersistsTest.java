package me.roundaround.displayshelves.gametest;

import me.roundaround.allay.api.gametest.ServerGameTest;
import me.roundaround.displayshelves.generated.Constants;
import me.roundaround.trove.gametest.ServerTest;
import me.roundaround.trove.gametest.ServerTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShelfBlockEntity;

import static me.roundaround.displayshelves.gametest.ShelfTestSupport.check;
import static me.roundaround.displayshelves.gametest.ShelfTestSupport.placeShelf;

/**
 * The seal is saved with the shelf and read back; an unsealed shelf saves exactly what vanilla
 * does, and the seal is never sent to clients.
 */
@ServerGameTest
public class SealPersistsTest implements ServerTest {
  private static final BlockPos SHELF = new BlockPos(8, 200, 72);
  private static final String SEALED_KEY = Constants.MOD_ID + ":sealed";

  @Override
  public void runTest(ServerTestContext context) {
    context.forceLoadChunk(SHELF);
    context.onCleanup(() -> context.setBlock(SHELF, Blocks.AIR));

    context.runOnServer((server) -> {
      ServerLevel level = server.overworld();
      ShelfBlockEntity shelf = placeShelf(level, SHELF);

      check(!shelf.saveWithFullMetadata(level.registryAccess()).contains(SEALED_KEY),
          "an unsealed shelf should save no seal");
      check(!reload(level, shelf).displayshelves$isSealed(), "a fresh shelf should load unsealed");

      check(shelf.displayshelves$setSealed(true), "sealing a fresh shelf should report a change");
      check(!shelf.displayshelves$setSealed(true), "sealing a sealed shelf should report no change");
      check(reload(level, shelf).displayshelves$isSealed(), "a sealed shelf should still be sealed after a reload");
      check(!shelf.getUpdateTag(level.registryAccess()).contains(SEALED_KEY), "the seal should not be sent to clients");
    });
  }

  private static ShelfBlockEntity reload(ServerLevel level, ShelfBlockEntity shelf) {
    CompoundTag tag = shelf.saveWithFullMetadata(level.registryAccess());
    BlockEntity loaded = BlockEntity.loadStatic(SHELF, shelf.getBlockState(), tag, level.registryAccess());
    check(loaded instanceof ShelfBlockEntity, "the saved shelf should load back as a shelf");
    return (ShelfBlockEntity) loaded;
  }
}
