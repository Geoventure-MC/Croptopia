package com.epherical.croptopia.register;

import com.epherical.croptopia.register.helpers.FarmlandCrop;
import com.epherical.croptopia.register.helpers.Tree;
import com.epherical.croptopia.register.helpers.TreeCrop;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

/**
 * Cultures, graines et pousses compostables.
 * <p>
 * Portage 26.3 : {@code ComposterBlock.COMPOSTABLES} n'existe plus ; la chance de compost est le composant d'objet
 * {@code compostable}. Les chances d'origine correspondent aux paliers vanilla : 0,65 = medium, 0,5 = low_medium,
 * 0,3 = low.
 */
public class Composter {

    public void init(ModifyDefaultComponentsEvent event) {
        for (FarmlandCrop crop : FarmlandCrop.FARMLAND_CROPS) {
            register(event, ContextIntProviders.COMPOSTABLE_MEDIUM, crop.asItem());
            register(event, ContextIntProviders.COMPOSTABLE_LOW, crop.getSeedItem());
        }
        for (TreeCrop crop : TreeCrop.TREE_CROPS) {
            register(event, ContextIntProviders.COMPOSTABLE_MEDIUM, crop.asItem());
            register(event, ContextIntProviders.COMPOSTABLE_LOW_MEDIUM, crop.getSaplingItem());
        }
        for (Tree crop : Tree.copy()) {
            register(event, ContextIntProviders.COMPOSTABLE_MEDIUM, crop.asItem());
            register(event, ContextIntProviders.COMPOSTABLE_LOW_MEDIUM, crop.getSapling());
        }
    }

    private static void register(ModifyDefaultComponentsEvent event, ResourceKey<ContextIntProvider> layers, ItemLike item) {
        event.modify(item, (components, context, it) -> components.set(DataComponents.COMPOSTABLE, new Compostable(layers)));
    }
}
