package me.roundaround.displayshelves.mixin;

import me.roundaround.displayshelves.generated.Constants;
import me.roundaround.displayshelves.interfaces.ShelfBlockEntityExtensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ListBackedContainer;
import net.minecraft.world.level.block.entity.ShelfBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShelfBlockEntity.class)
public abstract class ShelfBlockEntityMixin extends BlockEntity implements ListBackedContainer,
    ShelfBlockEntityExtensions {
  @Unique
  private static final String SEALED_KEY = Constants.MOD_ID + ":sealed";

  @Unique
  private boolean displayshelves$sealed;

  protected ShelfBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
    super(type, pos, state);
  }

  @Shadow
  public abstract void setChanged(Holder.@Nullable Reference<GameEvent> event);

  @Inject(method = "loadAdditional", at = @At("RETURN"))
  private void loadSealed(ValueInput input, CallbackInfo ci) {
    this.displayshelves$sealed = input.getBooleanOr(SEALED_KEY, false);
  }

  @Inject(method = "saveAdditional", at = @At("RETURN"))
  private void saveSealed(ValueOutput output, CallbackInfo ci) {
    if (this.displayshelves$sealed) {
      output.putBoolean(SEALED_KEY, true);
    }
  }

  @Override
  public boolean displayshelves$isSealed() {
    return this.displayshelves$sealed;
  }

  @Override
  public boolean displayshelves$setSealed(boolean sealed) {
    if (this.displayshelves$sealed == sealed) {
      return false;
    }
    this.displayshelves$sealed = sealed;
    this.setChanged(null);
    return true;
  }

  @Override
  public boolean canPlaceItem(int slot, ItemStack stack) {
    return !this.displayshelves$sealed && ListBackedContainer.super.canPlaceItem(slot, stack);
  }

  @Override
  public boolean canTakeItem(Container into, int slot, ItemStack stack) {
    return !this.displayshelves$sealed && ListBackedContainer.super.canTakeItem(into, slot, stack);
  }
}
