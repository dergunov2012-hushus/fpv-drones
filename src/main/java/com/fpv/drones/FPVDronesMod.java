
package com.fpv.drones;
import com.fpv.drones.init.ModItems;
import com.fpv.drones.net.PacketDrone;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
@Mod(modid=FPVDronesMod.MODID,name=FPVDronesMod.NAME,version=FPVDronesMod.VERSION,acceptedMinecraftVersions="[1.12.2]")
public class FPVDronesMod {
    public static final String MODID="fpvdrones",NAME="FPV Drones",VERSION="1.0";
    @Mod.Instance public static FPVDronesMod INSTANCE;
    public static SimpleNetworkWrapper NET;
    public static final CreativeTabs TAB=new CreativeTabs("fpvdrones"){
        @Override public ItemStack createIcon(){return new ItemStack(ModItems.DRONE);}
    };
    @Mod.EventHandler public void preInit(FMLPreInitializationEvent e){
        NET=NetworkRegistry.INSTANCE.newSimpleChannel(MODID);
        NET.registerMessage(PacketDrone.Handler.class,PacketDrone.class,0,Side.SERVER);
    }
}
