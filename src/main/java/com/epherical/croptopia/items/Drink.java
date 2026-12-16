package com.epherical.croptopia.items;

import com.epherical.croptopia.CroptopiaMod;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.level.Level;

/**
 * Boisson de Croptopia.
 * <p>
 * Portage 26.3 : l'animation, le son de boisson, la nourriture, les statistiques et le critère de consommation sont
 * portés par le composant {@code consumable} ({@link Consumables#DEFAULT_DRINK}) ; la bouteille vide est rendue par
 * {@code use_remainder} (usingConvertsTo, posé dans Content avec craftRemainder), comme les boissons vanilla.
 */
public class Drink extends Item {

    public Drink(Properties settings) {
        super(settings.component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
        if (user instanceof Player player && !player.getAbilities().instabuild && stack.has(DataComponents.FOOD)) {
            CroptopiaMod.getInstance().platform().invokeDrinkEvent(stack, player);
        }
        return super.finishUsingItem(stack, world, user);
    }
}
