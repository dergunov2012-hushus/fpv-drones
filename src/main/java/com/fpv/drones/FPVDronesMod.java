
package com.fpv.drones;

import com.fpv.drones.init.ModItems;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Mod;

@Mod(modid = FPVDronesMod.MODID, name = FPVDronesMod.NAME,
     version = FPVDronesMod.VERSION, acceptedMinecraftVersions = "[1.12.2]")
public class FPVDronesMod {
    public static final String MODID = "fpvdrones";
    public static final String NAME = "FPV Drones";
    public static final String VERSION = "1.0";

    public static final CreativeTabs TAB = new CreativeTabs("fpvdrones") {
        @Override
        public ItemStack getTabIconItem() {
            return new ItemStack(ModItems.DRONE);
        }
    };
}
