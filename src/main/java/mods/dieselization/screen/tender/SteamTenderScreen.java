package mods.dieselization.screen.tender;

import mods.dieselization.api.core.DieselizationConstants;
import mods.railcraft.client.gui.screen.inventory.RailcraftMenuScreen;
import mods.railcraft.client.gui.screen.inventory.widget.FluidGaugeRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class SteamTenderScreen extends RailcraftMenuScreen<SteamTenderMenu> {

    private static final ResourceLocation TEXTURE_LOCATION =
            DieselizationConstants.rl("textures/gui/container/steam_tender.png");

    public SteamTenderScreen(SteamTenderMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.registerWidgetRenderer(new FluidGaugeRenderer(menu.getWaterGauge()));
    }

    @Override
    public @NotNull ResourceLocation getWidgetsTexture() {
        return TEXTURE_LOCATION;
    }
}
