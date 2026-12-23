package mods.dieselization.data.providers;

import mods.dieselization.api.core.DieselizationConstants;
import mods.dieselization.item.DieselizationItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredItem;

public class DieselizationItemModelProvider extends ItemModelProvider {

    public DieselizationItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, DieselizationConstants.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        // Locomotives and carts: layer0 = body (uncolored), layer1 = tintable part.
        layeredItem(DieselizationItems.DIESEL_LOCOMOTIVE);
        layeredItem(DieselizationItems.DIESEL_SHUNTER_LOCOMOTIVE);
        layeredItem(DieselizationItems.STEAM_TENDER);

        // TODO: enable once textures/item/fuel_filter.png exists again (datagen validates textures).
        // basicItem(DieselizationItems.FUEL_FILTER.get());
        basicItem(DieselizationItems.LOCOMOTIVE_WRENCH.get());
        basicItem(DieselizationItems.HOTBULB_ENGINE.get());
    }

    private ItemModelBuilder layeredItem(DeferredItem<? extends Item> item) {
        String name = item.getId().getPath();
        return withExistingParent(name, mcLoc("item/generated"))
                .texture("layer0", modLoc("item/" + name + "_layer0"))
                .texture("layer1", modLoc("item/" + name + "_layer1"));
    }
}
