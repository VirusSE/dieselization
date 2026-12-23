package mods.dieselization.block.cauldron;

import mods.dieselization.DieselizationConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.jetbrains.annotations.NotNull;

/**
 * A water cauldron that is heated from below. {@link #HEAT} counts up to {@link #MAX_HEAT} while a heat source
 * (see {@code cauldron_heat_sources} data map) is below the cauldron; at {@link #MAX_HEAT} the water boils.
 * Without a heat source the cauldron cools down and turns back into a vanilla water cauldron.
 */
public class BoilingCauldronBlock extends LayeredCauldronBlock {

    public static final int MAX_HEAT = 6;
    public static final IntegerProperty HEAT = IntegerProperty.create("heat", 0, MAX_HEAT);

    /** Banner patterns removed per cauldron level while boiling. */
    private static final int PATTERNS_PER_WASH = 2;

    public BoilingCauldronBlock() {
        super(Biome.Precipitation.NONE, createInteractions(),
                BlockBehaviour.Properties.ofFullCopy(Blocks.WATER_CAULDRON));
        this.registerDefaultState(this.defaultBlockState().setValue(HEAT, 0));
    }

    public static boolean isBoiling(BlockState state) {
        return state.getBlock() instanceof BoilingCauldronBlock && state.getValue(HEAT) >= MAX_HEAT;
    }

    @Override
    protected void createBlockStateDefinition(@NotNull StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HEAT);
    }

    // --- heating ---

    private static int ticksPerStage() {
        int boilTicks = DieselizationConfig.Server.CAULDRON_BOIL_SECONDS.get() * 20;
        return Math.max(1, boilTicks / MAX_HEAT);
    }

    @Override
    public void onPlace(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                        @NotNull BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide()) {
            level.scheduleTick(pos, this, ticksPerStage());
        }
    }

    @Override
    protected void neighborChanged(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                                   @NotNull Block block, @NotNull BlockPos fromPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, fromPos, movedByPiston);
        if (!level.isClientSide() && fromPos.equals(pos.below())) {
            level.scheduleTick(pos, this, 1);
        }
    }

    @Override
    protected void tick(@NotNull BlockState state, @NotNull ServerLevel level, @NotNull BlockPos pos,
                        @NotNull RandomSource random) {
        double speed = CauldronHeating.heatSpeed(level, pos.below());
        int heat = state.getValue(HEAT);
        int stage = ticksPerStage();

        if (speed > 0.0) {
            if (heat < MAX_HEAT) {
                level.setBlock(pos, state.setValue(HEAT, heat + 1), Block.UPDATE_CLIENTS);
                level.scheduleTick(pos, this, Math.max(1, (int) Math.round(stage / speed)));
            } else {
                level.scheduleTick(pos, this, 20); // keep checking that the heat source is still there
            }
            return;
        }

        if (heat > 0) {
            level.setBlock(pos, state.setValue(HEAT, heat - 1), Block.UPDATE_CLIENTS);
            level.scheduleTick(pos, this, Math.max(1, stage / 2));
        } else {
            level.setBlock(pos, Blocks.WATER_CAULDRON.defaultBlockState()
                    .setValue(LEVEL, state.getValue(LEVEL)), Block.UPDATE_ALL);
        }
    }

    // --- visuals ---

    @Override
    public void animateTick(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                            @NotNull RandomSource random) {
        if (!isBoiling(state)) {
            return;
        }
        double surface = pos.getY() + (6.0 + 3.0 * state.getValue(LEVEL)) / 16.0;
        for (int i = 0; i < 2; i++) {
            level.addParticle(ParticleTypes.BUBBLE_POP,
                    pos.getX() + 0.2 + random.nextDouble() * 0.6, surface,
                    pos.getZ() + 0.2 + random.nextDouble() * 0.6, 0.0, 0.02, 0.0);
        }
        if (random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.CLOUD,
                    pos.getX() + 0.3 + random.nextDouble() * 0.4, surface + 0.05,
                    pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0.0, 0.03, 0.0);
        }
        if (random.nextInt(6) == 0) {
            // Placeholder sound until a custom bubbling sound event exists.
            level.playLocalSound(pos.getX() + 0.5, surface, pos.getZ() + 0.5,
                    SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS,
                    0.5F, 0.9F + random.nextFloat() * 0.2F, false);
        }
    }

    // --- interactions: like water, but banners lose two patterns per cauldron level ---

    private static CauldronInteraction.InteractionMap createInteractions() {
        CauldronInteraction.InteractionMap map = CauldronInteraction.newInteractionMap("dieselization_boiling_water");
        map.map().putAll(CauldronInteraction.WATER.map());
        BuiltInRegistries.ITEM.stream()
                .filter(item -> item instanceof BannerItem)
                .forEach(banner -> map.map().put(banner, BOILING_BANNER));
        return map;
    }

    private static final CauldronInteraction BOILING_BANNER = (state, level, pos, player, hand, stack) -> {
        BannerPatternLayers layers = stack.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
        if (layers.layers().isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            BannerPatternLayers cleaned = layers;
            for (int i = 0; i < PATTERNS_PER_WASH && !cleaned.layers().isEmpty(); i++) {
                cleaned = cleaned.removeLast();
            }
            ItemStack result = stack.copyWithCount(1);
            result.set(DataComponents.BANNER_PATTERNS, cleaned);
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, result, false));
            player.awardStat(Stats.CLEAN_BANNER);
            LayeredCauldronBlock.lowerFillLevel(state, level, pos);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    };
}
