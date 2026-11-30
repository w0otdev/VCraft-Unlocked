package com.vcraft.reborn.client.advancements;

import net.minecraft.advancements.AdvancementType;
import net.minecraft.resources.Identifier;

public enum ReloadedWidgetType {
    OBTAINED(
        Identifier.withDefaultNamespace("advancements/box_obtained"),
        Identifier.withDefaultNamespace("advancements/task_frame_obtained"),
        Identifier.withDefaultNamespace("advancements/challenge_frame_obtained"),
        Identifier.withDefaultNamespace("advancements/goal_frame_obtained"),
        Identifier.parse("advancements_reloaded:box_obtained_dimmed"),
        Identifier.parse("advancements_reloaded:task_frame_obtained_dimmed"),
        Identifier.parse("advancements_reloaded:challenge_frame_obtained_dimmed"),
        Identifier.parse("advancements_reloaded:goal_frame_obtained_dimmed")
    ),
    UNOBTAINED(
        Identifier.withDefaultNamespace("advancements/box_unobtained"),
        Identifier.withDefaultNamespace("advancements/task_frame_unobtained"),
        Identifier.withDefaultNamespace("advancements/challenge_frame_unobtained"),
        Identifier.withDefaultNamespace("advancements/goal_frame_unobtained"),
        Identifier.parse("advancements_reloaded:box_unobtained_dimmed"),
        Identifier.parse("advancements_reloaded:task_frame_unobtained_dimmed"),
        Identifier.parse("advancements_reloaded:challenge_frame_unobtained_dimmed"),
        Identifier.parse("advancements_reloaded:goal_frame_unobtained_dimmed")
    );

    private final Identifier boxSprite;
    private final Identifier taskFrameSprite;
    private final Identifier challengeFrameSprite;
    private final Identifier goalFrameSprite;
    private final Identifier boxSpriteDimmed;
    private final Identifier taskFrameSpriteDimmed;
    private final Identifier challengeFrameSpriteDimmed;
    private final Identifier goalFrameSpriteDimmed;

    ReloadedWidgetType(
        Identifier nullxx,
        Identifier nullxxx,
        Identifier nullxxxx,
        Identifier nullxxxxx,
        Identifier nullxxxxxx,
        Identifier nullxxxxxxx,
        Identifier nullxxxxxxxx,
        Identifier nullxxxxxxxxx
    ) {
        this.boxSprite = nullxx;
        this.taskFrameSprite = nullxxx;
        this.challengeFrameSprite = nullxxxx;
        this.goalFrameSprite = nullxxxxx;
        this.boxSpriteDimmed = nullxxxxxx;
        this.taskFrameSpriteDimmed = nullxxxxxxx;
        this.challengeFrameSpriteDimmed = nullxxxxxxxx;
        this.goalFrameSpriteDimmed = nullxxxxxxxxx;
    }

    public Identifier boxSprite(boolean var1) {
        return var1 ? this.boxSpriteDimmed : this.boxSprite;
    }

    public Identifier frameSprite(AdvancementType var1, boolean var2) {
        return switch (var1) {
            case TASK -> var2 ? this.taskFrameSpriteDimmed : this.taskFrameSprite;
            case CHALLENGE -> var2 ? this.challengeFrameSpriteDimmed : this.challengeFrameSprite;
            case GOAL -> var2 ? this.goalFrameSpriteDimmed : this.goalFrameSprite;
        };
    }
}
