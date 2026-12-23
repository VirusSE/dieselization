package mods.dieselization.block.cauldron;

import mods.dieselization.block.DieselizationBlocks;
import mods.dieselization.data.maps.DieselizationDataMaps;
import mods.dieselization.DieselizationConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class CauldronHeating {

    private CauldronHeating() {
    }

    /** Heating speed of the block below a cauldron, 0 if it is no (active) heat source. */
    public static double heatSpeed(Level level, BlockPos belowPos) {
        BlockState state = level.getBlockState(belowPos);
        if (state.hasProperty(BlockStateProperties.LIT) && !state.getValue(BlockStateProperties.LIT)) {
            return 0.0;
        }
        CauldronHeatSource source = state.getBlockHolder().getData(DieselizationDataMaps.CAULDRON_HEAT_SOURCES);
        return source == null ? 0.0 : source.speed();
    }

    /**
     * Called from the cauldron mixin: converts a vanilla water cauldron into a heating cauldron when a heat
     * source is below it.
     */
    public static void tryStart(BlockState state, Level level, BlockPos pos) {
        if (level.isClientSide() || !state.is(Blocks.WATER_CAULDRON)) {
            return;
        }
        if (heatSpeed(level, pos.below()) <= 0.0) {
            return;
        }
        level.setBlockAndUpdate(pos, DieselizationBlocks.BOILING_CAULDRON.get().defaultBlockState()
                .setValue(LayeredCauldronBlock.LEVEL, state.getValue(LayeredCauldronBlock.LEVEL)));
    }

    /** Schedules the melting of a powder snow cauldron above a heat source (one timer per position). */
    public static void scheduleMelt(BlockState state, Level level, BlockPos pos) {
        if (level.isClientSide() || !state.is(Blocks.POWDER_SNOW_CAULDRON)) {
            return;
        }
        double speed = heatSpeed(level, pos.below());
        if (speed <= 0.0 || level.getBlockTicks().hasScheduledTick(pos, state.getBlock())) {
            return;
        }
        int ticks = (int) Math.max(1, Math.round(DieselizationConfig.Server.CAULDRON_MELT_SECONDS.get() * 20 / speed));
        level.scheduleTick(pos, state.getBlock(), ticks);
    }

    /** Scheduled tick of a powder snow cauldron: melts it to water if the heat source is still active. */
    public static void tryMelt(BlockState state, ServerLevel level, BlockPos pos) {
        if (!state.is(Blocks.POWDER_SNOW_CAULDRON) || heatSpeed(level, pos.below()) <= 0.0) {
            return;
        }
        level.setBlockAndUpdate(pos, Blocks.WATER_CAULDRON.defaultBlockState()
                .setValue(LayeredCauldronBlock.LEVEL, state.getValue(LayeredCauldronBlock.LEVEL)));
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(level.getBlockState(pos)));
        level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                6, 0.25, 0.1, 0.25, 0.01);
    }
}
