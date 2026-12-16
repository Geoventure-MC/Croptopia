package com.epherical.croptopia;

import java.util.List;
import net.minecraft.client.color.block.BlockTintSources;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/** Portage 26.3 : teinte des feuilles de Croptopia selon le biome, comme les feuilles de chêne (classe chargée côté client seulement). */
final class CroptopiaClientColors {

    private CroptopiaClientColors() {}

    static void register(IEventBus bus) {
        bus.addListener(RegisterColorHandlersEvent.BlockTintSources.class,
                event -> event.register(List.of(BlockTintSources.foliage()), new ClientFunctions().leaves()));
    }
}
