package me.roundaround.displayshelves.forge;

import me.roundaround.trove.forge.TroveForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("displayshelves")
public final class DisplayShelvesForgeMod {
  public DisplayShelvesForgeMod(FMLJavaModLoadingContext context) {
    TroveForge.bootstrap(context);
  }
}
