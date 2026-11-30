package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.performance.Config;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Environment(EnvType.CLIENT)
@Mixin(Hud.class)
public abstract class ScoreboardSidebarNoScoresMixin {
    @ModifyArgs(
        method = "lambda$displayScoreboardSidebar$1(Lnet/minecraft/world/scores/Scoreboard;Lnet/minecraft/network/chat/numbers/NumberFormat;Lnet/minecraft/world/scores/PlayerScoreEntry;)Lnet/minecraft/client/gui/Hud$1DisplayEntry;",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Hud$1DisplayEntry;<init>(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/Component;I)V"
        ),
        require = 0
    )
    private void vcraft$hideScore(Args var1) {
        if (Config.scoreboardNumbersHidden()) {
            var1.set(1, Component.empty());
            var1.set(2, 0);
        }
    }

    @ModifyArg(
        method = "displayScoreboardSidebar",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V"
        ),
        index = 5
    )
    private boolean vcraft$shadowedText(boolean var1) {
        return Config.scoreboardNumbersHidden() || var1;
    }
}
