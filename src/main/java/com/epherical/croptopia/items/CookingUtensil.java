package com.epherical.croptopia.items;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStackTemplate;

public class CookingUtensil extends Item {

    public CookingUtensil(Properties settings) {
        super(settings);
    }

    /** A utensil stays in the crafting grid (Geoventure 26.3 port: replaces the former ItemMixin). */
    @Override
    public ItemStackTemplate getCraftingRemainder(ItemInstance instance) {
        return new ItemStackTemplate(this);
    }
}
