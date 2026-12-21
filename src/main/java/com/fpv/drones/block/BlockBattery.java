
package com.fpv.drones.block;
import com.fpv.drones.FPVDronesMod;
import com.fpv.drones.item.ItemBattery;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
public class BlockBattery extends BlockContainer {
    public BlockBattery(){
        super(Material.IRON);
        setRegistryName(FPVDronesMod.MODID,"battery_block");
        setTranslationKey(FPVDronesMod.MODID+".battery_block");
        setCreativeTab(FPVDronesMod.TAB);
        setHardness(1.0F);
    }
    @Override public TileEntity createNewTileEntity(World w,int m){return new TileBattery();}
    @Override public void breakBlock(World w,BlockPos p,IBlockState s){
        TileEntity t=w.getTileEntity(p);
        if(t instanceof TileBattery){
            ItemStack st=new ItemStack(com.fpv.drones.init.ModItems.BATTERY);
            ItemBattery.setCharge(st,((TileBattery)t).charge);
            spawnAsEntity(w,p,st);
        }
        super.breakBlock(w,p,s);
    }
    @Override public void getDrops(NonNullList<ItemStack> d,IBlockAccess w,BlockPos p,IBlockState s,int f){d.clear();}
    @Override public boolean isFullCube(IBlockState s){return false;}
    @Override public boolean isOpaqueCube(IBlockState s){return false;}
}
