
package com.fpv.drones.client;
import com.fpv.drones.FPVDronesMod;
import com.fpv.drones.entity.EntityDrone;
import com.fpv.drones.init.ModBlocks;
import com.fpv.drones.init.ModItems;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
@Mod.EventBusSubscriber(value=Side.CLIENT,modid=FPVDronesMod.MODID)
public class ClientModels {
    @SubscribeEvent public static void onModels(ModelRegistryEvent e){
        reg(ModItems.CHIP);reg(ModItems.FRAME);reg(ModItems.MOTOR);reg(ModItems.CAMERA);reg(ModItems.DRONE);
        Item b=ModItems.BATTERY;
        final ModelResourceLocation loc=new ModelResourceLocation(b.getRegistryName(),"inventory");
        ModelBakery.registerItemVariants(b,loc);
        ModelLoader.setCustomMeshDefinition(b,s->loc);
        ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(ModBlocks.BATTERY_BLOCK),0,new ModelResourceLocation(ModBlocks.BATTERY_BLOCK.getRegistryName(),"inventory"));
        RenderingRegistry.registerEntityRenderingHandler(EntityDrone.class,RenderDrone::new);
        ClientRegistry.registerKeyBinding(ClientEvents.GAS_DN);
        ClientRegistry.registerKeyBinding(ClientEvents.YAW_L);
        ClientRegistry.registerKeyBinding(ClientEvents.YAW_R);
        ClientRegistry.registerKeyBinding(ClientEvents.MODE);
        ClientRegistry.registerKeyBinding(ClientEvents.CAM);
    }
    private static void reg(Item i){ModelLoader.setCustomModelResourceLocation(i,0,new ModelResourceLocation(i.getRegistryName(),"inventory"));}
}
