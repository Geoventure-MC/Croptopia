package com.epherical.croptopia;

import net.minecraft.world.level.block.Block;

public class ClientFunctions {

    public Block[] leaves() {
        return CroptopiaMod.leafBlocks.toArray(Block[]::new);
    }
}
