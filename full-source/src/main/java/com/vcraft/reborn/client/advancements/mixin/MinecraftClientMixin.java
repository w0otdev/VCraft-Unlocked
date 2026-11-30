package com.vcraft.reborn.client.advancements.mixin;

import com.vcraft.reborn.client.advancements.screens.AdvancementReloadedScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.multiplayer.ClientAdvancements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Gui.class)
public class MinecraftClientMixin {
    @Redirect(
        method = "handleKeybinds",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V")
    )
    private void replaceAdvancementsScreen(Gui var1, Screen var2) {
        if (var2 instanceof AdvancementsScreen) {
            ClientAdvancements var3 = Minecraft.getInstance().player.connection.getAdvancements();
            var1.setScreen(new AdvancementReloadedScreen(var3));
        } else {
            var1.setScreen(var2);
        }
    }
}
