
package com.fpv.drones.init;

import com.fpv.drones.FPVDronesMod;
import com.fpv.drones.item.ItemBase;
import com.fpv.drones.item.ItemBattery;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.registries.IForgeRegistry;

@Mod.EventBusSubscriber(modid = FPVDronesMod.MODID)
public class ModItems {
    public static final Item CHIP = new ItemBase("chip");
    public static final Item FRAME = new ItemBase("frame");
    public static final Item MOTOR = new ItemBase("motor");
    public static final Item CAMERA = new ItemBase("camera");
    public static final Item BATTERY = new ItemBattery();
    public static final Item DRONE = new ItemBase("drone");

    @SubscribeEvent
    public static void register(RegistryEvent.Register<Item> event) {
        IForgeRegistry<Item> r = event.getRegistry();
        r.registerAll(CHIP, FRAME, MOTOR, CAMERA, BATTERY, DRONE);
    }
}
