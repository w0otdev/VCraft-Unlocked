package com.vcraft.reborn.client.particles;

import com.vcraft.reborn.client.particles.armor.ArmorProtectionSparkle;
import com.vcraft.reborn.client.particles.combat.LungeTrail;
import com.vcraft.reborn.client.particles.endportal.EndPortalActivationRay;
import com.vcraft.reborn.client.particles.endportal.EndPortalFrameEyeEffect;
import com.vcraft.reborn.client.particles.entity.AnimalHeart;
import com.vcraft.reborn.client.particles.entity.BurningFireDust;
import com.vcraft.reborn.client.particles.entity.CreeperCharge;
import com.vcraft.reborn.client.particles.entity.EnderDragonBreath;
import com.vcraft.reborn.client.particles.entity.GoldenAppleAura;
import com.vcraft.reborn.client.particles.entity.JumpBoost;
import com.vcraft.reborn.client.particles.entity.SoulFire;
import com.vcraft.reborn.client.particles.item.ItemDropGlow;
import com.vcraft.reborn.client.particles.player.PlayerDust;
import com.vcraft.reborn.client.particles.projectile.ChannelingTrident;
import com.vcraft.reborn.client.particles.projectile.EnderPearlBlink;
import com.vcraft.reborn.client.particles.projectile.ProjectileSplats;
import com.vcraft.reborn.client.particles.projectile.SplashPotionSplat;
import com.vcraft.reborn.client.particles.world.EnchantingTableGlyphField;
import com.vcraft.reborn.client.particles.world.EnderChestGlow;
import com.vcraft.reborn.client.particles.world.LavaSplash;
import com.vcraft.reborn.client.particles.world.PotionDrinkRing;
import com.vcraft.reborn.client.particles.world.WaterCircleVector;
import com.vcraft.reborn.client.particles.world.WaterSplash;
import com.vcraft.reborn.client.particles.world.Wind;
import com.vcraft.reborn.client.particles.world.WindChargeGust;
import com.vcraft.reborn.client.render.compat.DeferredBuffers;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public final class Particles {
    private static List<WorldEffect> effects = List.of();
    private static final Set<WorldEffect> scanned = Collections.newSetFromMap(new IdentityHashMap<>());
    private static ClientLevel lastLevel;

    private Particles() {
    }

    public static void initialize() {
        effects = List.of(
            ArmorProtectionSparkle.getInstance(),
            LungeTrail.getInstance(),
            Wind.getInstance(),
            EndPortalActivationRay.getInstance(),
            EndPortalFrameEyeEffect.getInstance(),
            AnimalHeart.getInstance(),
            BurningFireDust.getInstance(),
            CreeperCharge.getInstance(),
            EnderDragonBreath.getInstance(),
            GoldenAppleAura.getInstance(),
            JumpBoost.getInstance(),
            SoulFire.getInstance(),
            ItemDropGlow.getInstance(),
            PlayerDust.getInstance(),
            ChannelingTrident.getInstance(),
            EnderPearlBlink.getInstance(),
            SplashPotionSplat.getInstance(),
            ProjectileSplats.getInstance(),
            EnchantingTableGlyphField.getInstance(),
            EnderChestGlow.getInstance(),
            LavaSplash.getInstance(),
            PotionDrinkRing.getInstance(),
            WaterSplash.getInstance(),
            WaterCircleVector.getInstance(),
            WindChargeGust.getInstance()
        );
        ClientTickEvents.END_CLIENT_TICK.register(Particles::tick);
        LevelRenderEvents.COLLECT_SUBMITS.register(Particles::render);
        ClientChunkEvents.CHUNK_LOAD.register((var0, var1) -> {
            if (var0 == Minecraft.getInstance().level) {
                for (WorldEffect var3 : effects) {
                    if (var3.enabled()) {
                        var3.onChunkLoad(var0, var1);
                    }
                }
            }
        });
        ClientChunkEvents.CHUNK_UNLOAD.register((var0, var1) -> {
            if (var0 == Minecraft.getInstance().level) {
                for (WorldEffect var3 : effects) {
                    var3.onChunkUnload(var0, var1);
                }
            }
        });
    }

    public static ClientLevel clientLevel(Level var0) {
        Minecraft var1 = Minecraft.getInstance();
        return var0 != null && var0 == var1.level && var1.isSameThread() ? var1.level : null;
    }

    private static void tick(Minecraft var0) {
        ClientLevel var1 = var0.level;
        if (var1 != lastLevel) {
            lastLevel = var1;
            scanned.clear();

            for (WorldEffect var3 : effects) {
                var3.clear();
            }
        }

        if (var1 != null) {
            boolean var5 = var0.isPaused();
            if (!var5) {
                FxClock.advance();
            }

            for (WorldEffect var4 : effects) {
                if (!var4.enabled()) {
                    var4.clear();
                    scanned.remove(var4);
                } else {
                    if (var4.tracksChunks() && scanned.add(var4)) {
                        rescan(var0, var1, var4);
                    }

                    if (!var5) {
                        var4.tick(var0, var1);
                        tickPlayer(var1, var4);
                    }
                }
            }
        }
    }

    private static void tickPlayer(ClientLevel var0, WorldEffect var1) {
        if (!(var1 instanceof GoldenAppleAura var6)) {
            if (!(var1 instanceof JumpBoost var5)) {
                if (var1 instanceof PotionDrinkRing var2) {
                    for (AbstractClientPlayer var4 : var0.players()) {
                        var2.tickPlayer(var4);
                    }
                }
            } else {
                for (AbstractClientPlayer var9 : var0.players()) {
                    var5.tickPlayer(var9);
                }
            }
        } else {
            for (AbstractClientPlayer var10 : var0.players()) {
                var6.tickPlayer(var10);
            }
        }
    }

    private static void rescan(Minecraft var0, ClientLevel var1, WorldEffect var2) {
        BlockPos var3 = var0.gameRenderer.mainCamera().blockPosition();
        int var4 = SectionPos.blockToSectionCoord(var3.getX());
        int var5 = SectionPos.blockToSectionCoord(var3.getZ());
        int var6 = var0.options.getEffectiveRenderDistance() + 2;

        for (int var7 = var4 - var6; var7 <= var4 + var6; var7++) {
            for (int var8 = var5 - var6; var8 <= var5 + var6; var8++) {
                LevelChunk var9 = var1.getChunkSource().getChunk(var7, var8, ChunkStatus.FULL, false);
                if (var9 != null) {
                    var2.onChunkLoad(var1, var9);
                }
            }
        }
    }

    private static void render(LevelRenderContext var0) {
        Minecraft var1 = Minecraft.getInstance();
        ClientLevel var2 = var1.level;
        if (var2 != null && var2 == lastLevel && var0.poseStack() != null) {
            DeferredBuffers var3 = DeferredBuffers.afterTerrain(var0.submitNodeCollector());
            if (var3 != null) {
                Camera var4 = var1.gameRenderer.mainCamera();
                Frame var5 = new Frame(var2, var4, var0.poseStack().last().pose(), FxClock.partialTick(), !var4.isDetached(), var3);

                for (WorldEffect var7 : effects) {
                    if (var7.enabled()) {
                        try {
                            var7.render(var5);
                        } catch (Throwable var9) {
                            LoggerFactory.getLogger("nexora-vfx").error("Error rendering effect {}", var7.getClass().getSimpleName(), var9);
                        }
                    }
                }
            }
        }
    }
}
