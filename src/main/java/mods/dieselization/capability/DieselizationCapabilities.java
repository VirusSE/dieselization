package mods.dieselization.capability;

import mods.dieselization.world.entity.DieselizationEntities;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

public final class DieselizationCapabilities {

    private DieselizationCapabilities() {
    }

    public static void register(RegisterCapabilitiesEvent event) {
        var tender = DieselizationEntities.STEAM_TENDER.get();
        event.registerEntity(Capabilities.ItemHandler.ENTITY, tender, (entity, context) -> new InvWrapper(entity));
        event.registerEntity(Capabilities.ItemHandler.ENTITY_AUTOMATION, tender,
                (entity, context) -> new InvWrapper(entity));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, tender, (entity, context) -> entity.getWaterTank());
    }
}
