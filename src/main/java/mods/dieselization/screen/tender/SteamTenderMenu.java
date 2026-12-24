package mods.dieselization.screen.tender;

import mods.dieselization.entity.SteamTenderMinecart;
import mods.dieselization.screen.DieselizationMenuTypes;
import mods.railcraft.gui.widget.FluidGaugeWidget;
import mods.railcraft.world.inventory.RailcraftMenu;
import mods.railcraft.world.inventory.slot.ItemFilterSlot;
import mods.railcraft.world.inventory.slot.OutputSlot;
import net.minecraft.world.entity.player.Inventory;

public class SteamTenderMenu extends RailcraftMenu {

    private static final int FUEL_COLUMNS = 4;

    private final FluidGaugeWidget waterGauge;

    public SteamTenderMenu(int id, Inventory inventory, SteamTenderMinecart tender) {
        super(DieselizationMenuTypes.STEAM_TENDER.get(), id, inventory.player, tender::stillValid);

        this.waterGauge = new FluidGaugeWidget(tender.getWaterTank(), 97, 19, 176, 0, 16, 47);
        this.addWidget(this.waterGauge);

        for (int slot = 0; slot < SteamTenderMinecart.FUEL_SLOTS; slot++) {
            int column = slot % FUEL_COLUMNS;
            int row = slot / FUEL_COLUMNS;
            this.addSlot(new ItemFilterSlot(stack -> tender.canPlaceItem(0, stack), tender, slot,
                    8 + column * 18, 18 + row * 18));
        }

        // bucket column: input, processing, output
        this.addSlot(new ItemFilterSlot(SteamTenderMinecart::isWaterContainer, tender.getLiquidInv(),
                SteamTenderMinecart.SLOT_INPUT, 140, 18));
        this.addSlot(new OutputSlot(tender.getLiquidInv(), SteamTenderMinecart.SLOT_PROCESSING, 140, 36));
        this.addSlot(new OutputSlot(tender.getLiquidInv(), SteamTenderMinecart.SLOT_OUTPUT, 140, 54));

        this.addInventorySlots(inventory);
    }

    public FluidGaugeWidget getWaterGauge() {
        return this.waterGauge;
    }
}
