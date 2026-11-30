package com.vcraft.reborn.mixin.client.visuality;

import com.vcraft.reborn.client.visuality.VisualityClient;
import com.vcraft.reborn.client.visuality.registry.HitParticleRegistry;
import com.vcraft.reborn.client.visuality.registry.VisualityParticles;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.chicken.ChickenVariants;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {
    @Unique
    private int vcraft$visuality$ticksDelay;

    @Shadow
    @Override
    public abstract boolean isAlive();

    public LivingEntityMixin(EntityType<?> var1, Level var2) {
        super(var1, var2);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void vcraft$visuality$tick(CallbackInfo var1) {
        if (this.level().isClientSide() && this.vcraft$visuality$ticksDelay != 0) {
            this.vcraft$visuality$ticksDelay--;
        }
    }

    @Override
    public boolean hurtClient(DamageSource var1) {
        if (this.level().isClientSide()
            && var1.getEntity() instanceof LivingEntity
            && this.isAlive()
            && VisualityClient.mobHitParticles()
            && (this instanceof Vindicator || this instanceof Evoker)
            && ThreadLocalRandom.current().nextDouble() < 0.1) {
            this.vcraft$visuality$spawnHitParticles(VisualityParticles.EMERALD, 1);
        }

        Entity var2;
        if (this.level().isClientSide() && (var2 = var1.getEntity()) instanceof LivingEntity) {
            LivingEntity var3 = (LivingEntity)var2;
            if (this.vcraft$visuality$ticksDelay == 0 && this.isAlive() && VisualityClient.mobHitParticles()) {
                HitParticleRegistry.ENTRIES.forEach(var2x -> {
                    if (this.getType().equals(var2x.entity())) {
                        this.vcraft$visuality$ticksDelay = 10;
                        int var3x = this.vcraft$visuality$getParticleCount(var3.getMainHandItem());
                        ParticleOptions var4 = this.vcraft$visuality$resolveParticle(var2x.particle());
                        this.vcraft$visuality$spawnHitParticles(var4, var3x);
                    }
                });
            }
        }

        return super.hurtClient(var1);
    }

    @Unique
    private int vcraft$visuality$getParticleCount(ItemStack var1) {
        int var2 = ThreadLocalRandom.current().nextInt(3);
        if (var1.getComponents().has(DataComponents.ATTRIBUTE_MODIFIERS)) {
            ItemAttributeModifiers var3 = var1.getComponents().get(DataComponents.ATTRIBUTE_MODIFIERS);

            for (Entry var5 : var3.modifiers()) {
                if (var5.attribute().equals(Attributes.ATTACK_DAMAGE)) {
                    var2 = (int)((float)var5.modifier().amount() * 0.5F);
                }
            }
        }

        return var2;
    }

    @Unique
    private ParticleOptions vcraft$visuality$resolveParticle(ParticleOptions var1) {
        if (this instanceof Chicken var3 && var1.equals(VisualityParticles.FEATHER) && var3.getVariant().unwrapKey().isPresent()) {
            if (var3.getVariant().unwrapKey().get().equals(ChickenVariants.COLD)) {
                return VisualityParticles.COLD_FEATHER;
            }

            if (var3.getVariant().unwrapKey().get().equals(ChickenVariants.WARM)) {
                return VisualityParticles.WARM_FEATHER;
            }
        }

        return var1;
    }

    @Unique
    private void vcraft$visuality$spawnHitParticles(ParticleOptions var1, int var2) {
        float var3 = this.getBbHeight();
        float var7;
        var3 = var3 * 100.0F < 100.0F ? 1.0F : (var7 = var3 + 0.5F);

        for (int var4 = 0; var4 <= Math.min(var2, 10); var4++) {
            double var5 = var3 == 1.0F ? 0.5 : ThreadLocalRandom.current().nextInt((int)var3 * 10) / 10.0;
            this.level()
                .addParticle(
                    var1,
                    this.getX(),
                    this.getY() + 0.2 + var5,
                    this.getZ(),
                    vcraft$visuality$nextMotion(),
                    vcraft$visuality$nextMotion(),
                    vcraft$visuality$nextMotion()
                );
        }
    }

    @Unique
    private static double vcraft$visuality$nextMotion() {
        return ThreadLocalRandom.current().nextDouble(-1.0, 1.0);
    }
}
