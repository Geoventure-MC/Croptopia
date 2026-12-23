package com.epherical.croptopia;

import com.epherical.croptopia.blocks.LeafCropBlock;
import com.epherical.croptopia.common.MiscNames;
import com.epherical.croptopia.common.PlatformAdapter;
import com.epherical.croptopia.config.CroptopiaConfig;
import com.epherical.croptopia.config.TreeConfiguration;
import com.epherical.croptopia.items.SeedItem;
import com.epherical.croptopia.register.Composter;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;

public record CroptopiaMod(PlatformAdapter<?> platform, CroptopiaConfig config) {
    public static ArrayList<Item> cropItems = new ArrayList<>();
    public static ArrayList<Block> cropBlocks = new ArrayList<>();
    public static ArrayList<Block> leafBlocks = new ArrayList<>();
    public static ArrayList<Item> seeds = new ArrayList<>();

    private static CroptopiaMod mod;


    public CroptopiaMod(PlatformAdapter<?> platform, CroptopiaConfig config) {
        this.platform = platform;
        this.config = config;
        mod = this;
    }

    public void registerCompost(net.neoforged.neoforge.event.ModifyDefaultComponentsEvent event) {
        new Composter().init(event);
        com.epherical.croptopia.register.WoodFuels.apply(event);
    }

    public static CroptopiaMod getInstance() {
        return mod;
    }

    /**
     * Portage 26.3 : identifiant de l'entrée en cours d'enregistrement. Les propriétés de bloc et d'objet doivent
     * porter leur identifiant dès la construction ; l'enregistrement NeoForge le pose avant d'appeler chaque fournisseur.
     */
    public static Identifier registering;

    public static Item.Properties createGroup() {
        return new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM,
                java.util.Objects.requireNonNull(registering, "objet Croptopia créé hors enregistrement")));
    }

    public static BlockBehaviour.Properties blockProps() {
        return BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                java.util.Objects.requireNonNull(registering, "bloc Croptopia créé hors enregistrement")));
    }

    public static Identifier createIdentifier(String name) {
        return Identifier.fromNamespaceAndPath(MiscNames.MOD_ID, name);
    }

    public static BlockBehaviour.Properties createCropSettings() {
        return CroptopiaMod.blockProps().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.CROP);
    }

    public static LeafCropBlock createLeavesBlock() {
        return new LeafCropBlock(CroptopiaMod.blockProps().mapColor(MapColor.PLANT).strength(0.2F).ignitedByLava().randomTicks().sound(SoundType.GRASS).noOcclusion().isValidSpawn(CroptopiaMod::canSpawnOnLeaves).isSuffocating((a, b, c) -> false).isViewBlocking((a, b, c, d) -> false));
    }

    public static LeavesBlock createRegularLeavesBlock() {
        return new net.minecraft.world.level.block.TintedParticleLeavesBlock(0.01F, CroptopiaMod.blockProps().mapColor(MapColor.PLANT).strength(0.2F).ignitedByLava().randomTicks().sound(SoundType.GRASS).noOcclusion().isValidSpawn(CroptopiaMod::canSpawnOnLeaves).isSuffocating(CroptopiaMod::never).isViewBlocking((a, b, c, d) -> false));
    }

    public static BlockBehaviour.Properties createSaplingSettings() {
        return CroptopiaMod.blockProps().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.GRASS);
    }

    private static boolean never(BlockState state, BlockGetter world, BlockPos pos) {
        return false;
    }

    public static boolean canSpawnOnLeaves(BlockState state, BlockGetter world, BlockPos pos, EntityType<?> type) {
        return type == net.minecraft.world.entity.EntityTypes.OCELOT || type == net.minecraft.world.entity.EntityTypes.PARROT;
    }
}
