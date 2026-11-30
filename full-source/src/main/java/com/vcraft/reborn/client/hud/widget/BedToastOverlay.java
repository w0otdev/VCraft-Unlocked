package com.vcraft.reborn.client.hud.widget;

import com.vcraft.reborn.client.hud.manager.HudConfig;
import com.vcraft.reborn.client.hud.manager.HudWidget;
import com.vcraft.reborn.client.hud.util.BedWarsHudUtil;
import com.vcraft.reborn.client.hud.util.HudDraw;
import com.vcraft.reborn.client.motion.Ease;
import com.vcraft.reborn.client.motion.MotionClock;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public final class BedToastOverlay extends HudWidget {
    private static final int MAX_TOASTS = 5;
    private static final long IN_MS = 700L;
    private static final long HOLD_MS = 2000L;
    private static final long OUT_MS = 750L;
    private static final long LIFE_MS = 3450L;
    private static final long DUPLICATE_MS = 250L;
    private static final long RESTACK_MS = 600L;
    private static final int BOX_HEIGHT = 4 + Math.max(16, 20);
    private static final int PITCH = BOX_HEIGHT + 4;
    private static final int SLIDE_MARGIN = 12;
    private static final int ICON = 16;
    private static final int TEXT_X = 24;
    private static final int RED = -43691;
    private static final int YELLOW = -171;
    private static final int AQUA = -11141121;
    private static final int GREEN = -11141291;
    private static final int WHITE = -1;
    private static final String TEXTURES = "textures/hud/bedwars/";
    private static final Identifier BORDER_ICON = icon("border.png");
    private static final Identifier DIAMOND_ICON = icon("diamond.png");
    private static final Identifier EMERALD_ICON = icon("emerald.png");
    private static final Identifier ELIMINATION_ICON = icon("elimination.png");
    private static final String PREVIEW_TITLE = "Your Bed";
    private static final String PREVIEW_SUBTITLE = "destroyed by Player";
    private static BedToastOverlay instance;
    private static boolean eventsRegistered;
    private final List<BedToastOverlay.Toast> toasts = new ArrayList<>();
    private ItemStack bedIcon;
    private String lastMessage;
    private long lastMessageMs;
    private float restackFrom;
    private long restackStart = -1L;

    private ItemStack bedIcon() {
        if (this.bedIcon == null) {
            this.bedIcon = new ItemStack(Items.BED.red());
        }

        return this.bedIcon;
    }

    private BedToastOverlay() {
        super("bed_toast_overlay", "Bed Toast");
        this.fallbackLayout(0.98F, 0.037037037F, true, true);
    }

    public static BedToastOverlay getInstance() {
        if (instance == null) {
            instance = new BedToastOverlay();
        }

        return instance;
    }

    @Override
    public void onLevelChanged() {
        this.toasts.clear();
    }

    public static void registerEvents() {
        if (!eventsRegistered) {
            eventsRegistered = true;
            ClientReceiveMessageEvents.CHAT.register((var0, var1, var2, var3, var4) -> {
                if (var2 == null) {
                    getInstance().onMessage(var0.getString());
                }
            });
            ClientReceiveMessageEvents.GAME.register((var0, var1) -> {
                if (!var1) {
                    getInstance().onMessage(var0.getString());
                }
            });
        }
    }

    private static Identifier icon(String var0) {
        return Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/hud/bedwars/" + var0);
    }

    private void onMessage(String var1) {
        if (!this.isVisible()) {
            this.toasts.clear();
        } else {
            String var3 = BedWarsHudUtil.clean(var1);
            if (!var3.isEmpty()) {
                long var4 = MotionClock.now();
                if (!var3.equals(this.lastMessage) || var4 - this.lastMessageMs >= 250L) {
                    this.lastMessage = var3;
                    this.lastMessageMs = var4;
                    String var6 = BedWarsHudUtil.normalized(var3);
                    if (var6.contains("world border")) {
                        this.push("World Border", "is starting to narrow down!", -43691, -171, BORDER_ICON, null, var4);
                    }

                    if (var6.contains("diamond generators")) {
                        this.push("Diamond Generators", "have been upgraded!", -11141121, -171, DIAMOND_ICON, null, var4);
                    }

                    if (var6.contains("emerald generators")) {
                        this.push("Emerald Generators", "have been upgraded!", -11141291, -171, EMERALD_ICON, null, var4);
                    }

                    String var2;
                    if ((var2 = teamBetween(var3, var6, "elimination >", "team")) != null) {
                        this.push("ELIMINATION", var2 + " Team has been eliminated!", -43691, teamColor(var2), ELIMINATION_ICON, null, var4);
                    }

                    String var7 = destroyerName(var3, var6);
                    if (ownBedDestroyed(var6) && var7 != null) {
                        this.push("Your Bed", "destroyed by " + var7, -1, -43691, null, this.bedIcon(), var4);
                    } else {
                        String var8 = teamBetween(var3, var6, "bed >", "bed");
                        if (var8 != null && var7 != null) {
                            this.push(var8 + " Bed", "destroyed by " + var7, teamColor(var8), -43691, null, this.bedIcon(), var4);
                        }
                    }
                }
            }
        }
    }

    private static boolean ownBedDestroyed(String var0) {
        return var0.contains("your bed has been destroyed")
            || var0.contains("your bed was destroyed")
            || var0.contains("giuong cua ban") && var0.contains("pha");
    }

    private static String teamBetween(String var0, String var1, String var2, String var3) {
        int var4 = var1.indexOf(var2);
        if (var4 < 0) {
            return null;
        }

        int var5 = var4 + var2.length();
        int var6 = var1.indexOf(var3, var5);
        if (var6 < 0) {
            return null;
        }

        String var7 = slice(var0, var5, var6).trim();
        return var7.isEmpty() ? null : var7.substring(0, 1).toUpperCase(Locale.ROOT) + var7.substring(1).toLowerCase(Locale.ROOT);
    }

    private static String destroyerName(String var0, String var1) {
        String var2 = " by ";
        int var3 = var1.indexOf(var2);
        if (var3 < 0) {
            var2 = " boi ";
            var3 = var1.indexOf(var2);
        }

        if (var3 < 0) {
            return null;
        }

        String var4 = slice(var0, var3 + var2.length(), var0.length()).trim();
        if (var4.endsWith("!")) {
            var4 = var4.substring(0, var4.length() - 1);
        }

        return var4.isEmpty() ? null : var4;
    }

    private static String slice(String var0, int var1, int var2) {
        int var3 = Math.max(0, Math.min(var1, var0.length()));
        int var4 = Math.max(var3, Math.min(var2, var0.length()));
        return var0.substring(var3, var4);
    }

    private static int teamColor(String var0) {
        return switch (var0.toLowerCase(Locale.ROOT)) {
            case "red" -> -43691;
            case "green" -> -11141291;
            case "yellow" -> -171;
            case "blue" -> -11184641;
            case "purple" -> -5614081;
            case "aqua" -> -11141121;
            case "pink" -> -43521;
            case "gray", "grey" -> -5592406;
            default -> -1;
        };
    }

    private void push(String var1, String var2, int var3, int var4, Identifier var5, ItemStack var6, long var7) {
        if (this.toasts.size() >= 5) {
            this.toasts.remove(0);
        }

        this.toasts.add(new BedToastOverlay.Toast(var1, var2, var3, var4, var5, var6, var7));
    }

    private static int boxWidth(Font var0, String var1, String var2) {
        return 28 + Math.max(var0.width(var1), var0.width(var2));
    }

    @Override
    public int getWidth() {
        return boxWidth(mc().font, "Your Bed", "destroyed by Player");
    }

    @Override
    public int getHeight() {
        return BOX_HEIGHT;
    }

    @Override
    public int screenX(int var1) {
        return Math.round(this.config().posX * var1 - this.scaledWidth());
    }

    @Override
    public float posXFromScreenX(int var1, int var2) {
        return (float)(var1 + this.scaledWidth()) / var2;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        long var3 = MotionClock.now();
        this.expire(var3);
        if (!this.toasts.isEmpty()) {
            Font var5 = mc().font;
            HudConfig.WidgetConfig var6 = this.config();
            int var7 = this.getWidth();
            float var8 = this.restackOffset(var3);
            Matrix3x2fStack var9 = var1.pose();

            for (int var10 = 0; var10 < this.toasts.size(); var10++) {
                BedToastOverlay.Toast var11 = this.toasts.get(var10);
                int var12 = boxWidth(var5, var11.title(), var11.subtitle());
                float var13 = slide(var3 - var11.start());
                float var14 = var7 - var12 + var13 * (var12 + 12);
                float var15 = var10 * PITCH + var8;
                var9.pushMatrix();
                var9.translate(var14, var15);
                drawToast(var1, var5, var6, var11, var12);
                var9.popMatrix();
            }
        }
    }

    @Override
    public void extractEditorRenderState(GuiGraphicsExtractor var1, DeltaTracker var2) {
        this.expire(MotionClock.now());
        if (this.toasts.isEmpty()) {
            this.renderPreviewContent(var1);
        } else {
            this.extractRenderState(var1, var2);
        }
    }

    @Override
    protected void renderPreviewContent(GuiGraphicsExtractor var1) {
        Font var2 = mc().font;
        BedToastOverlay.Toast var3 = new BedToastOverlay.Toast("Your Bed", "destroyed by Player", -1, -43691, null, this.bedIcon(), 0L);
        drawToast(var1, var2, this.config(), var3, boxWidth(var2, "Your Bed", "destroyed by Player"));
    }

    private void expire(long var1) {
        while (!this.toasts.isEmpty() && var1 - this.toasts.get(0).start() >= 3450L) {
            this.toasts.remove(0);
            this.restackFrom = this.restackOffset(var1) + PITCH;
            this.restackStart = var1;
        }
    }

    private float restackOffset(long var1) {
        if (this.restackStart < 0L) {
            return 0.0F;
        } else {
            float var3 = (float)(var1 - this.restackStart) / 600.0F;
            if (var3 >= 1.0F) {
                this.restackStart = -1L;
                return 0.0F;
            } else {
                return this.restackFrom * (1.0F - easeInOutQuad(var3));
            }
        }
    }

    private static float slide(long var0) {
        if (var0 < 700L) {
            return 1.0F - Ease.outCubic((float)var0 / 700.0F);
        }

        if (var0 < 2700L) {
            return 0.0F;
        }

        float var2 = Ease.clamp01((float)(var0 - 700L - 2000L) / 750.0F);
        return var2 * var2 * var2 * var2 * var2;
    }

    private static float easeInOutQuad(float var0) {
        float var1 = Ease.clamp01(var0);
        return var1 < 0.5F ? 2.0F * var1 * var1 : 1.0F - (-2.0F * var1 + 2.0F) * (-2.0F * var1 + 2.0F) / 2.0F;
    }

    private static void drawToast(GuiGraphicsExtractor var0, Font var1, HudConfig.WidgetConfig var2, BedToastOverlay.Toast var3, int var4) {
        if (var2.showBackground) {
            HudDraw.pill(var0, 0, 0, var4, BOX_HEIGHT, var2.backgroundColor);
        }

        int var5 = (BOX_HEIGHT - 16) / 2;
        if (var3.item() != null) {
            var0.item(var3.item(), 4, var5);
        } else if (var3.texture() != null) {
            var0.blit(RenderPipelines.GUI_TEXTURED, var3.texture(), 4, var5, 0.0F, 0.0F, 16, 16, 16, 16);
        }

        int var6 = (BOX_HEIGHT - 20) / 2;
        var0.text(var1, var3.title(), 24, var6, var3.titleColor(), true);
        var0.text(var1, var3.subtitle(), 24, var6 + 9 + 2, var3.subtitleColor(), true);
    }

    private record Toast(String title, String subtitle, int titleColor, int subtitleColor, Identifier texture, ItemStack item, long start) {
    }
}
