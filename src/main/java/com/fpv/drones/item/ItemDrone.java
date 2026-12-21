
package com.fpv.drones.item;
import com.fpv.drones.FPVDronesMod;
import com.fpv.drones.entity.EntityDrone;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import java.util.List;
public class ItemDrone extends Item {
    public ItemDrone(){
        setRegistryName(FPVDronesMod.MODID,"drone");
        setTranslationKey(FPVDronesMod.MODID+".drone");
        setCreativeTab(FPVDronesMod.TAB); setMaxStackSize(1);
    }
    public static int charge(ItemStack s){NBTTagCompound t=s.getTagCompound();return t==null?0:t.getInteger("Charge");}
    public static boolean hasBat(ItemStack s){NBTTagCompound t=s.getTagCompound();return t!=null&&t.getBoolean("HasBattery");}
    @Override public EnumActionResult onItemUse(EntityPlayer pl,World w,BlockPos p,EnumHand h,EnumFacing f,float x,float y,float z){
        if(w.isRemote) return EnumActionResult.SUCCESS;
        ItemStack s=pl.getHeldItem(h);
        EntityDrone d=new EntityDrone(w);
        d.setPosition(p.getX()+0.5,p.getY()+1.0,p.getZ()+0.5);
        d.getDataManager().set(EntityDrone.CHG,charge(s));
        d.getDataManager().set(EntityDrone.HASB,hasBat(s));
        w.spawnEntity(d);
        s.shrink(1);
        return EnumActionResult.SUCCESS;
    }
    @Override public void addInformation(ItemStack s,World w,List<String> t,ITooltipFlag f){
        t.add(hasBat(s)?("Батарея: "+(charge(s)*100/1000)+"%"):"Нет батареи (ПКМ батареей по дрону)");
    }
}
