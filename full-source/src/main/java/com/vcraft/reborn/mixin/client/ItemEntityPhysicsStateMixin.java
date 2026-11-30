package com.vcraft.reborn.mixin.client;

import com.vcraft.reborn.client.itemphysic.ItemPhysics;
import com.vcraft.reborn.client.itemphysic.ItemPhysicsHolder;
import com.vcraft.reborn.client.itemphysic.ItemPhysicsState;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Environment(EnvType.CLIENT)
@Mixin(ItemEntity.class)
public abstract class ItemEntityPhysicsStateMixin implements ItemPhysicsHolder {
    @Unique
    private ItemPhysicsState vcraft$itemPhysics;

    @Override
    public ItemPhysicsState vcraft$itemPhysics() {
        if (this.vcraft$itemPhysics == null) {
            this.vcraft$itemPhysics = ItemPhysics.createState(((ItemEntity)this).getUUID());
        }

        return this.vcraft$itemPhysics;
    }
}
