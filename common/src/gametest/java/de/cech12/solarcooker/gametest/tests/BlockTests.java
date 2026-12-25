package de.cech12.solarcooker.gametest.tests;

import de.cech12.solarcooker.Constants;
import de.cech12.solarcooker.block.SolarCookerBlock;
import de.cech12.solarcooker.blockentity.SolarCookerBlockEntity;
import de.cech12.solarcooker.gametest.Cookers;
import de.cech12.solarcooker.gametest.KnownIssues;
import de.cech12.solarcooker.gametest.Platforms;
import de.cech12.solarcooker.gametest.SolarCookerGameTests;
import de.cech12.solarcooker.gametest.TestUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;

/**
 * Solar cooker and shining block of diamond as blocks: registration, properties, drops, comparator signal.
 */
public final class BlockTests {

    private static final BlockPos POS = TestUtils.CENTER;

    private BlockTests() {}

    public static void register(SolarCookerGameTests.TestCollector tests) {
        tests.add("block/is_registered", BlockTests::isRegistered);
        tests.add("block/solar_cooker_properties", BlockTests::solarCookerProperties);
        tests.add("block/shining_block_properties", BlockTests::shiningBlockProperties);
        tests.add("block/faces_the_player", BlockTests::facesThePlayer);
        tests.add("block/rotate_and_mirror", BlockTests::rotateAndMirror);
        tests.add("block/drops_itself", BlockTests::dropsItself);
        tests.add("block/drops_content", BlockTests::dropsContent);
        tests.add("block/drops_experience", BlockTests::dropsExperience);
        tests.add("block/experience_is_saved", BlockTests::experienceIsSaved);
        tests.add("block/named_cooker", BlockTests::namedCooker);
        tests.add("block/named_cooker_drops_with_name", BlockTests::namedCookerDropsWithName);
        tests.add("block/drops_can_be_destroyed_by_explosions", BlockTests::dropsCanBeDestroyedByExplosions);
        tests.add("block/comparator_signal", BlockTests::comparatorSignal);
        tests.add("block/clear_content", BlockTests::clearContent);
    }

    /** Ids of blocks, items, block entity and recipe type (they are saved in worlds or used in data packs). */
    public static void isRegistered(GameTestHelper helper) {
        TestUtils.assertEquals(helper, BuiltInRegistries.BLOCK.getKey(Constants.SOLAR_COOKER_BLOCK.get()), Constants.id("solar_cooker"), "cooker block");
        TestUtils.assertEquals(helper, BuiltInRegistries.BLOCK.getKey(Constants.SHINING_DIAMOND_BLOCK_BLOCK.get()), Constants.id("shining_diamond_block"), "shining block");
        TestUtils.assertEquals(helper, BuiltInRegistries.ITEM.getKey(Constants.SOLAR_COOKER_ITEM.get()), Constants.id("solar_cooker"), "cooker item");
        TestUtils.assertEquals(helper, BuiltInRegistries.ITEM.getKey(Constants.SHINING_DIAMOND_BLOCK_ITEM.get()), Constants.id("shining_diamond_block"), "shining block item");
        TestUtils.assertEquals(helper, BuiltInRegistries.ITEM.getKey(Constants.REFLECTOR_ITEM.get()), Constants.id("reflector"), "reflector");
        TestUtils.assertEquals(helper, Constants.SOLAR_COOKER_BLOCK.get().asItem(), Constants.SOLAR_COOKER_ITEM.get(), "item of the cooker block");
        TestUtils.assertEquals(helper, Constants.SHINING_DIAMOND_BLOCK_BLOCK.get().asItem(), Constants.SHINING_DIAMOND_BLOCK_ITEM.get(), "item of the shining block");
        SolarCookerBlockEntity cooker = Cookers.place(helper, POS);
        TestUtils.assertEquals(helper, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(cooker.getType()), Constants.id("solar_cooker"), "block entity type");
        Constants.SOLAR_COOKER_BLOCK.get().getStateDefinition().getPossibleStates().forEach(state -> helper.assertTrue(cooker.getType().isValid(state), "invalid block entity type for " + state));
        helper.succeed();
    }

