
package com.fpv.drones.client;

import com.fpv.drones.FPVDronesMod;
import com.fpv.drones.init.ModItems;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(value = Side.CLIENT, modid = FPVDronesMod.MODID)
public class ClientModels {
    @SubscribeEvent
    public static void onModels(ModelRegistryEvent event) {
        reg(ModItems.CHIP);
        reg(ModItems.FRAME);
        reg(ModItems.MOTOR);
        reg(ModItems.CAMERA);
        reg(ModItems.DRONE);
        Item b = ModItems.BATTERY;
        final ModelResourceLocation loc =
            new ModelResourceLocation(b.getRegistryName(), "inventory");
        ModelBakery.registerItemVariants(b, loc);
        ModelLoader.setCustomMeshDefinition(b, stack -> loc);
    }

    private static void reg(Item item) {
        ModelLoader.setCustomModelResourceLocation(item, 0,
            new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }
}
