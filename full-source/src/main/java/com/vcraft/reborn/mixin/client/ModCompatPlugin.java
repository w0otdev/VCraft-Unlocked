package com.vcraft.reborn.mixin.client;

import java.io.File;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

public class ModCompatPlugin implements IMixinConfigPlugin {
    private static final String[] LUNAR_MARKER_CLASSES = new String[]{
        "com.moonsworth.lunar.genesis.Genesis", "com.moonsworth.lunar.ichor.util.FatalIchorError"
    };
    private static Boolean lunarClient;

    @Override
    public boolean shouldApplyMixin(String var1, String var2) {
        if (var2.contains(".sodium.")) {
            return FabricLoader.getInstance().isModLoaded("sodium") || FabricLoader.getInstance().isModLoaded("embeddium");
        } else {
            return var2.contains(".iris.")
                ? FabricLoader.getInstance().isModLoaded("iris") || FabricLoader.getInstance().isModLoaded("oculus")
                : !isLunarClient() || !isLunarIncompatibleMixin(var2);
        }
    }

    private static boolean isLunarIncompatibleMixin(String var0) {
        return var0.endsWith(".EditBoxPaintMixin")
            || var0.endsWith(".TextAreaTypingMixin")
            || var0.endsWith(".ChatInputMotionMixin")
            || var0.contains(".motion.popup.");
    }

    private static boolean isLunarClient() {
        if (lunarClient == null) {
            lunarClient = detectLunarClient();
        }

        return lunarClient;
    }

    private static boolean detectLunarClient() {
        if (!FabricLoader.getInstance().isModLoaded("lunar") && !FabricLoader.getInstance().isModLoaded("lunarclient")) {
            for (String var3 : System.getProperty("java.class.path", "").split(File.pathSeparator)) {
                String var4 = var3.replace('\\', '/').toLowerCase(Locale.ROOT);
                String var5 = var4.substring(var4.lastIndexOf(47) + 1);
                if (var4.contains("/.lunarclient/") || var5.startsWith("lunar") && var5.endsWith(".jar")) {
                    return true;
                }
            }

            for (String var10 : LUNAR_MARKER_CLASSES) {
                try {
                    MixinService.getService().getBytecodeProvider().getClassNode(var10);
                    return true;
                } catch (Exception var6) {
                }
            }

            return false;
        } else {
            return true;
        }
    }

    @Override
    public void onLoad(String var1) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> var1, Set<String> var2) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String var1, ClassNode var2, String var3, IMixinInfo var4) {
    }

    @Override
    public void postApply(String var1, ClassNode var2, String var3, IMixinInfo var4) {
    }
}
