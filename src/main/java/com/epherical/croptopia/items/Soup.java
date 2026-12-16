package com.epherical.croptopia.items;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * Plat servi dans un bol.
 * <p>
 * Portage 26.3 : le bol vide est rendu par {@code use_remainder} (usingConvertsTo), comme la soupe vanilla ; la
 * nourriture est appliquée par le composant {@code consumable}.
 */
public class Soup extends Item {

    public Soup(Properties settings) {
        super(settings.usingConvertsTo(Items.BOWL));
    }
}