    public static void solarCookerProperties(GameTestHelper helper) {
        Cookers.place(helper, POS);
        BlockState state = Constants.SOLAR_COOKER_BLOCK.get().defaultBlockState();
        TestUtils.assertEquals(helper, state.getDestroySpeed(helper.getLevel(), helper.absolutePos(POS)), 2.5F, "hardness");
        TestUtils.assertEquals(helper, state.getBlock().getExplosionResistance(), 3.5F, "explosion resistance");
        TestUtils.assertEquals(helper, state.getSoundType(), SoundType.WOOD, "sound");
        TestUtils.assertEquals(helper, state.getMapColor(helper.getLevel(), helper.absolutePos(POS)), MapColor.WOOD, "map color");
        TestUtils.assertEquals(helper, state.getRenderShape(), RenderShape.MODEL, "render shape");
        helper.assertTrue(state.is(BlockTags.MINEABLE_WITH_AXE), "the cooker is not mined with an axe");
        TestUtils.assertEquals(helper, state.getShape(helper.getLevel(), helper.absolutePos(POS)).bounds(), new AABB(1 / 16D, 0, 1 / 16D, 15 / 16D, 14 / 16D, 15 / 16D), "shape");
        for (var property : List.of(SolarCookerBlock.SUNLIT, SolarCookerBlock.BURNING, SolarCookerBlock.LEFT_REFLECTOR, SolarCookerBlock.RIGHT_REFLECTOR, SolarCookerBlock.NEW_ITEM)) {
            helper.assertFalse(state.getValue(property), property + " is set by default");
        }
        helper.succeed();
    }

    public static void shiningBlockProperties(GameTestHelper helper) {
        BlockState state = Constants.SHINING_DIAMOND_BLOCK_BLOCK.get().defaultBlockState();
        TestUtils.assertEquals(helper, state.getLightEmission(), 15, "light");
        TestUtils.assertEquals(helper, state.getDestroySpeed(helper.getLevel(), helper.absolutePos(POS)), 5F, "hardness");
        TestUtils.assertEquals(helper, state.getBlock().getExplosionResistance(), 6F, "explosion resistance");
        TestUtils.assertEquals(helper, state.getSoundType(), SoundType.METAL, "sound");
        TestUtils.assertEquals(helper, state.getMapColor(helper.getLevel(), helper.absolutePos(POS)), MapColor.DIAMOND, "map color");
        helper.assertTrue(state.is(BlockTags.MINEABLE_WITH_PICKAXE), "the shining block is not mined with a pickaxe");
        helper.assertTrue(TestUtils.player(helper, GameType.SURVIVAL, new ItemStack(Items.IRON_PICKAXE)).hasCorrectToolForDrops(state), "no drop with an iron pickaxe");
        helper.assertFalse(TestUtils.player(helper, GameType.SURVIVAL, ItemStack.EMPTY).hasCorrectToolForDrops(state), "drop without tool");
        helper.succeed();
    }

