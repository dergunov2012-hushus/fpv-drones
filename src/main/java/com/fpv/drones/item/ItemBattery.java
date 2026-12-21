
package com.fpv.drones.item;
import com.fpv.drones.FPVDronesMod;
import com.fpv.drones.block.TileBattery;
import com.fpv.drones.init.ModBlocks;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import java.util.List;
public class ItemBattery extends Item {
    public static final int CAPACITY=1000;
    public ItemBattery(){
        setRegistryName(FPVDronesMod.MODID,"battery");
        setTranslationKey(FPVDronesMod.MODID+".battery");
        setCreativeTab(FPVDronesMod.TAB);
        setMaxStackSize(1); setMaxDamage(CAPACITY); setNoRepair();
    }
    public static int getCharge(ItemStack s){return CAPACITY-s.getItemDamage();}
    public static void setCharge(ItemStack s,int c){s.setItemDamage(CAPACITY-Math.max(0,Math.min(CAPACITY,c)));}
    @Override public EnumActionResult onItemUse(EntityPlayer pl,World w,BlockPos p,EnumHand h,EnumFacing f,float x,float y,float z){
        if(w.isRemote) return EnumActionResult.SUCCESS;
        BlockPos place=p.offset(f);
        if(!w.isAirBlock(place)) return EnumActionResult.FAIL;
        w.setBlockState(place,ModBlocks.BATTERY_BLOCK.getDefaultState());
        TileEntity t=w.getTileEntity(place);
        if(t instanceof TileBattery){((TileBattery)t).charge=getCharge(pl.getHeldItem(h));}
        pl.getHeldItem(h).shrink(1);
        return EnumActionResult.SUCCESS;
    }
    @Override public void addInformation(ItemStack s,World w,List<String> t,ITooltipFlag f){t.add("Заряд: "+(getCharge(s)*100/CAPACITY)+"%");}
}
