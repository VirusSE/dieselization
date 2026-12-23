package mods.dieselization.data.providers;

import mods.dieselization.api.core.DieselizationConstants;
import mods.dieselization.block.DieselizationBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class DieselizationBlockTagsProvider extends BlockTagsProvider {

    public DieselizationBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                                          @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookup, DieselizationConstants.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.tag(BlockTags.CAULDRONS).add(DieselizationBlocks.BOILING_CAULDRON.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(DieselizationBlocks.BOILING_CAULDRON.get());
    }
}
