package com.vcraft.reborn.client.hud.util;

import com.vcraft.reborn.client.motion.MotionClock;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class ItemCooldownFx {
    private static final int OVERLAY = -1719140348;
    private static final int SCAN_LINE = 1308622847;
    private static final int SCAN_FILL = 1728053247;
    private static final long SEEN_WINDOW_MS = 250L;
    private static final long FLASH_MS = 500L;
    private static final long PRUNE_MS = 5000L;
    private static final Map<Identifier, ItemCooldownFx.State> STATES = new HashMap<>();

    private ItemCooldownFx() {
    }

    public static void drawOverlay(GuiGraphicsExtractor var0, ItemStack var1, int var2, int var3) {
        Minecraft var4 = Minecraft.getInstance();
        LocalPlayer var5 = var4.player;
        if (var5 != null && !var1.isEmpty()) {
            ItemCooldowns var6 = var5.getCooldowns();
            float var7 = var6.getCooldownPercent(var1, var4.getDeltaTracker().getGameTimeDeltaPartialTick(true));
            if (!(var7 <= 1.0E-4F)) {
                ItemCooldownFx.State var8 = STATES.computeIfAbsent(var6.getCooldownGroup(var1), var0x -> new ItemCooldownFx.State());
                var8.active = true;
                var8.lastSeenMs = MotionClock.now();
                var0.fill(var2, var3, var2 + 16, var3 + 16, -1719140348);
                int var9 = Math.max(1, var4.getWindow().getGuiScale());
                int var10 = 16 * var9;
                int var11 = var2 * var9;
                int var12 = var3 * var9;
                int var13 = Math.min(var10 - 1, (int)((1.0F - var7) * var10));
                Matrix3x2fStack var14 = var0.pose();
                var14.pushMatrix();
                var14.scale(1.0F / var9, 1.0F / var9);
                var0.fill(var11, var12 + var13, var11 + var10, var12 + var13 + 1, 1308622847);
                if (var13 + 1 < var10) {
                    var0.fill(var11, var12 + var13 + 1, var11 + var10, var12 + var10, 1728053247);
                }

                var14.popMatrix();
            }
        }
    }

    public static void drawFinishFlash(GuiGraphicsExtractor var0, ItemStack var1, int var2, int var3) {
        LocalPlayer var4 = Minecraft.getInstance().player;
        if (var4 != null && !var1.isEmpty() && !STATES.isEmpty()) {
            long var5 = MotionClock.now();
            ItemCooldowns var7 = var4.getCooldowns();
            ItemCooldownFx.State var8 = STATES.get(var7.getCooldownGroup(var1));
            if (var8 != null) {
                if (var8.active && !var7.isOnCooldown(var1)) {
                    var8.active = false;
                    if (var5 - var8.lastSeenMs <= 250L) {
                        var8.flashStartMs = var5;
                    }
                }

                if (var8.flashStartMs > 0L) {
                    long var9 = var5 - var8.flashStartMs;
                    if (var9 < 500L) {
                        int var11 = Math.round((1.0F - (float)var9 / 500.0F) * 255.0F);
                        var0.fill(var2, var3, var2 + 16, var3 + 16, var11 << 24 | 16777215);
                    } else {
                        var8.flashStartMs = 0L;
                    }
                }
            }

            Iterator var12 = STATES.values().iterator();

            while (var12.hasNext()) {
                ItemCooldownFx.State var10 = (ItemCooldownFx.State)var12.next();
                if (!var10.active && var10.flashStartMs == 0L && var5 - var10.lastSeenMs > 5000L) {
                    var12.remove();
                }
            }
        }
    }

    private static final class State {
        boolean active;
        long lastSeenMs;
        long flashStartMs;
    }
}
