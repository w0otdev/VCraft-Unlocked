package com.vcraft.reborn.client.hud.insight;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.HolderSet.Named;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DiscFragmentItem;
import net.minecraft.world.item.HangingEntityItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Spawner;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.CommandBlock;
import net.minecraft.world.level.block.SpawnerBlock;
import net.minecraft.world.level.block.TrialSpawnerBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SignText;

public final class InsightBuilder {
    private static final Identifier HEART_CONTAINER = Identifier.withDefaultNamespace("hud/heart/container");
    private static final Identifier HEART_ABSORBING = Identifier.withDefaultNamespace("hud/heart/absorbing_full");
    private static final Identifier FOOD_EMPTY = Identifier.withDefaultNamespace("hud/food_empty");
    private static final Identifier FOOD_HALF = Identifier.withDefaultNamespace("hud/food_half");
    private static final Identifier FOOD_FULL = Identifier.withDefaultNamespace("hud/food_full");
    private static final Identifier FOOD_EMPTY_HUNGER = Identifier.withDefaultNamespace("hud/food_empty_hunger");
    private static final Identifier FOOD_HALF_HUNGER = Identifier.withDefaultNamespace("hud/food_half_hunger");
    private static final Identifier FOOD_FULL_HUNGER = Identifier.withDefaultNamespace("hud/food_full_hunger");
    private static final int SAFETY_LIMIT = 64;
    private final Minecraft mc;
    private final Font font;
    private final ItemStack stack;
    private final TooltipContext context;
    private final TooltipDisplay display;
    private final int wrapWidth;
    private final List<InsightLine> lines = new ArrayList<>();

    private InsightBuilder(ItemStack var1) {
        this.mc = Minecraft.getInstance();
        this.font = this.mc.font;
        this.stack = var1;
        this.context = this.mc.level != null ? TooltipContext.of(this.mc.level) : TooltipContext.EMPTY;
        TooltipDisplay var2 = var1.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
        this.display = InsightSettings.respectHideFlags ? var2 : TooltipDisplay.DEFAULT;
        this.wrapWidth = Math.max(32, InsightSettings.wrapWidth());
    }

    public static List<InsightLine> build(ItemStack var0) {
        if (var0 != null && !var0.isEmpty()) {
            InsightBuilder var1 = new InsightBuilder(var0);

            try {
                var1.collect();
            } catch (RuntimeException var3) {
            }

            return var1.finish();
        } else {
            return List.of();
        }
    }

    private void collect() {
        if (InsightSettings.nameLine) {
            MutableComponent var1 = Component.empty().append(this.stack.getHoverName()).withStyle(this.stack.getRarity().color());
            if (this.stack.has(DataComponents.CUSTOM_NAME)) {
                var1.withStyle(ChatFormatting.ITALIC);
            }

            this.addText(var1, 2);
        }

        if (!this.display.hideTooltip()) {
            this.meters();
            this.itemSpecific();
            this.smallComponents();
            this.containers();
            this.otherItems();
            this.potions();
            this.food();
            if (InsightSettings.jukeboxSong) {
                this.provide(DataComponents.JUKEBOX_PLAYABLE);
            }

            this.enchantments();
            this.finalLines();
        }
    }

    private List<InsightLine> finish() {
        int var1 = Math.max(1, InsightSettings.maxLines);
        if (this.lines.size() <= var1) {
            return List.copyOf(this.lines);
        }

        ArrayList var2 = new ArrayList<>(this.lines.subList(0, var1));
        if (InsightSettings.moreLine) {
            int var3 = this.lines.size() - var1;
            var2.set(
                var1 - 1, this.textLine(Component.translatable("item.container.more_items", var3 + 1).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC))
            );
        }

