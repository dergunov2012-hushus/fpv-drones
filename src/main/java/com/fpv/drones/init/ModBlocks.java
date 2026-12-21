
package com.fpv.drones.init;
import com.fpv.drones.FPVDronesMod;
import com.fpv.drones.block.BlockBattery;
import com.fpv.drones.block.TileBattery;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
@Mod.EventBusSubscriber(modid=FPVDronesMod.MODID)
public class ModBlocks {
    public static final Block BATTERY_BLOCK=new BlockBattery();
    @SubscribeEvent public static void regBlock(RegistryEvent.Register<Block> e){
        e.getRegistry().register(BATTERY_BLOCK);
        GameRegistry.registerTileEntity(TileBattery.class,new net.minecraft.util.ResourceLocation(FPVDronesMod.MODID,"battery"));
    }
    @SubscribeEvent public static void regItem(RegistryEvent.Register<Item> e){
        e.getRegistry().register(new ItemBlock(BATTERY_BLOCK).setRegistryName(BATTERY_BLOCK.getRegistryName()));
    }
}
