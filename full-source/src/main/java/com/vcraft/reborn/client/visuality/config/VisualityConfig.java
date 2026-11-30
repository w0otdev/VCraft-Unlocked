package com.vcraft.reborn.client.visuality.config;

import java.util.ArrayList;
import java.util.List;

public class VisualityConfig {
    public static final ArrayList<String> DEFAULT_HIT_PARTICLES = new ArrayList<>(
        List.of(
            "minecraft:skeleton/visuality:bone",
            "minecraft:skeleton_horse/visuality:bone",
            "minecraft:stray/visuality:stray",
            "minecraft:wither_skeleton/visuality:wither_bone",
            "minecraft:chicken/visuality:feather",
            "minecraft:villager/visuality:emerald",
            "minecraft:wandering_trader/visuality:emerald",
            "minecraft:piglin/visuality:gold",
            "minecraft:zombified_piglin/visuality:gold",
            "minecraft:creeper/visuality:gunpowder",
            "minecraft:bogged/visuality:bogged",
            "minecraft:parched/visuality:parched",
            "minecraft:blaze/visuality:blaze_rod",
            "minecraft:breeze/visuality:breeze_rod",
            "minecraft:strider/visuality:strider",
            "minecraft:phantom/visuality:phantom"
        )
    );
    public boolean slimeEnabled = true;
    public int slimeColor = 8978297;
    public boolean chargeEnabled = true;
    public boolean soulEnabled = true;
    public boolean biomeColoredRain = true;
    public VisualityConfig.WaterCirclesConfigOption waterCircles = new VisualityConfig.WaterCirclesConfigOption();
    public boolean hitParticlesEnabled = true;
    public ArrayList<String> hitParticleEntries = new ArrayList<>(DEFAULT_HIT_PARTICLES);

    public static class WaterCirclesConfigOption {
        public int density = 10;
        public int radius = 16;
        public boolean enabled = true;
        public boolean colored = true;
    }
}
