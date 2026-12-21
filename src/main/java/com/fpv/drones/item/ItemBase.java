
package com.fpv.drones.item;

import com.fpv.drones.FPVDronesMod;
import net.minecraft.item.Item;

public class ItemBase extends Item {
    public ItemBase(String name) {
        setRegistryName(FPVDronesMod.MODID, name);
        setUnlocalizedName(FPVDronesMod.MODID + "." + name);
        setCreativeTab(FPVDronesMod.TAB);
    }
}
