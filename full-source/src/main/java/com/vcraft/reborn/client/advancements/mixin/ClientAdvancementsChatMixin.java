package com.vcraft.reborn.client.advancements.mixin;

import com.vcraft.reborn.client.advancements.AdvancementChatFallback;
import java.util.Map.Entry;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientAdvancements.class)
public class ClientAdvancementsChatMixin {
    @Shadow
    @Final
    private Minecraft minecraft;
    @Shadow
    @Final
    private AdvancementTree tree;

    @Inject(method = "update", at = @At("TAIL"))
    private void queueMissingChatAnnouncements(ClientboundUpdateAdvancementsPacket var1, CallbackInfo var2) {
        if (!var1.shouldReset() && var1.showAdvancements() && this.minecraft.player != null) {
            for (Entry var4 : var1.progress().entrySet()) {
                DisplayInfo var5;
                AdvancementNode var6;
                if (((AdvancementProgress)var4.getValue()).isDone()
                    && (var6 = this.tree.get((Identifier)var4.getKey())) != null
                    && (var5 = var6.advancement().display().orElse(null)) != null
                    && var5.announceToChat()) {
                    AdvancementChatFallback.queue(var6.holder(), var5);
                }
            }
        }
    }
}
