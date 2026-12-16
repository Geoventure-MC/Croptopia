package com.epherical.croptopia.config;

import com.google.common.collect.SetMultimap;

import java.util.Collection;
import java.util.Set;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class TreeConfiguration {

    private Set<ResourceKey<Biome>> treesAllowedInBiome;
    private ResourceKey<PlacedFeature> featureKey;

    public TreeConfiguration(ResourceKey<PlacedFeature> featureKey, Collection<ResourceKey<Biome>> treesAllowedInBiome) {
        this.featureKey = featureKey;
        this.treesAllowedInBiome = Set.copyOf(treesAllowedInBiome);
    }


    public static void createSameTreeConfigs(SetMultimap<ResourceKey<PlacedFeature>, ResourceKey<Biome>> map, Collection<ResourceKey<Biome>> biomes, ResourceKey<PlacedFeature>... keys) {
        for (ResourceKey<PlacedFeature> key : keys) {
            map.putAll(key, biomes);
        }
    }

    public ResourceKey<PlacedFeature> getFeatureKey() {
        return featureKey;
    }

    public Set<ResourceKey<Biome>> getTreesAllowedInBiome() {
        return treesAllowedInBiome;
    }
}
