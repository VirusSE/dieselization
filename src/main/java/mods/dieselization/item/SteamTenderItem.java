package mods.dieselization.item;

import mods.railcraft.api.item.MinecartFactory;
import mods.railcraft.world.item.LocomotiveItem;

/**
 * Item of the steam tender. Extends {@link LocomotiveItem} so that Railcraft's locomotive painting recipe,
 * the color tooltip and the color data component work for the tender as well.
 */
public class SteamTenderItem extends LocomotiveItem {

    public SteamTenderItem(MinecartFactory minecartFactory, Properties properties) {
        super(minecartFactory, properties);
    }
}
