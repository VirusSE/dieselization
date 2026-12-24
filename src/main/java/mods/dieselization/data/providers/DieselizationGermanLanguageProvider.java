package mods.dieselization.data.providers;

import mods.dieselization.api.core.DieselizationConstants;
import mods.dieselization.block.DieselizationBlocks;
import mods.dieselization.item.DieselizationItems;
import mods.dieselization.world.entity.DieselizationEntities;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

/** German translations (de_de). Keep the keys in sync with {@link DieselizationEnglishLanguageProvider}. */
public class DieselizationGermanLanguageProvider extends LanguageProvider {

    public DieselizationGermanLanguageProvider(PackOutput output) {
        super(output, DieselizationConstants.MODID, "de_de");
    }

    @Override
    protected void addTranslations() {
        add("creativetab.dieselization.items", "Railcraft - Dieselization Gegenstände");

        addItem(DieselizationItems.DIESEL_LOCOMOTIVE, "Diesellokomotive");
        addItem(DieselizationItems.DIESEL_SHUNTER_LOCOMOTIVE, "Diesel-Rangierlokomotive");
        addItem(DieselizationItems.STEAM_POWERED_LOCOMOTIVE, "Dampflokomotive mit variabler Leistung");
        addItem(DieselizationItems.STEAM_TENDER, "Dampflok-Tender");
        addItem(DieselizationItems.FUEL_FILTER, "Kraftstofffilter");
        addItem(DieselizationItems.LOCOMOTIVE_WRENCH, "Lokomotiv-Schraubenschlüssel");
        addItem(DieselizationItems.HOTBULB_ENGINE, "Glühkopfmotor");

        addBlock(DieselizationBlocks.BOILING_CAULDRON, "Kochender Kessel");

        // Entity names are also used as menu titles.
        addEntityType(DieselizationEntities.DIESEL_LOCOMOTIVE, "Diesellokomotive");
        addEntityType(DieselizationEntities.DIESEL_SHUNTER_LOCOMOTIVE, "Diesel-Rangierlokomotive");
        addEntityType(DieselizationEntities.STEAM_POWERED_LOCOMOTIVE, "Dampflokomotive mit variabler Leistung");
        addEntityType(DieselizationEntities.STEAM_TENDER, "Dampflok-Tender");
    }
}
