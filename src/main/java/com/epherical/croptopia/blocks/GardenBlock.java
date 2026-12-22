package com.epherical.croptopia.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Jardin sauvage (Geoventure) : casse à la main, il donne une culture de son climat. Il prend la place des jardins de Pam's
 * HarvestCraft 2 sur les cartes déjà générées en 1.20.1.
 */
public class GardenBlock extends VegetationBlock {

    /** Les six climats de Pam's, dans son ordre. */
    public static final String[] CLIMATES = {"arid", "frost", "shaded", "soggy", "tropical", "windy"};

    private static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 13.0D, 14.0D);

    public GardenBlock(Properties settings) {
        super(settings);
    }

    /** Tout sol plein : les cartes de Geoventure en ont posé sur du sable, du gravier et de la roche. */
    @Override
    protected boolean mayPlaceOn(BlockState floor, BlockGetter world, BlockPos pos) {
        return super.mayPlaceOn(floor, world, pos) || floor.isFaceSturdy(world, pos, Direction.UP);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
