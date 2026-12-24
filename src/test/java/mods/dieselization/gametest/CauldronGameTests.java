package mods.dieselization.gametest;

import mods.dieselization.block.cauldron.BoilingCauldronBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Regression tests for the boiling cauldron (docs/decisions.md D17). */
@GameTestHolder("dieselization")
@PrefixGameTestTemplate(false)
public class CauldronGameTests {

    private static final String TEMPLATE = "empty";
    private static final BlockPos FIRE = new BlockPos(2, 1, 2);
    private static final BlockPos CAULDRON = new BlockPos(2, 2, 2);

    private static void build(GameTestHelper helper, BlockState cauldron) {
        helper.setBlock(FIRE, Blocks.CAMPFIRE.defaultBlockState());
        helper.setBlock(CAULDRON, cauldron);
    }

    private static BlockState waterCauldron() {
        return Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3);
    }

    @GameTest(template = TEMPLATE)
    public static void waterCauldronOverFireBecomesBoilingCauldron(GameTestHelper helper) {
        build(helper, waterCauldron());
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(helper.getBlockState(CAULDRON).getBlock() instanceof BoilingCauldronBlock,
                    "expected boiling_cauldron, got " + helper.getBlockState(CAULDRON));
            helper.succeed();
        });
    }

    /** Needs cauldronBoilSeconds (default 30 s = 600 ticks) plus margin. */
    @GameTest(template = TEMPLATE, timeoutTicks = 1500)
    public static void cauldronReachesBoilingState(GameTestHelper helper) {
        build(helper, waterCauldron());
        helper.succeedWhen(() -> helper.assertTrue(BoilingCauldronBlock.isBoiling(helper.getBlockState(CAULDRON)),
                "cauldron is not boiling yet: " + helper.getBlockState(CAULDRON)));
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 3000)
    public static void cauldronCoolsDownWithoutHeatSource(GameTestHelper helper) {
        build(helper, waterCauldron());
        helper.runAfterDelay(5, () -> helper.setBlock(FIRE, Blocks.AIR.defaultBlockState()));
        helper.succeedWhen(() -> helper.assertTrue(
                helper.getBlockState(CAULDRON).is(Blocks.WATER_CAULDRON),
                "cauldron must revert to water_cauldron, is " + helper.getBlockState(CAULDRON)));
    }

    /** Snow melts after cauldronMeltSeconds (default 30 s), then heats up. */
    @GameTest(template = TEMPLATE, timeoutTicks = 2500)
    public static void powderSnowCauldronMeltsAndBoils(GameTestHelper helper) {
        build(helper, Blocks.POWDER_SNOW_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
        helper.succeedWhen(() -> helper.assertTrue(BoilingCauldronBlock.isBoiling(helper.getBlockState(CAULDRON)),
                "snow cauldron has not melted and boiled yet: " + helper.getBlockState(CAULDRON)));
    }
}
