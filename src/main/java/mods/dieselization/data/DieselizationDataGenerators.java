package mods.dieselization.data;

import mods.dieselization.api.core.DieselizationConstants;
import mods.dieselization.data.providers.DieselizationBlockLootProvider;
import mods.dieselization.data.providers.DieselizationBlockStateProvider;
import mods.dieselization.data.providers.DieselizationBlockTagsProvider;
import mods.dieselization.data.providers.DieselizationDataMapProvider;
import mods.dieselization.data.providers.DieselizationEnglishLanguageProvider;
import mods.dieselization.data.providers.DieselizationGermanLanguageProvider;
import mods.dieselization.data.providers.DieselizationItemModelProvider;
import mods.dieselization.data.providers.DieselizationRecipeProvider;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = DieselizationConstants.MODID)
public final class DieselizationDataGenerators {

    private DieselizationDataGenerators() {
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        var generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        var lookup = event.getLookupProvider();

        generator.addProvider(event.includeServer(), new DieselizationRecipeProvider(output, lookup));
        generator.addProvider(event.includeClient(),
                new DieselizationItemModelProvider(output, event.getExistingFileHelper()));
        generator.addProvider(event.includeClient(), new DieselizationEnglishLanguageProvider(output));
        generator.addProvider(event.includeClient(), new DieselizationGermanLanguageProvider(output));
        generator.addProvider(event.includeClient(),
                new DieselizationBlockStateProvider(output, event.getExistingFileHelper()));
        generator.addProvider(event.includeServer(), new DieselizationBlockTagsProvider(output, lookup,
                event.getExistingFileHelper()));
        generator.addProvider(event.includeServer(), new DieselizationDataMapProvider(output, lookup));
        generator.addProvider(event.includeServer(), new net.minecraft.data.loot.LootTableProvider(output, java.util.Set.of(),
                java.util.List.of(new net.minecraft.data.loot.LootTableProvider.SubProviderEntry(
                        DieselizationBlockLootProvider::new,
                        net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.BLOCK)), lookup));
    }
}
