
package com.fpv.drones.block;
import com.fpv.drones.item.ItemBattery;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
public class TileBattery extends TileEntity implements ITickable {
    public int charge=0;
    @Override public void update(){
        if(world.isRemote) return;
        if(world.getBlockState(pos.down()).getBlock()==Blocks.REDSTONE_BLOCK){
            if(charge<ItemBattery.CAPACITY && world.getTotalWorldTime()%2==0){charge++; markDirty();}
        }
    }
    @Override public NBTTagCompound writeToNBT(NBTTagCompound t){super.writeToNBT(t);t.setInteger("Charge",charge);return t;}
    @Override public void readFromNBT(NBTTagCompound t){super.readFromNBT(t);charge=t.getInteger("Charge");}
}
