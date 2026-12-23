package mods.dieselization.data.providers;

import mods.dieselization.block.DieselizationBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import java.util.Set;

public class DieselizationBlockLootProvider extends BlockLootSubProvider {

    public DieselizationBlockLootProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        // The boiling cauldron drops a plain cauldron, like the vanilla water cauldron.
        this.dropOther(DieselizationBlocks.BOILING_CAULDRON.get(), Items.CAULDRON);
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return DieselizationBlocks.BLOCKS.getEntries().stream().<Block>map(holder -> holder.get())::iterator;
    }
}
