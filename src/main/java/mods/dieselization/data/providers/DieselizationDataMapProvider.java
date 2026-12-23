package mods.dieselization.data.providers;

import mods.dieselization.block.cauldron.CauldronHeatSource;
import mods.dieselization.data.maps.DieselizationDataMaps;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.DataMapProvider;

import java.util.concurrent.CompletableFuture;

public class DieselizationDataMapProvider extends DataMapProvider {

    public DieselizationDataMapProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup);
    }

    @Override
    protected void gather() {
        var heat = this.builder(DieselizationDataMaps.CAULDRON_HEAT_SOURCES);
        source(heat, "campfire", 1.0);
        source(heat, "soul_campfire", 1.0);
        source(heat, "fire", 1.5);
        source(heat, "soul_fire", 1.5);
        source(heat, "lava", 2.0);
        source(heat, "magma_block", 0.75);
        source(heat, "furnace", 1.0);
        source(heat, "blast_furnace", 1.0);
        source(heat, "smoker", 1.0);
    }

    private static void source(Builder<CauldronHeatSource, net.minecraft.world.level.block.Block> builder,
                               String block, double speed) {
        builder.add(ResourceLocation.withDefaultNamespace(block), new CauldronHeatSource(speed), false);
    }
}
