package com.vcraft.reborn.client.advancements.mixin;

import com.vcraft.reborn.client.advancements.AdvancementChatFallback;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatComponent.class)
public class ChatComponentAdvancementMessageMixin {
    @Inject(method = "addServerSystemMessage", at = @At("HEAD"))
    private void observeServerSystemMessage(Component var1, CallbackInfo var2) {
        AdvancementChatFallback.observeServerMessage(var1);
    }
}