    public static void facesThePlayer(GameTestHelper helper) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            helper.setBlock(POS, Blocks.AIR);
            ServerPlayer player = TestUtils.player(helper, GameType.SURVIVAL, new ItemStack(Constants.SOLAR_COOKER_ITEM.get()));
            player.setYRot(direction.toYRot());
            helper.placeAt(player, player.getMainHandItem(), POS.below(), Direction.UP);
            helper.assertBlockPresent(Constants.SOLAR_COOKER_BLOCK.get(), POS);
            TestUtils.assertEquals(helper, helper.getBlockState(POS).getValue(SolarCookerBlock.FACING), direction.getOpposite(), "front of the cooker");
        }
        helper.succeed();
    }

    /** Needed for structures. */
    public static void rotateAndMirror(GameTestHelper helper) {
        BlockState north = Constants.SOLAR_COOKER_BLOCK.get().defaultBlockState().setValue(SolarCookerBlock.FACING, Direction.NORTH);
        TestUtils.assertEquals(helper, north.rotate(Rotation.CLOCKWISE_90).getValue(SolarCookerBlock.FACING), Direction.EAST, "rotated front");
        TestUtils.assertEquals(helper, north.mirror(Mirror.LEFT_RIGHT).getValue(SolarCookerBlock.FACING), Direction.SOUTH, "mirrored front");
        TestUtils.assertEquals(helper, north.mirror(Mirror.FRONT_BACK).getValue(SolarCookerBlock.FACING), Direction.NORTH, "front mirrored on the other axis");
        helper.succeed();
    }

    private static List<ItemStack> drops(GameTestHelper helper, BlockState state) {
        return Block.getDrops(state, helper.getLevel(), helper.absolutePos(POS), helper.getLevel().getBlockEntity(helper.absolutePos(POS)));
    }

    public static void dropsItself(GameTestHelper helper) {
        Cookers.place(helper, POS);
        for (Block block : List.of(Constants.SOLAR_COOKER_BLOCK.get(), Constants.SHINING_DIAMOND_BLOCK_BLOCK.get())) {
            List<ItemStack> drops = drops(helper, block.defaultBlockState());
            helper.assertTrue(drops.size() == 1 && ItemStack.matches(drops.getFirst(), new ItemStack(block)), block + " drops " + drops);
        }
        helper.assertTrue(TestUtils.player(helper, GameType.SURVIVAL, ItemStack.EMPTY).hasCorrectToolForDrops(Constants.SOLAR_COOKER_BLOCK.get().defaultBlockState()), "the cooker needs a tool to drop");
        helper.succeed();
    }

    public static void dropsContent(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.place(helper, POS);
        cooker.setItem(Cookers.INPUT, new ItemStack(Items.COD, 3));
        cooker.setItem(Cookers.OUTPUT, new ItemStack(Items.COOKED_COD, 2));
        cooker.setItem(Cookers.REFLECTOR_LEFT, Cookers.reflector());
        cooker.setItem(Cookers.REFLECTOR_RIGHT, Cookers.reflector());
        helper.destroyBlock(POS);
        helper.assertItemEntityCountIs(Items.COD, POS, 3, 3);
        helper.assertItemEntityCountIs(Items.COOKED_COD, POS, 3, 2);
        helper.assertItemEntityCountIs(Constants.REFLECTOR_ITEM.get(), POS, 3, 2);
        helper.succeed();
    }

    private static SolarCookerBlockEntity cookBread(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.placeWith(helper, new ItemStack(Items.WHEAT, 5));
        Cookers.tick(helper, cooker, 200);
        TestUtils.assertEquals(helper, cooker.getItem(Cookers.OUTPUT).getCount(), 5, "test setup broken: baked breads");
        return cooker;
    }

    /** Breaking a furnace gives the collected experience, the cooker should do the same. */
    public static void dropsExperience(GameTestHelper helper) {
        cookBread(helper);
        helper.destroyBlock(POS);
        KnownIssues.run(helper, "KI-6: the experience is lost when the cooker is broken", Platforms.ALL, () ->
                TestUtils.assertEquals(helper, helper.getEntities(EntityTypes.EXPERIENCE_ORB).stream().mapToInt(ExperienceOrb::getValue).sum(), 5, "experience of 5 breads"));
    }

    /** The collected experience must survive leaving the world (like in vanilla furnaces). */
    public static void experienceIsSaved(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = cookBread(helper);
        var registries = helper.getLevel().registryAccess();
        var saved = cooker.saveWithoutMetadata(registries);
        SolarCookerBlockEntity loaded = Cookers.placeBelowShiningBlock(helper, POS);
        loaded.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, registries, saved));
        TestUtils.assertEquals(helper, loaded.getItem(Cookers.OUTPUT).getCount(), 5, "test setup broken: breads after loading");
        KnownIssues.run(helper, "KI-7: the experience is lost when the world is closed", Platforms.ALL, () ->
                TestUtils.assertEquals(helper, loaded.getRecipesToAwardAndPopExperience(helper.getLevel(), Vec3.atCenterOf(helper.absolutePos(POS))).size(), 1, "number of used recipes after loading"));
    }

    private static SolarCookerBlockEntity placeNamed(GameTestHelper helper) {
        helper.setBlock(POS, Blocks.AIR);
        ItemStack stack = new ItemStack(Constants.SOLAR_COOKER_ITEM.get());
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("Test"));
        ServerPlayer player = TestUtils.player(helper, GameType.SURVIVAL, stack);
        helper.placeAt(player, player.getMainHandItem(), POS.below(), Direction.UP);
        return helper.getBlockEntity(POS, SolarCookerBlockEntity.class);
    }

    public static void namedCooker(GameTestHelper helper) {
        TestUtils.assertEquals(helper, placeNamed(helper).getDisplayName(), Component.literal("Test"), "title of the renamed cooker");
        TestUtils.assertEquals(helper, Cookers.place(helper, POS).getDisplayName(), Component.translatable("block.solarcooker.solar_cooker"), "title");
        helper.succeed();
    }

    public static void namedCookerDropsWithName(GameTestHelper helper) {
        placeNamed(helper);
        ItemStack drop = drops(helper, helper.getBlockState(POS)).getFirst();
        KnownIssues.run(helper, "KI-8: a renamed cooker loses its name when it is broken", Platforms.ALL, () ->
                TestUtils.assertEquals(helper, drop.get(DataComponents.CUSTOM_NAME), Component.literal("Test"), "name of the drop"));
    }

    private static int explosionDrops(GameTestHelper helper, Block block) {
        LootParams.Builder params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(POS)))
                .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
                .withParameter(LootContextParams.EXPLOSION_RADIUS, 1000000F);
        return block.defaultBlockState().getDrops(params).size();
    }

    /** The drops can be destroyed by the explosion (condition survives_explosion): with a huge radius they practically never survive. */
    public static void dropsCanBeDestroyedByExplosions(GameTestHelper helper) {
        TestUtils.assertEquals(helper, explosionDrops(helper, Blocks.FURNACE), 0, "test setup broken: drops of an exploded vanilla furnace");
        for (Block block : List.of(Constants.SOLAR_COOKER_BLOCK.get(), Constants.SHINING_DIAMOND_BLOCK_BLOCK.get())) {
            KnownIssues.check(helper, "KI-9: the blocks always survive explosions as item", Platforms.ALL, () ->
                    TestUtils.assertEquals(helper, explosionDrops(helper, block), 0, "drops of an exploded " + block));
        }
        helper.succeed();
    }

    /** The signal is calculated from the fill level of all four slots. */
    public static void comparatorSignal(GameTestHelper helper) {
        ItemStack full = new ItemStack(Items.COD, 64);
        // 1 + 14 * full slots / 4, rounded down
        Map.of(0, 0, 1, 4, 2, 8).forEach((slots, signal) -> {
            SolarCookerBlockEntity cooker = Cookers.place(helper, POS);
            for (int slot = 0; slot < slots; slot++) {
                cooker.setItem(slot, full.copy());
            }
            BlockState state = helper.getBlockState(POS);
            helper.assertTrue(state.hasAnalogOutputSignal(), "no comparator signal");
            TestUtils.assertEquals(helper, state.getAnalogOutputSignal(helper.getLevel(), helper.absolutePos(POS), Direction.NORTH), signal, "signal with " + slots + " full slots");
        });
        helper.succeed();
    }

    /** Container methods that commands and other mods use. */
    public static void clearContent(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.place(helper, POS);
        helper.assertTrue(cooker.isEmpty(), "a new cooker is not empty");
        ItemStack tooMuch = new ItemStack(Items.COD, 120);
        cooker.setItem(Cookers.INPUT, tooMuch);
        TestUtils.assertEquals(helper, cooker.getItem(Cookers.INPUT).getCount(), cooker.getMaxStackSize(), "limited stack");
        cooker.setItem(Cookers.INPUT, new ItemStack(Items.COD, 64));
        helper.assertFalse(cooker.isEmpty(), "a filled cooker is empty");
        TestUtils.assertEquals(helper, cooker.removeItem(Cookers.INPUT, 10).getCount(), 10, "removed items");
        TestUtils.assertEquals(helper, cooker.removeItemNoUpdate(Cookers.INPUT).getCount(), 54, "removed rest");
        cooker.setItem(Cookers.REFLECTOR_LEFT, Cookers.reflector());
        cooker.clearContent();
        helper.assertTrue(cooker.isEmpty(), "the cleared cooker is not empty");
        helper.succeed();
    }

}