        return List.copyOf(var2);
    }

    private void meters() {
        if (InsightSettings.durability && this.stack.isDamageableItem() && this.display.shows(DataComponents.DAMAGE)) {
            int var2 = this.stack.getMaxDamage();
            int var3 = var2 - this.stack.getDamageValue();
            String var1 = var3 + " / " + var2;
            FormattedCharSequence var4 = FormattedCharSequence.forward(var1, Style.EMPTY.withColor(ChatFormatting.GRAY));
            this.lines
                .add(
                    new InsightLine.Meter(
                        InsightLine.Meter.Kind.DURABILITY,
                        var2 <= 0 ? 0.0F : (float)var3 / var2,
                        0xFF000000 | this.stack.getBarColor(),
                        var4,
                        this.font.width(var1),
                        "D:" + var1
                    )
                );
        }

        LocalPlayer var5 = this.mc.player;
        if (InsightSettings.cooldown && var5 != null && var5.getCooldowns().isOnCooldown(this.stack)) {
            MutableComponent var6 = Component.translatableWithFallback("nexora.insight.cooldown", "Cooldown").withStyle(ChatFormatting.GRAY);
            FormattedCharSequence var7 = var6.getVisualOrderText();
            this.lines.add(new InsightLine.Meter(InsightLine.Meter.Kind.COOLDOWN, 0.0F, -7358209, var7, this.font.width(var7), "C"));
        }
    }

    private void itemSpecific() {
        Item var1 = this.stack.getItem();
        if (!this.stack.is(ItemTags.SIGNS) && !this.stack.is(ItemTags.HANGING_SIGNS)) {
            if (var1 instanceof HangingEntityItem) {
                if (InsightSettings.hangingEntity) {
                    var1.appendHoverText(
                        this.stack, this.context, this.display, var1x -> this.addDetail(Component.literal(var1x.getString())), TooltipFlag.NORMAL
                    );
                }
            } else if (var1 instanceof DiscFragmentItem && InsightSettings.discFragment) {
                var1.appendHoverText(this.stack, this.context, this.display, this::addDetail, TooltipFlag.NORMAL);
            }
        } else if (InsightSettings.signText) {
            this.signText();
        }

        if (var1 instanceof BlockItem var2) {
            if (this.display.shows(DataComponents.BLOCK_ENTITY_DATA)) {
                TypedEntityData var3 = this.stack.get(DataComponents.BLOCK_ENTITY_DATA);
                if (var3 != null) {
                    Block var4 = var2.getBlock();
                    CompoundTag var5 = var3.getUnsafe();
                    if (var4 instanceof BrushableBlock && InsightSettings.buriedItem) {
                        var5.read("item", ItemStack.CODEC, this.ops())
                            .filter(var0 -> !var0.isEmpty())
                            .ifPresent(var1x -> this.addDetail(nameTimes(var1x.getHoverName(), var1x.getCount())));
                    } else if (var4 instanceof CommandBlock && InsightSettings.commandBlock) {
                        String var6 = var5.getStringOr("Command", "").trim();
                        if (!var6.isEmpty()) {
                            this.addRaw(var6, Math.min(InsightSettings.maxCommandLines, this.freeLines()));
                        }
                    } else if (var4 instanceof SpawnerBlock && InsightSettings.spawnerEntity) {
                        this.spawnerName(var3, "SpawnData");
                    } else if (var4 instanceof TrialSpawnerBlock && InsightSettings.spawnerEntity) {
                        this.spawnerName(var3, "spawn_data");
                    }
                }
            }
        }
    }

    private void spawnerName(TypedEntityData<BlockEntityType<?>> var1, String var2) {
        Component var3 = Spawner.getSpawnEntityDisplayName(var1, var2);
        if (var3 != null) {
            this.addDetail(var3);
        }
    }

    private void signText() {
        if (this.display.shows(DataComponents.BLOCK_ENTITY_DATA)) {
            TypedEntityData var1 = this.stack.get(DataComponents.BLOCK_ENTITY_DATA);
            if (var1 != null) {
                CompoundTag var2 = var1.getUnsafe();
                boolean var3 = this.mc.isTextFilteringEnabled();
                List var4 = signLines(var2.read("front_text", SignText.CODEC, this.ops()), var3);
                List var5 = signLines(var2.read("back_text", SignText.CODEC, this.ops()), var3);
                var4.forEach(this::addDetail);
                if (!var5.isEmpty()) {
                    this.addDetail(Component.literal("|"));
                    var5.forEach(this::addDetail);
                }
            }
        }
    }

    private static List<Component> signLines(Optional<SignText> var0, boolean var1) {
        ArrayList var2 = new ArrayList();
        var0.ifPresent(var2x -> {
            for (Component var4 : var2x.getMessages(var1)) {
                if (var4 != null && !var4.getString().isBlank()) {
                    var2.add(var4);
                }
            }
        });
        return var2;
    }

    private void smallComponents() {
        if (InsightSettings.fishPattern) {
            this.provide(DataComponents.TROPICAL_FISH_PATTERN);
        }

        if (InsightSettings.instrument) {
            this.provide(DataComponents.INSTRUMENT);
        }

        if (InsightSettings.mapId) {
            this.provide(DataComponents.MAP_ID);
        }

        if (InsightSettings.bees) {
            this.provide(DataComponents.BEES);
        }
    }

    private void containers() {
        if (InsightSettings.containerLoot) {
            this.provide(DataComponents.CONTAINER_LOOT);
        }

        if (InsightSettings.containerItems) {
            ArrayList var2 = new ArrayList();
            ItemContainerContents var3 = this.stack.get(DataComponents.CONTAINER);
            if (var3 != null && this.display.shows(DataComponents.CONTAINER)) {
                var3.nonEmptyItemCopyStream().forEach(var2::add);
            }

            BundleContents var1;
            if ((var1 = this.stack.get(DataComponents.BUNDLE_CONTENTS)) != null && this.display.shows(DataComponents.BUNDLE_CONTENTS)) {
                var1.itemCopies().filter(var0 -> !var0.isEmpty()).forEach(var2::add);
            }

            if (!var2.isEmpty()) {
                ArrayList var4 = new ArrayList();
                ArrayList var5 = new ArrayList();
                if (InsightSettings.mergeContainerItems) {
                    LinkedHashMap var6 = new LinkedHashMap();

                    for (ItemStack var8 : var2) {
                        String var9 = var8.getHoverName().getString();
                        Integer var10 = (Integer)var6.get(var9);
                        if (var10 == null) {
                            var6.put(var9, var4.size());
                            var4.add(var8.copyWithCount(1));
                            var5.add(var8.getCount());
                        } else {
                            var5.set(var10, (Integer)var5.get(var10) + var8.getCount());
                        }
                    }
                } else {
                    for (ItemStack var14 : var2) {
                        var4.add(var14.copyWithCount(1));
                        var5.add(var14.getCount());
                    }
                }

                if (InsightSettings.containerGrid) {
                    int var12 = Math.max(1, InsightSettings.containerGridColumns);
                    int var15 = Math.max(1, InsightSettings.containerGridRows);
                    int var16 = Math.min(var4.size(), var12 * var15);

                    for (int var17 = 0; var17 < var16; var17 += var12) {
                        int var18 = Math.min(var16, var17 + var12);
                        this.lines.add(new InsightLine.Items(List.copyOf(var4.subList(var17, var18)), List.copyOf(var5.subList(var17, var18))));
                    }

                    if (var4.size() > var16) {
                        this.addDetail(Component.translatable("item.container.more_items", var4.size() - var16).withStyle(ChatFormatting.ITALIC));
                    }
                } else {
                    for (int var13 = 0; var13 < var4.size() && this.lines.size() < 64; var13++) {
                        this.addDetail(nameTimes(((ItemStack)var4.get(var13)).getHoverName(), (Integer)var5.get(var13)));
                    }
                }
            }
        }
    }

    private void otherItems() {
        if (InsightSettings.book) {
            this.provide(DataComponents.WRITTEN_BOOK_CONTENT);
        }

        if (InsightSettings.crossbowProjectiles) {
            this.provide(DataComponents.CHARGED_PROJECTILES);
        }

        if (InsightSettings.fireworks) {
            this.provide(DataComponents.FIREWORKS);
        }

        if (InsightSettings.fireworkStar) {
            this.provide(DataComponents.FIREWORK_EXPLOSION);
        }
    }

    private void potions() {
        PotionContents var1;
        if (InsightSettings.potions && (var1 = this.stack.get(DataComponents.POTION_CONTENTS)) != null && this.display.shows(DataComponents.POTION_CONTENTS)) {
            ArrayList var2 = new ArrayList();
            float var3 = this.stack.getOrDefault(DataComponents.POTION_DURATION_SCALE, 1.0F);
            PotionContents.addPotionTooltip(var1.getAllEffects(), var1x -> {
                if (!isPotionHeader(var1x)) {
                    var2.add(var1x);
                }
            }, var3, this.context.tickRate());
            if (!var2.isEmpty()) {
                MutableComponent var4 = Component.empty();

                for (int var5 = 0; var5 < var2.size(); var5++) {
                    if (var5 > 0) {
                        var4.append(Component.literal(", "));
                    }

                    var4.append((Component)var2.get(var5));
                }

                this.addDetail(var4);
            }
        }

        if (InsightSettings.stewEffects) {
            this.provide(DataComponents.SUSPICIOUS_STEW_EFFECTS);
        }
    }

    private static boolean isPotionHeader(Component var0) {
        if (var0.getString().isBlank()) {
            return true;
        }

        ComponentContents var2 = var0.getContents();
        TranslatableContents var1;
        return var2 instanceof TranslatableContents && (var1 = (TranslatableContents)var2).getKey().startsWith("potion.when");
    }

    private void food() {
        if (InsightSettings.food) {
            Item var2 = this.stack.getItem();
            FoodProperties var3 = this.stack.get(DataComponents.FOOD);
            if (var3 == null || this.display.shows(DataComponents.FOOD)) {
                int var4 = var3 != null ? var3.nutrition() : (var2 == Items.CAKE ? 14 : 0);
                float var5 = var3 != null ? var3.saturation() : 0.0F;
                int var7 = var2 == Items.ENCHANTED_GOLDEN_APPLE ? 8 : (var2 == Items.GOLDEN_APPLE ? 2 : 0);
                if (var4 > 0 || var7 > 0) {
                    boolean var8 = causesHunger(this.stack.get(DataComponents.CONSUMABLE));
                    Identifier var9 = var8 ? FOOD_EMPTY_HUNGER : FOOD_EMPTY;
                    Identifier var10 = var8 ? FOOD_HALF_HUNGER : FOOD_HALF;
                    Identifier var11 = var8 ? FOOD_FULL_HUNGER : FOOD_FULL;
                    ArrayList var12 = new ArrayList();

                    for (int var1 = 0; var1 < var7; var1++) {
                        var12.add(new InsightLine.Icon(HEART_CONTAINER, HEART_ABSORBING, 0));
                    }

                    int var15 = var7 > 0 ? 4 : 0;
                    if (var4 % 2 == 1) {
                        var12.add(new InsightLine.Icon(var9, var10, var15));
                        var15 = 0;
                    }

                    for (int var14 = 0; var14 < var4 / 2; var14++) {
                        var12.add(new InsightLine.Icon(var9, var11, var15));
                        var15 = 0;
                    }

                    this.lines.add(new InsightLine.Icons(List.copyOf(var12)));
                    if (InsightSettings.saturation && var5 > 0.0F) {
                        String var16 = new BigDecimal(Float.toString(var5)).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
                        this.addDetail(Component.translatableWithFallback("nexora.insight.saturation", "Saturation: +%s", var16));
                    }
                }
            }
        }
    }

    private static boolean causesHunger(Consumable var0) {
        if (var0 == null) {
            return false;
        }

        for (ConsumeEffect var2 : var0.onConsumeEffects()) {
            if (var2 instanceof ApplyStatusEffectsConsumeEffect var3) {
                for (MobEffectInstance var5 : var3.effects()) {
                    if (var5.getEffect().is(MobEffects.HUNGER)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private void enchantments() {
        if (InsightSettings.enchantments) {
            ArrayList var1 = new ArrayList();
            this.collectEnchantments(DataComponents.STORED_ENCHANTMENTS, var1);
            this.collectEnchantments(DataComponents.ENCHANTMENTS, var1);
            if (!var1.isEmpty()) {
                if (InsightSettings.compactEnchantments) {
                    int var2 = InsightSettings.wrapWidth();
                    MutableComponent var3 = null;

                    for (Component var5 : var1) {
                        if (var3 == null) {
                            var3 = Component.empty().append(var5);
                        } else if (this.font.width(var3) + this.font.width(", ") + this.font.width(var5) <= var2) {
                            var3.append(Component.literal(", ")).append(var5);
                        } else {
                            this.addDetail(var3.append(Component.literal(",")));
                            var3 = Component.empty().append(var5);
                        }
                    }

                    this.addDetail(var3);
                } else {
                    var1.forEach(this::addDetail);
                }
            }
        }
    }

    private void collectEnchantments(DataComponentType<ItemEnchantments> var1, List<Component> var2) {
        ItemEnchantments var4 = this.stack.get(var1);
        if (var4 != null && !var4.isEmpty() && this.display.shows(var1)) {
            HashSet var5 = new HashSet();
            Optional var6 = this.context.registries().lookup(Registries.ENCHANTMENT);
            Optional var3;
            if (var6.isPresent() && (var3 = ((RegistryLookup)var6.get()).get(EnchantmentTags.TOOLTIP_ORDER)).isPresent()) {
                for (Holder var8 : (Named)var3.get()) {
                    int var9 = var4.getLevel(var8);
                    if (var9 > 0) {
                        var5.add(var8);
                        if (passesFilter(var8)) {
                            var2.add(Enchantment.getFullname(var8, var9));
                        }
                    }
                }
            }

            for (Entry var11 : var4.entrySet()) {
                Holder var12 = (Holder)var11.getKey();
                if (!var5.contains(var12) && passesFilter(var12)) {
                    var2.add(Enchantment.getFullname(var12, var11.getIntValue()));
                }
            }
        }
    }

    private static boolean passesFilter(Holder<Enchantment> var0) {
        Set var1 = InsightSettings.enchantmentFilter;
        if (var1.isEmpty()) {
            return true;
        }

        String var2 = var0.unwrapKey().map(var0x -> var0x.identifier().toString()).orElse("");
        return InsightSettings.enchantmentShowOnly == var1.contains(var2);
    }

    private void finalLines() {
        ItemLore var1;
        if (InsightSettings.lore && (var1 = this.stack.get(DataComponents.LORE)) != null && this.display.shows(DataComponents.LORE)) {
            int var4 = Math.min(InsightSettings.maxLoreLines, this.freeLines());
            int var5 = 0;
            List var6 = var1.lines();

            for (int var7 = 0; var7 < var6.size() && var5 < var4; var7++) {
                MutableComponent var3 = Component.empty().withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC).append((Component)var6.get(var7));
                boolean var2 = var7 < var6.size() - 1;
                var5 += this.addText(var3, var4 - var5, var2 && var5 + 1 >= var4);
            }
        }

        if (InsightSettings.unbreakable && this.stack.has(DataComponents.UNBREAKABLE) && this.display.shows(DataComponents.UNBREAKABLE)) {
            this.addDetail(Component.translatable("item.unbreakable"));
        }

        if (InsightSettings.ominousAmplifier) {
            this.provide(DataComponents.OMINOUS_BOTTLE_AMPLIFIER);
        }

        if (InsightSettings.blockState) {
            this.provide(DataComponents.BLOCK_STATE);
        }
    }

    private <T extends TooltipProvider> void provide(DataComponentType<T> var1) {
        if (this.lines.size() < 64 && this.stack.has(var1)) {
            this.stack.addToTooltip(var1, this.context, this.display, this::addDetail, TooltipFlag.NORMAL);
        }
    }

    private RegistryOps<Tag> ops() {
        return this.context.registries().createSerializationContext(NbtOps.INSTANCE);
    }

    private int freeLines() {
        return Math.max(0, InsightSettings.maxLines - this.lines.size());
    }

    private static Component nameTimes(Component var0, int var1) {
        return Component.empty().append(var0).append(Component.literal(" x" + var1));
    }

    private void addDetail(Component var1) {
        if (var1 != null && this.lines.size() < 64 && !var1.getString().isBlank()) {
            this.addText(Component.empty().withStyle(ChatFormatting.GRAY).append(var1), 64);
        }
    }

    private void addRaw(String var1, int var2) {
        if (var2 > 0) {
            int var3 = Math.max(4, (int)(1.25F * var2 * InsightSettings.wrapChars));
            boolean var4 = var1.length() > var3;
            String var5 = var4 ? var1.substring(0, var3) : var1;
            this.addText(Component.literal(var5).withStyle(ChatFormatting.GRAY), var2, var4);
        }
    }

    private int addText(Component var1, int var2) {
        return this.addText(var1, var2, false);
    }

    private int addText(Component var1, int var2, boolean var3) {
        if (var2 <= 0) {
            return 0;
        }

        List var4 = this.font.split(var1, this.wrapWidth);
        if (var4.isEmpty()) {
            return 0;
        }

        int var5 = Math.min(var4.size(), var2);
        boolean var6 = var3 || var4.size() > var5;

        for (int var7 = 0; var7 < var5; var7++) {
            FormattedCharSequence var8 = (FormattedCharSequence)var4.get(var7);
            if (var6 && var7 == var5 - 1) {
                var8 = FormattedCharSequence.composite(var8, FormattedCharSequence.forward("...", Style.EMPTY.withColor(ChatFormatting.GRAY)));
            }

            this.lines.add(InsightLine.Text.of(var8, this.font.width(var8)));
        }

        return var5;
    }

    private InsightLine textLine(Component var1) {
        FormattedCharSequence var2 = var1.getVisualOrderText();
        return InsightLine.Text.of(var2, this.font.width(var2));
    }
}
