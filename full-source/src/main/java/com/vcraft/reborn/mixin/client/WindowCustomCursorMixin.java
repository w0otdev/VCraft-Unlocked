package com.vcraft.reborn.mixin.client;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Definitions;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.platform.cursor.CursorType;
import com.vcraft.reborn.client.cursor.VCraftCursorManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Window.class)
public abstract class WindowCustomCursorMixin {
    @Shadow
    private boolean allowCursorChanges;
    @Unique
    private CursorType vcraft$requestedCursor = CursorType.DEFAULT;

    @ModifyExpressionValue(method = "selectCursor", at = @At("MIXINEXTRAS:EXPRESSION"))
    @Definitions(
        {
                @Definition(id = "currentCursor", field = "Lcom/mojang/blaze3d/platform/Window;currentCursor:Lcom/mojang/blaze3d/platform/cursor/CursorType;"),
                @Definition(id = "cursorType", local = @Local(type = CursorType.class, ordinal = 1))
        }
    )
    @Expression("this.currentCursor != cursorType")
    private boolean vcraft$refreshCursorWhenIntentChanges(boolean var1) {
        return var1 ? true : VCraftCursorManager.getInstance().shouldForceUpdate(this.vcraft$requestedCursor);
    }

    @ModifyVariable(method = "selectCursor", at = @At("HEAD"), argsOnly = true)
    private CursorType vcraft$resolveRequestedCursor(CursorType var1) {
        VCraftCursorManager var2 = VCraftCursorManager.getInstance();
        this.vcraft$requestedCursor = var2.resolveRequested(var1, this.allowCursorChanges);
        return var2.toSystemCursor(this.vcraft$requestedCursor);
    }

    @WrapOperation(method = "selectCursor", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/cursor/CursorType;select()V"))
    private void vcraft$trackLogicalCursor(CursorType var1, Operation<Void> var2) {
        var2.call(var1);
        VCraftCursorManager.getInstance().onCursorApplied(this.vcraft$requestedCursor);
    }
}
