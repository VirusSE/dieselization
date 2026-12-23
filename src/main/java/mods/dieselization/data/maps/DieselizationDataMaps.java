package mods.dieselization.data.maps;

import mods.dieselization.api.core.DieselizationConstants;
import mods.dieselization.block.cauldron.CauldronHeatSource;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

public final class DieselizationDataMaps {

    /** Blocks that heat a water cauldron above them: {@code data/<ns>/data_maps/block/cauldron_heat_sources.json}. */
    public static final DataMapType<Block, CauldronHeatSource> CAULDRON_HEAT_SOURCES = DataMapType
            .builder(DieselizationConstants.rl("cauldron_heat_sources"), Registries.BLOCK, CauldronHeatSource.CODEC)
            .build();

    private DieselizationDataMaps() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegisterDataMapTypesEvent.class,
                event -> event.register(CAULDRON_HEAT_SOURCES));
    }
}
