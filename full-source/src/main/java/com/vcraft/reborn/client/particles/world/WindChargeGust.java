package com.vcraft.reborn.client.particles.world;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vcraft.reborn.client.interact.Fx;
import com.vcraft.reborn.client.particles.Frame;
import com.vcraft.reborn.client.particles.Quads;
import com.vcraft.reborn.client.particles.WorldEffect;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public final class WindChargeGust extends WorldEffect {
    private static final WindChargeGust INSTANCE = new WindChargeGust();
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("vcraft-reborn", "textures/particles/wind_charge_gust.png");
    private static final int FRAMES = 16;
    private final List<WindChargeGust.Gust> gusts = new ArrayList<>();

    private WindChargeGust() {
    }

    public static WindChargeGust getInstance() {
        return INSTANCE;
    }

    @Override
    protected String effectId() {
        return "wind_charge_gust";
    }

    @Override
    protected void clear() {
        this.gusts.clear();
    }

    public void spawn(double var1, double var3, double var5, boolean var7) {
        if (Minecraft.getInstance().isSameThread()) {
            WindChargeGust.Gust var8 = new WindChargeGust.Gust();
            var8.x = var1;
            var8.y = var3;
            var8.z = var5;
            var8.half = var7 ? 0.15F : 1.0F;
            var8.life = Fx.range(11.0F, 14.0F);
            this.gusts.add(var8);
        }
    }

    @Override
    protected void tick(Minecraft var1, ClientLevel var2) {
        this.gusts.removeIf(var0 -> {
            var0.age++;
            return var0.age >= var0.life;
        });
    }

    @Override
    protected void render(Frame var1) {
        if (!this.gusts.isEmpty()) {
            VertexConsumer var2 = var1.translucent(TEXTURE);

            for (WindChargeGust.Gust var4 : this.gusts) {
                if (var1.within(var4.x, var4.y, var4.z, 96.0)) {
                    float var5 = Math.min(0.999F, (var4.age + var1.partialTick) / var4.life);
                    int var6 = 1 + (int)(var5 * 15.0F);
                    Quads.billboard(var1, var2, var4.x, var4.y, var4.z, var4.half, 0.0F, 16777215, 1.0F, var6 / 16.0F, 0.0F, (var6 + 1) / 16.0F, 1.0F, 15728880);
                }
            }
        }
    }

    private static final class Gust {
        double x;
        double y;
        double z;
        float half;
        float life;
        int age;
    }
}
