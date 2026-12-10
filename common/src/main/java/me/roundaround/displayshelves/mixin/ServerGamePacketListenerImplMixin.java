package me.roundaround.displayshelves.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import me.roundaround.displayshelves.ShelfClicks;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Drops the follow-up use packets a client without the mod sends after a sneak-click that put one
 * item on a shelf, so one click doesn't also throw, eat or place the held item.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
  @Unique
  private static final int MAX_FOLLOW_UPS = 3;

  @Shadow
  public ServerPlayer player;

  @Shadow
  public abstract void ackBlockChangesUpTo(int sequence);

  @Unique
  private int displayshelves$placedSequence;
  @Unique
  private int displayshelves$placedTick = -2;

  @WrapOperation(
      method = "handleUseItemOn", at = @At(
      value = "INVOKE",
      target = "Lnet/minecraft/server/level/ServerPlayerGameMode;useItemOn" +
               "(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/level/Level;" +
               "Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;" +
               "Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;"
  )
  )
  private InteractionResult rememberPlaceOne(
      ServerPlayerGameMode gameMode,
      ServerPlayer player,
      Level level,
      ItemStack stack,
      InteractionHand hand,
      BlockHitResult hit,
      Operation<InteractionResult> original,
      @Local(argsOnly = true) ServerboundUseItemOnPacket packet
  ) {
    boolean placeOne = player.isSecondaryUseActive() && ShelfClicks.sneakReachesShelf(level, player, hand, hit);
    InteractionResult result = original.call(gameMode, player, level, stack, hand, hit);
    if (placeOne && result.consumesAction()) {
      this.displayshelves$placedSequence = packet.getSequence();
      this.displayshelves$placedTick = player.level().getServer().getTickCount();
    }
    return result;
  }

  // hooked before the ack: NeoForge 26.1/26.2 write the ack field instead of calling ackBlockChangesUpTo
  @Inject(
      method = "handleUseItemOn", at = @At(
      value = "INVOKE",
      target = "Lnet/minecraft/network/protocol/game/ServerboundUseItemOnPacket;getSequence()I",
      ordinal = 0
  ), cancellable = true
  )
  private void dropOffHandFollowUp(ServerboundUseItemOnPacket packet, CallbackInfo ci) {
    if (packet.getHand() != InteractionHand.OFF_HAND || !this.displayshelves$isFollowUp(packet.getSequence())) {
      return;
    }
    this.ackBlockChangesUpTo(packet.getSequence());
    BlockHitResult hit = packet.getHitResult();
    ServerLevel level = this.player.level();
    this.player.connection.send(new ClientboundBlockUpdatePacket(level, hit.getBlockPos()));
    this.player.connection.send(new ClientboundBlockUpdatePacket(
        level,
        hit.getBlockPos().relative(hit.getDirection())
    ));
    ci.cancel();
  }

  @Inject(
      method = "handleUseItem", at = @At(
      value = "INVOKE",
      target = "Lnet/minecraft/network/protocol/game/ServerboundUseItemPacket;getSequence()I",
      ordinal = 0
  ), cancellable = true
  )
  private void dropUseFollowUp(ServerboundUseItemPacket packet, CallbackInfo ci) {
    if (this.displayshelves$isFollowUp(packet.getSequence())) {
      this.ackBlockChangesUpTo(packet.getSequence());
      this.player.containerMenu.sendAllDataToRemote();
      ci.cancel();
    }
  }

  @Unique
  private boolean displayshelves$isFollowUp(int sequence) {
    int step = sequence - this.displayshelves$placedSequence;
    int ticks = this.player.level().getServer().getTickCount() - this.displayshelves$placedTick;
    return step >= 1 && step <= MAX_FOLLOW_UPS && ticks <= 1;
  }
}
