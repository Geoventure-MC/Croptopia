package com.epherical.croptopia.register;

import java.util.regex.Pattern;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

/**
 * Bois du mod utilisables comme combustible. En 1.20.1 les tags ({@code minecraft:planks}, {@code logs_that_burn}...)
 * suffisaient ; en 26.3 chaque objet porte le composant {@code cooking_fuel}. Durées : celles du bois vanilla.
 */
public final class WoodFuels {
    private WoodFuels() {}

    private static final Pattern WOOD = Pattern.compile("(stripped_)?cinnamon_(log|wood)|[a-z_]+_sapling");

    public static void apply(ModifyDefaultComponentsEvent event) {
        BuiltInRegistries.ITEM.keySet().stream()
                .filter(id -> id.getNamespace().equals("croptopia") && WOOD.matcher(id.getPath()).matches())
                .forEach(id -> event.modify(BuiltInRegistries.ITEM.getValue(id), (components, context, key) ->
                        components.set(DataComponents.COOKING_FUEL,
                                new CookingFuel(time(id.getPath()), ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER))));
    }

    private static ResourceKey<ContextIntProvider> time(String path) {
        if (path.endsWith("_slab")) return ContextIntProviders.COOKING_TIME_WOOD_SLABS;
        if (path.endsWith("_sapling")) return ContextIntProviders.COOKING_TIME_WOOD_ITEMS_SMALL;
        if (path.endsWith("_door")) return ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE;
        return ContextIntProviders.COOKING_TIME_WOOD_BLOCKS;
    }
}
