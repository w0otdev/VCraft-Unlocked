package com.vcraft.reborn.client.debug;

import com.vcraft.reborn.client.ambient.AmbientFx;
import com.vcraft.reborn.client.cosmetic.Cosmetics;
import com.vcraft.reborn.client.cosmetic.ExplosionStyle;
import com.vcraft.reborn.client.hud.overlay.DamageVignetteRenderer;
import com.vcraft.reborn.client.interact.BlockFx;
import com.vcraft.reborn.client.interact.HeatFx;
import com.vcraft.reborn.client.interact.WorldFx;
import com.vcraft.reborn.client.interact.place.PlaceAnimator;
import com.vcraft.reborn.client.particles.combat.HitSparks;
import com.vcraft.reborn.client.render.BloodKillRenderer;
import com.vcraft.reborn.client.render.TntExplosionBlastRenderer;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public final class FxTest {
    private static final Logger LOGGER = LoggerFactory.getLogger("vcraft-reborn");
    private static final List<FxTest.Step> steps = new ArrayList<>();
    private static int ticks;
    private static final int[] AUTORUN_SHOT_TICKS = new int[]{
        14,
        40,
        90,
        114,
        120,
        132,
        190,
        262,
        267,
        270,
        276,
        290,
        318,
        340,
        347,
        352,
        360,
        400,
        430,
        449,
        455,
        473,
        475,
        477,
        480,
        486,
        500,
        505,
        533,
        540,
        558,
        565,
        575,
        582,
        590,
        599,
        600,
        601,
        603
    };
    private static final List<ExplosionStyle> autorunStyles = new ArrayList<>();
    private static int autorunTicks = -1;
    private static int autorunPhaseStart;
    private static boolean autorunTestStarted;
    private static final List<BlockPos> placed = new ArrayList<>();

    private FxTest() {
    }

    public static void initialize() {
        ClientCommandRegistrationCallback.EVENT
            .register((var0x, var1) -> var0x.register(ClientCommands.literal("nexora").then(ClientCommands.literal("fxtest").executes(var0xx -> {
                start();
                return 1;
            }))));
        ClientTickEvents.END_CLIENT_TICK.register(var0x -> tick());
        String var0;
        if (FabricLoader.getInstance().isDevelopmentEnvironment() && (var0 = readAutorunFlag()) != null && !var0.isBlank()) {
            for (String var4 : var0.split(",")) {
                ExplosionStyle var5 = ExplosionStyle.byId(var4.trim());
                if (var5 != null) {
                    autorunStyles.add(var5);
                }
            }

            ClientTickEvents.END_CLIENT_TICK.register(var0x -> autorunTick());
        }
    }

    private static String readAutorunFlag() {
        Path var0 = FabricLoader.getInstance().getConfigDir().resolve("nexora-fxtest-autorun");

        try {
            if (!Files.exists(var0)) {
                return null;
            }

            String var1 = Files.readString(var0).trim();
            Files.delete(var0);
            return var1;
        } catch (IOException var2) {
            return null;
        }
    }

    private static void autorunTick() {
        Minecraft var0 = Minecraft.getInstance();
        if (var0.player != null && var0.level != null) {
            if (++autorunTicks == 0) {
                autorunPhaseStart = 100;
            }

            int var1 = autorunTicks - autorunPhaseStart;
            if (autorunStyles.isEmpty()) {
                if (var1 == 40) {
                    var0.stop();
                }
            } else {
                ExplosionStyle var2 = autorunStyles.get(0);
                if (var1 == 0) {
                    LOGGER.info("[FX autorun] explosion {}", var2.id());
                    Cosmetics.setExplosionStyle(var2);
                    command("tp @s ~ ~ ~ ~ 12");
                } else if (var1 == 160) {
                    start();
                    autorunTestStarted = true;
                } else if (autorunTestStarted) {
                    int var3 = var1 - 160;

                    for (int var7 : AUTORUN_SHOT_TICKS) {
                        if (var3 == var7) {
                            String var8 = "fxtest_" + var2.id() + "_" + var7 + ".png";
                            Screenshot.grab(var0.gameDirectory, var8, var0.gameRenderer.mainRenderTarget(), 1, var0x -> {});
                        }
                    }

                    if (var3 > 615) {
                        autorunStyles.remove(0);
                        autorunTestStarted = false;
                        autorunPhaseStart = autorunTicks + 1;
                    }
                }
            }
        }
    }

    private static void start() {
        LocalPlayer var0 = Minecraft.getInstance().player;
        if (var0 != null) {
            steps.clear();
            ticks = 0;
            say("FX test - explosion: " + Cosmetics.explosionStyle().id());
            steps.add(new FxTest.Step(10, "Kill: blood (zombie)", () -> kill(EntityTypes.ZOMBIE, 3.0)));
            steps.add(new FxTest.Step(35, "Kill: bone dust (skeleton)", () -> kill(EntityTypes.SKELETON, 3.0)));
            steps.add(new FxTest.Step(60, "Kill: slime", () -> kill(EntityTypes.SLIME, 3.0)));
            steps.add(new FxTest.Step(85, "Critical hit", FxTest::crit));
            steps.add(new FxTest.Step(110, "Explosion", FxTest::explosion));
            steps.add(new FxTest.Step(160, "Snowball and egg splats", () -> {
                for (int var0x = -1; var0x <= 1; var0x++) {
                    summonAbove("minecraft:snowball", 3.0, var0x * 1.2, "");
                }

                summonAbove("minecraft:egg", 2.2, 0.6, "");
            }));
            steps.add(
                new FxTest.Step(
                    185,
                    "Splash potion splat",
                    () -> summonAbove(
                        "minecraft:splash_potion",
                        3.0,
                        0.0,
                        " {Item:{id:\"minecraft:splash_potion\",count:1,components:{\"minecraft:potion_contents\":{potion:\"minecraft:water\"}}}}"
                    )
                )
            );
            steps.add(new FxTest.Step(215, "Jump boost: jump to see the ring", () -> command("effect give @s minecraft:jump_boost 20 1 true")));
            steps.add(new FxTest.Step(240, "Damage vignette (+ heart burst in survival)", () -> {
                DamageVignetteRenderer.getInstance().triggerDamageAnimation();
                command("damage @s 1");
            }));
            steps.add(new FxTest.Step(265, "Block debris: stone, ore, leaves, cherry, glass, sand, grass, snow, redstone, chain", FxTest::blockDebris));
            steps.add(
                new FxTest.Step(310, "Falling sand", () -> summonAbove("minecraft:falling_block", 3.0, 0.0, "{BlockState:{Name:\"minecraft:sand\"},Time:1}"))
            );
            steps.add(new FxTest.Step(345, "Sparks: anvil, grindstone, flint and steel, lightning", FxTest::sparks));

            for (short var1 = 380; var1 < 440; var1 += 2) {
                steps.add(new FxTest.Step(var1, var1 == 380 ? "Embers: campfire, soul campfire, fire" : "", FxTest::embers));
            }

            steps.add(new FxTest.Step(445, "Bucket splash: water, lava", () -> {
                Minecraft var0x = Minecraft.getInstance();
                Vec3 var1x = ahead(3.5, -1.0);
                Vec3 var2 = ahead(3.5, 1.0);
                WorldFx.bucketEmptied(var0x.level, BlockPos.containing(var1x.x, var1x.y + 0.5, var1x.z), Fluids.WATER);
                WorldFx.bucketEmptied(var0x.level, BlockPos.containing(var2.x, var2.y + 0.5, var2.z), Fluids.LAVA);
            }));
            steps.add(new FxTest.Step(470, "Placement: stone, planks, glass", () -> placeBlocks(true)));
            steps.add(new FxTest.Step(472, "", () -> placeBlocks(false)));
            steps.add(new FxTest.Step(488, "Cracks on the stone block", () -> crack(7)));
            steps.add(new FxTest.Step(518, "", () -> crack(-1)));
            steps.add(new FxTest.Step(520, "", FxTest::clearPlaced));
            steps.add(new FxTest.Step(530, "Mace slam", () -> {
                Minecraft var0x = Minecraft.getInstance();
                Vec3 var1x = ahead(4.0, 0.0);
                AmbientFx.maceSlam(var0x.level, BlockPos.containing(var1x.x, var1x.y - 0.5, var1x.z));
            }));
            steps.add(new FxTest.Step(555, "Totem", () -> AmbientFx.totemUsed(Minecraft.getInstance().player)));
            steps.add(new FxTest.Step(562, "HUD: effect rings, pickup feed, item insight", () -> {
                command("effect give @s minecraft:speed 30 1");
                command("effect give @s minecraft:regeneration 6 0");
                command("summon minecraft:item ~ ~1 ~ {Item:{id:\"minecraft:diamond\",count:3},PickupDelay:0}");
                command("summon minecraft:experience_orb ~ ~1 ~ {Value:7}");
            }));
            steps.add(new FxTest.Step(572, "", () -> {
                LocalPlayer var0x = Minecraft.getInstance().player;
                if (var0x != null) {
                    var0x.getInventory().setSelectedSlot((var0x.getInventory().getSelectedSlot() + 8) % 9);
                }
            }));
            steps.add(new FxTest.Step(598, "Projectiles from the eye: arrow and ender pearl", () -> {
                LocalPlayer var0x = Minecraft.getInstance().player;
                if (var0x != null) {
                    Vec3 var1x = var0x.getLookAngle().scale(1.8);
                    String var2 = String.format(Locale.ROOT, "{Motion:[%.3f,%.3f,%.3f]}", var1x.x, var1x.y + 0.15, var1x.z);
                    command("execute at @s anchored eyes run summon minecraft:arrow ^ ^ ^0.4 " + var2);
                    command("execute at @s anchored eyes run summon minecraft:ender_pearl ^0.3 ^ ^0.4 " + var2);
                }
            }));
            steps.add(new FxTest.Step(605, "Done. Try another style: /nexora cosmetic explosion <classic|neon|anime|pixel>", () -> {}));
        }
    }

    private static void tick() {
        if (!steps.isEmpty()) {
            if (Minecraft.getInstance().player == null) {
                steps.clear();
            } else {
                ticks++;

                while (!steps.isEmpty() && steps.get(0).tick() <= ticks) {
                    FxTest.Step var0 = steps.remove(0);
                    if (!var0.label().isEmpty()) {
                        say(var0.label());
                    }

                    var0.action().run();
                }
            }
        }
    }

    private static Vec3 ahead(double var0, double var2) {
        LocalPlayer var4 = Minecraft.getInstance().player;
        float var5 = var4.getYRot() * (float) (Math.PI / 180.0);
        double var6 = -Math.sin(var5);
        double var8 = Math.cos(var5);
        return new Vec3(var4.getX() + var6 * var0 - var8 * var2, var4.getY(), var4.getZ() + var8 * var0 + var6 * var2);
    }

    private static void kill(EntityType<? extends LivingEntity> var0, double var1) {
        Minecraft var3 = Minecraft.getInstance();
        LivingEntity var4 = (LivingEntity)var0.create(var3.level, EntitySpawnReason.COMMAND);
        if (var4 != null) {
            Vec3 var5 = ahead(var1, 0.0);
            var4.setPos(var5.x, var5.y, var5.z);
            BloodKillRenderer.spawn(var4, var3.player.position());
        }
    }

    private static void crit() {
        Minecraft var0 = Minecraft.getInstance();
        LivingEntity var1 = EntityTypes.ZOMBIE.create(var0.level, EntitySpawnReason.COMMAND);
        if (var1 != null) {
            Vec3 var2 = ahead(2.5, 0.0);
            var1.setPos(var2.x, var2.y, var2.z);
            HitSparks.meleeCrit(var1);
        }

        var0.level
            .playLocalSound(var0.player.getX(), var0.player.getY(), var0.player.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0F, 1.0F, false);
    }

    private static void explosion() {
        Minecraft var0 = Minecraft.getInstance();
        Vec3 var1 = ahead(9.0, 0.0);
        TntExplosionBlastRenderer.spawnBlast(var1.x, var1.y + 0.5, var1.z, 4.0F);
        var0.level.playLocalSound(var1.x, var1.y + 0.5, var1.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 4.0F, 0.9F, false);
    }

    private static void placeBlocks(boolean var0) {
        Minecraft var1 = Minecraft.getInstance();
        String[] var2 = new String[]{"stone", "oak_planks", "glass"};
        if (var0) {
            placed.clear();

            for (int var6 = 0; var6 < var2.length; var6++) {
                Vec3 var7 = ahead(3.5, (var6 - 1) * 1.5);
                BlockPos var5 = BlockPos.containing(var7.x, var7.y + 1.0, var7.z);
                placed.add(var5);
                command(String.format(Locale.ROOT, "setblock %d %d %d minecraft:%s", var5.getX(), var5.getY(), var5.getZ(), var2[var6]));
            }
        } else {
            for (BlockPos var4 : placed) {
                PlaceAnimator.placed(var1.level, var4, var1.level.getBlockState(var4), Direction.UP);
            }
        }
    }

    private static void crack(int var0) {
        Minecraft var1 = Minecraft.getInstance();
        if (!placed.isEmpty()) {
            var1.level.destroyBlockProgress(-4242, placed.get(0), var0);
        }
    }

    private static void clearPlaced() {
        for (BlockPos var1 : placed) {
            command(String.format(Locale.ROOT, "setblock %d %d %d minecraft:air", var1.getX(), var1.getY(), var1.getZ()));
        }

        placed.clear();
    }

    private static void sparks() {
        Minecraft var0 = Minecraft.getInstance();
        Vec3 var1 = ahead(4.0, -2.0);
        Vec3 var2 = ahead(4.0, 0.0);
        Vec3 var3 = ahead(4.0, 2.0);
        Vec3 var4 = ahead(7.0, 0.0);
        HeatFx.levelEvent(1030, BlockPos.containing(var1.x, var1.y, var1.z));
        HeatFx.levelEvent(1042, BlockPos.containing(var2.x, var2.y + 1.0, var2.z));
        HeatFx.sparks(var3.x, var3.y + 1.2, var3.z, 12, 0.3F, 0.5F, false);
        HeatFx.lightningAt(var4);
    }

    private static void embers() {
        Minecraft var0 = Minecraft.getInstance();
        BlockState[] var1 = new BlockState[]{Blocks.CAMPFIRE.defaultBlockState(), Blocks.SOUL_CAMPFIRE.defaultBlockState(), Blocks.FIRE.defaultBlockState()};

        for (int var2 = 0; var2 < var1.length; var2++) {
            Vec3 var3 = ahead(4.0, (var2 - 1) * 1.6);
            HeatFx.heatSourceTick(var1[var2], var0.level, BlockPos.containing(var3.x, var3.y + 0.6, var3.z));
        }
    }

    private static void blockDebris() {
        Minecraft var0 = Minecraft.getInstance();
        BlockState[] var1 = new BlockState[]{
            Blocks.STONE.defaultBlockState(),
            Blocks.DIAMOND_ORE.defaultBlockState(),
            Blocks.OAK_LEAVES.defaultBlockState(),
            Blocks.CHERRY_LEAVES.defaultBlockState(),
            Blocks.GLASS.defaultBlockState(),
            Blocks.SAND.defaultBlockState(),
            Blocks.GRASS_BLOCK.defaultBlockState(),
            Blocks.SNOW_BLOCK.defaultBlockState(),
            Blocks.REDSTONE_BLOCK.defaultBlockState(),
            Blocks.IRON_CHAIN.defaultBlockState()
        };

        for (int var2 = 0; var2 < var1.length; var2++) {
            Vec3 var3 = ahead(4.5, (var2 - (var1.length - 1) / 2.0) * 1.1);
            BlockFx.onBlockDestroyed(var0.level, BlockPos.containing(var3.x, var3.y + 1.6, var3.z), var1[var2]);
        }
    }

    private static void summonAbove(String var0, double var1, double var3, String var5) {
        Vec3 var6 = ahead(var1, var3);
        command(String.format(Locale.ROOT, "summon %s %.2f %.2f %.2f%s", var0, var6.x, var6.y + 4.0, var6.z, var5.isEmpty() ? "" : " " + var5));
    }

    private static void command(String var0) {
        LocalPlayer var1 = Minecraft.getInstance().player;
        if (var1 != null) {
            var1.connection.sendCommand(var0);
        }
    }

    private static void say(String var0) {
        LOGGER.info("[Nexora FX] {}", var0);
        LocalPlayer var1 = Minecraft.getInstance().player;
        if (var1 != null) {
            Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(Component.literal("[Nexora FX] " + var0));
        }
    }

    private record Step(int tick, String label, Runnable action) {
    }
}
