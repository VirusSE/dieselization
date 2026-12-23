package mods.dieselization.mixin;

import mods.dieselization.block.cauldron.CauldronHeating;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Starts the heating of vanilla water cauldrons. Vanilla neither overrides {@code onPlace}, {@code tick} nor
 * {@code neighborChanged} in {@link LayeredCauldronBlock}, so the overrides are added here; each calls its
 * super method first. The actual logic lives in {@link CauldronHeating}.
 */
@Mixin(LayeredCauldronBlock.class)
public abstract class LayeredCauldronBlockMixin extends AbstractCauldronBlock {

    protected LayeredCauldronBlockMixin(Properties properties, CauldronInteraction.InteractionMap interactions) {
        super(properties, interactions);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide() && state.is(net.minecraft.world.level.block.Blocks.WATER_CAULDRON)) {
            // Convert on the next tick, not while the block is still being placed.
            level.scheduleTick(pos, this, 1);
        } else {
            CauldronHeating.scheduleMelt(state, level, pos);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos,
                                   boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, fromPos, movedByPiston);
        if (fromPos.equals(pos.below())) {
            CauldronHeating.tryStart(state, level, pos);
            CauldronHeating.scheduleMelt(state, level, pos);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.tick(state, level, pos, random);
        BlockState current = level.getBlockState(pos);
        CauldronHeating.tryStart(current, level, pos);
        CauldronHeating.tryMelt(current, level, pos);
    }
}
