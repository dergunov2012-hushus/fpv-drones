
package com.fpv.drones.item;

import com.fpv.drones.FPVDronesMod;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import java.util.List;

public class ItemBattery extends Item {
    public static final int CAPACITY = 1000;

    public ItemBattery() {
        setRegistryName(FPVDronesMod.MODID, "battery");
        setUnlocalizedName(FPVDronesMod.MODID + ".battery");
        setCreativeTab(FPVDronesMod.TAB);
        setMaxStackSize(1);
        setMaxDamage(CAPACITY);
        setNoRepair();
    }

    public static int getCharge(ItemStack stack) {
        return CAPACITY - stack.getItemDamage();
    }

    public static void setCharge(ItemStack stack, int charge) {
        int c = Math.max(0, Math.min(CAPACITY, charge));
        stack.setItemDamage(CAPACITY - c);
    }

    @Override
    public void addInformation(ItemStack stack, World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add("Заряд: " + (getCharge(stack) * 100 / CAPACITY) + "%");
    }
}
