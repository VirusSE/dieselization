package mods.dieselization.block;

import mods.dieselization.api.core.DieselizationConstants;
import mods.dieselization.block.cauldron.BoilingCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DieselizationBlocks {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(DieselizationConstants.MODID);

    /** Heated water cauldron; no item, created from vanilla water cauldrons by the cauldron mixin. */
    public static final DeferredBlock<BoilingCauldronBlock> BOILING_CAULDRON =
            BLOCKS.register("boiling_cauldron", BoilingCauldronBlock::new);

    private DieselizationBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
