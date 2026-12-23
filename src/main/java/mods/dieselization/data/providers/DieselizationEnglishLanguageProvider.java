package mods.dieselization.data.providers;

import mods.dieselization.api.core.DieselizationConstants;
import mods.dieselization.block.DieselizationBlocks;
import mods.dieselization.item.DieselizationItems;
import mods.dieselization.world.entity.DieselizationEntities;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class DieselizationEnglishLanguageProvider extends LanguageProvider {

    public DieselizationEnglishLanguageProvider(PackOutput output) {
        super(output, DieselizationConstants.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("creativetab.dieselization.items", "Railcraft - Dieselization Items");

        addItem(DieselizationItems.DIESEL_LOCOMOTIVE, "Diesel Locomotive");
        addItem(DieselizationItems.DIESEL_SHUNTER_LOCOMOTIVE, "Diesel Shunter Locomotive");
        addItem(DieselizationItems.STEAM_POWERED_LOCOMOTIVE, "Variable Powered Steam Locomotive");
        addItem(DieselizationItems.STEAM_TENDER, "Steam Locomotive Tender");
        addItem(DieselizationItems.FUEL_FILTER, "Fuel Filter");
        addItem(DieselizationItems.LOCOMOTIVE_WRENCH, "Locomotive Wrench");
        addItem(DieselizationItems.HOTBULB_ENGINE, "Hot-bulb Engine");

        addBlock(DieselizationBlocks.BOILING_CAULDRON, "Boiling Cauldron");

        // Entity names are also used as menu titles.
        addEntityType(DieselizationEntities.DIESEL_LOCOMOTIVE, "Diesel Locomotive");
        addEntityType(DieselizationEntities.DIESEL_SHUNTER_LOCOMOTIVE, "Diesel Shunter Locomotive");
        addEntityType(DieselizationEntities.STEAM_POWERED_LOCOMOTIVE, "Variable Powered Steam Locomotive");
        addEntityType(DieselizationEntities.STEAM_TENDER, "Steam Locomotive Tender");
    }
}
