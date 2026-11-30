package com.vcraft.reborn.client.itemphysic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vcraft.reborn.client.performance.Config;
import java.util.UUID;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.world.entity.item.ItemEntity;

@Environment(EnvType.CLIENT)
public final class ItemPhysics {
    public static final RenderStateDataKey<ItemPhysicsState> POSE = RenderStateDataKey.create(() -> "vcraft-reborn:item_physics");
    private static final boolean OTHER_MOD_LOADED = Stream.of("itemphysic", "itemphysiclite", "item-physics")
        .anyMatch(var0 -> FabricLoader.getInstance().isModLoaded(var0));

    private ItemPhysics() {
    }

    public static boolean active() {
        return !OTHER_MOD_LOADED && Config.itemPhysicsEnabled();
    }

    public static ItemPhysicsState createState(UUID var0) {
        return new ItemPhysicsState(var0);
    }

    public static void extract(ItemEntity var0, ItemEntityRenderState var1) {
        if (active() && !var1.item.isEmpty()) {
            ItemPhysicsState var2 = ((ItemPhysicsHolder)var0).vcraft$itemPhysics();
            var2.update(var0, var1.ageInTicks, var1.y, var1.item.getModelBoundingBox());
            var1.setData(POSE, var2);
        }
    }

    public static void apply(PoseStack var0, ItemPhysicsState var1) {
        var0.translate(0.0F, var1.lift, 0.0F);
        var0.translate(var1.pivotX, var1.pivotY, var1.pivotZ);
        var0.rotate(var1.orientation);
        var0.translate(-var1.pivotX, -var1.pivotY, -var1.pivotZ);
    }
}
