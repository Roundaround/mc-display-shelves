package me.roundaround.displayshelves.interfaces;

import me.roundaround.allay.api.InjectedInterface;

@InjectedInterface
public interface ShelfBlockEntityExtensions {
  default boolean displayshelves$isSealed() {
    return false;
  }

  /** Seal or unseal the shelf; false if it already was. */
  default boolean displayshelves$setSealed(boolean sealed) {
    return false;
  }
}
