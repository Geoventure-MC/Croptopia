package com.epherical.croptopia.gametest;

import com.epherical.croptopia.common.MiscNames;
import com.epherical.croptopia.register.Content;
import com.epherical.croptopia.register.helpers.FarmlandCrop;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Tests de fumée du portage 26.3 de Croptopia : les données converties se chargent et les comportements réécrits sans
 * mixin (écorçage de la cannelle, récolte au clic droit, compost, boissons) tiennent. Code de test uniquement.
 */
@EventBusSubscriber(modid = MiscNames.MOD_ID)
public final class PortSmokeTests {

    private static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();

    static {
        TESTS.put("registries_filled", h -> {
            long items = BuiltInRegistries.ITEM.keySet().stream().filter(id -> id.getNamespace().equals(MiscNames.MOD_ID)).count();
            long blocks = BuiltInRegistries.BLOCK.keySet().stream().filter(id -> id.getNamespace().equals(MiscNames.MOD_ID)).count();
            h.assertTrue(items > 350, "objets croptopia enregistrés : " + items);
            h.assertTrue(blocks > 100, "blocs croptopia enregistrés : " + blocks);
            h.succeed();
        });
        // Anciens ids de Pam's : chaque ligne de la table mène à un bloc ou un objet réel (geomods : seulement s'il est là).
        TESTS.put("pam_aliases_resolve", h -> {
            List<String> bad = new ArrayList<>();
            int n = 0;
            try (var in = new java.io.BufferedReader(new java.io.InputStreamReader(
                    PortSmokeTests.class.getResourceAsStream("/data/croptopia/compat/pamhc2.txt")))) {
                for (String l; (l = in.readLine()) != null; ) {
                    String[] p = l.split(" ");
                    if (p.length != 3 || p[2].startsWith("geomods:")) continue;
                    n++;
                    var reg = p[0].equals("b") ? BuiltInRegistries.BLOCK : BuiltInRegistries.ITEM;
                    var to = reg.getOptional(Identifier.parse(p[2]));
                    if (to.isEmpty() || !to.equals(reg.getOptional(Identifier.parse(p[1])))) bad.add(l);
                }
            } catch (java.io.IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
            h.assertTrue(bad.isEmpty() && n > 1500, n + " lignes, sans cible : " + bad);
            h.succeed();
        });
        // Un fruit et un jardin de la carte 1.20.1, tels qu'écrits dans un chunk (« age=7 » n'existe pas chez l'arbre).
        TESTS.put("pam_map_blocks_load", h -> {
            for (String[] c : new String[][] {{"pamhc2trees:pampistachio", "cashew_crop"}, {"pamhc2crops:windygarden", "windy_garden"}}) {
                var tag = new net.minecraft.nbt.CompoundTag();
                tag.putString("id", c[0]);
                var props = new net.minecraft.nbt.CompoundTag();
                props.putString("age", "7");
                props.putString("waterlogged", "false");
                tag.put("properties", props);
                BlockState s = BlockState.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, tag).resultOrPartial().orElseThrow();
                h.assertTrue(BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath().equals(c[1]), c[0] + " -> " + s);
            }
            h.succeed();
        });
        TESTS.put("gardens_drop_a_crop", h -> {
            BlockPos p = new BlockPos(1, 2, 1);
            h.setBlock(p.below(), net.minecraft.world.level.block.Blocks.GRAVEL);
            Content.GARDENS.forEach((climate, garden) -> {
                h.setBlock(p, garden);
                h.assertTrue(h.getBlockState(p).canSurvive(h.getLevel(), h.absolutePos(p)), climate + " tient sur du gravier");
                List<ItemStack> drops = net.minecraft.world.level.block.Block.getDrops(h.getBlockState(p), h.getLevel(), h.absolutePos(p), null);
                h.assertTrue(drops.size() == 1 && BuiltInRegistries.ITEM.getKey(drops.getFirst().getItem()).getNamespace().equals(MiscNames.MOD_ID),
                        climate + " donne " + drops);
            });
            h.succeed();
        });
        TESTS.put("every_item_has_a_model_definition", h -> {
            List<String> missing = new ArrayList<>();
            for (Identifier id : BuiltInRegistries.ITEM.keySet()) {
                if (!id.getNamespace().equals(MiscNames.MOD_ID)) continue;
                if (PortSmokeTests.class.getResource("/assets/croptopia/items/" + id.getPath() + ".json") == null) missing.add(id.getPath());
            }
            h.assertTrue(missing.isEmpty(), "objets sans assets/croptopia/items/*.json (texture manquante en jeu) : " + missing);
            h.succeed();
        });
        TESTS.put("recipes_load", h -> {
            for (String path : new String[] {"beer", "almond_brittle", "artichoke_dip", "banana_cream_pie"}) recipe(h, path);
            long n = h.getLevel().getServer().getRecipeManager().getRecipes().stream()
                    .filter(r -> r.id().identifier().getNamespace().equals(MiscNames.MOD_ID)).count();
            h.assertTrue(n > 300, "recettes croptopia chargées : " + n);
            h.succeed();
        });
        TESTS.put("item_components", h -> {
            ItemStack tomato = new ItemStack(Content.TOMATO);
            h.assertTrue(tomato.has(DataComponents.COMPOSTABLE), "tomate non compostable");
            h.assertTrue(new ItemStack(Content.TOMATO.getSeedItem()).has(DataComponents.COMPOSTABLE), "graine de tomate non compostable");
            ItemStack coffee = new ItemStack(Content.COFFEE);
            h.assertTrue(coffee.has(DataComponents.FOOD), "café sans nourriture");
            h.assertTrue(coffee.has(DataComponents.CONSUMABLE), "café non consommable");
            h.assertTrue(coffee.has(DataComponents.USE_REMAINDER), "café sans bouteille rendue");
            h.assertTrue(new ItemStack(Content.LEEK_SOUP).has(DataComponents.USE_REMAINDER), "soupe sans bol rendu");
            h.succeed();
        });
        TESTS.put("drink_returns_bottle", h -> {
            Player player = h.makeMockPlayer(GameType.SURVIVAL);
            ItemStack coffee = new ItemStack(Content.COFFEE);
            ItemStack left = coffee.finishUsingItem(h.getLevel(), player);
            h.assertTrue(left.is(Items.GLASS_BOTTLE), "après avoir bu un café : " + left);
            h.succeed();
        });
        TESTS.put("cinnamon_strips_with_axe", h -> {
            BlockPos pos = new BlockPos(1, 1, 1);
            h.setBlock(pos, Content.CINNAMON.getLog());
            Player player = h.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
            BlockPos abs = h.absolutePos(pos);
            CommonHooks.onRightClickBlock(player, InteractionHand.MAIN_HAND, abs,
                    new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(abs), net.minecraft.core.Direction.UP, abs, false));
            h.assertBlockPresent(Content.CINNAMON.getStrippedLog(), pos);
            h.assertItemEntityPresent(Content.CINNAMON.asItem(), pos, 2.0);
            h.succeed();
        });
        TESTS.put("right_click_harvest", h -> {
            BlockPos pos = new BlockPos(1, 2, 1);
            h.setBlock(pos.below(), net.minecraft.world.level.block.Blocks.FARMLAND);
            FarmlandCrop crop = Content.TOMATO;
            CropBlock block = (CropBlock) crop.asBlock();
            h.setBlock(pos, block.getStateForAge(block.getMaxAge()));
            Player player = h.makeMockPlayer(GameType.SURVIVAL);
            BlockPos abs = h.absolutePos(pos);
            CommonHooks.onRightClickBlock(player, InteractionHand.MAIN_HAND, abs,
                    new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(abs), net.minecraft.core.Direction.UP, abs, false));
            BlockState after = h.getBlockState(pos);
            h.assertTrue(after.is(block) && block.getAge(after) == 0, "après récolte : " + after);
            h.assertItemEntityPresent(Content.TOMATO.asItem(), pos, 2.0);
            h.succeed();
        });
        TESTS.put("crop_loot_respects_age", h -> {
            CropBlock block = (CropBlock) Content.TOMATO.asBlock();
            BlockPos young = new BlockPos(1, 2, 1), ripe = new BlockPos(3, 2, 1);
            h.setBlock(young.below(), net.minecraft.world.level.block.Blocks.FARMLAND);
            h.setBlock(ripe.below(), net.minecraft.world.level.block.Blocks.FARMLAND);
            h.setBlock(young, block.getStateForAge(0));
            h.setBlock(ripe, block.getStateForAge(block.getMaxAge()));
            h.getLevel().destroyBlock(h.absolutePos(young), true);
            h.getLevel().destroyBlock(h.absolutePos(ripe), true);
            h.assertItemEntityNotPresent(Content.TOMATO.asItem(), young, 0.9);
            h.assertItemEntityPresent(Content.TOMATO.getSeedItem(), young, 0.9);
            h.assertItemEntityPresent(Content.TOMATO.asItem(), ripe, 0.9);
            h.succeed();
        });
        TESTS.put("salt_ore_drops_salt", h -> {
            BlockPos pos = new BlockPos(1, 1, 1);
            h.setBlock(pos, Content.SALT_ORE_BLOCK);
            h.getLevel().destroyBlock(h.absolutePos(pos), true);
            h.assertItemEntityPresent(Content.SALT, pos, 1.5);
            h.succeed();
        });
        TESTS.put("worldgen_and_modifiers_load", h -> {
            var access = h.getLevel().registryAccess();
            for (String id : new String[] {"random_crop_placed", "disk_salt_placed", "apple_tree_placed", "cinnamon_tree_placed"}) {
                h.assertTrue(access.lookupOrThrow(Registries.PLACED_FEATURE).get(ResourceKey.create(Registries.PLACED_FEATURE, res(id))).isPresent(),
                        "placed_feature absente : " + id);
            }
            for (String id : new String[] {"random_crops", "salt_disk", "tree_modifiers"}) {
                h.assertTrue(access.lookupOrThrow(NeoForgeRegistries.Keys.BIOME_MODIFIERS).get(ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, res(id))).isPresent(),
                        "biome_modifier absent : " + id);
            }
            h.succeed();
        });
        TESTS.put("flammable_cinnamon", h -> {
            BlockState log = Content.CINNAMON.getLog().defaultBlockState();
            h.assertTrue(log.getFlammability(h.getLevel(), BlockPos.ZERO, net.minecraft.core.Direction.UP) > 0, "bûche de cannelle ininflammable");
            h.succeed();
        });
    }

    private static void recipe(GameTestHelper h, String path) {
        ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, res(path));
        h.assertTrue(h.getLevel().getServer().getRecipeManager().byKey(key).isPresent(), "recette absente : " + key.identifier());
    }

    private static Identifier res(String path) {
        return Identifier.fromNamespaceAndPath(MiscNames.MOD_ID, path);
    }

    @SubscribeEvent
    public static void onRegisterFunctions(RegisterEvent event) {
        TESTS.forEach((name, fn) -> event.register(Registries.TEST_FUNCTION, res(name), () -> fn));
    }

    @SubscribeEvent
    public static void onRegisterTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(res("port_smoke"));
        TESTS.keySet().forEach(name -> event.registerTest(res(name),
                new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, res(name)),
                        new TestData<>(env, Identifier.withDefaultNamespace("empty"), 100, 0, true))));
    }
}
