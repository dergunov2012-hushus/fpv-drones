
package com.fpv.drones.init;
import com.fpv.drones.FPVDronesMod;
import com.fpv.drones.item.ItemBattery;
import com.fpv.drones.item.ItemDrone;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.IForgeRegistryEntry;
@Mod.EventBusSubscriber(modid=FPVDronesMod.MODID)
public class ModRecipes {
    @SubscribeEvent public static void reg(RegistryEvent.Register<IRecipe> e){
        IForgeRegistry<IRecipe> r=e.getRegistry();
        Charge c=new Charge();
        c.setRegistryName(new ResourceLocation(FPVDronesMod.MODID,"charge_drone"));
        r.register(c);
    }
    public static class Charge extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {
        int droneSlot=-1,batSlot=-1;
        @Override public boolean matches(InventoryCrafting inv,World w){
            droneSlot=-1;batSlot=-1;int n=0;
            for(int i=0;i<inv.getSizeInventory();i++){
                ItemStack s=inv.getStackInSlot(i);
                if(s.isEmpty())continue;
                n++;
                if(s.getItem()==ModItems.DRONE)droneSlot=i;
                else if(s.getItem()==ModItems.BATTERY)batSlot=i;
                else return false;
            }
            return n==2&&droneSlot>=0&&batSlot>=0;
        }
        @Override public ItemStack getCraftingResult(InventoryCrafting inv){
            ItemStack d=inv.getStackInSlot(droneSlot).copy();
            ItemStack b=inv.getStackInSlot(batSlot);
            int space=1000-ItemDrone.charge(d);
            int take=Math.min(space,ItemBattery.getCharge(b));
            net.minecraft.nbt.NBTTagCompound t=d.getTagCompound();
            if(t==null){t=new net.minecraft.nbt.NBTTagCompound();d.setTagCompound(t);}
            t.setInteger("Charge",ItemDrone.charge(d)+take);
            t.setBoolean("HasBattery",true);
            return d;
        }
        @Override public NonNullList<ItemStack> getRemainingItems(InventoryCrafting inv){
            NonNullList<ItemStack> rem=NonNullList.withSize(inv.getSizeInventory(),ItemStack.EMPTY);
            if(batSlot>=0){
                ItemStack b=inv.getStackInSlot(batSlot).copy();
                ItemStack d=inv.getStackInSlot(droneSlot);
                int space=1000-ItemDrone.charge(d);
                int take=Math.min(space,ItemBattery.getCharge(b));
                ItemBattery.setCharge(b,ItemBattery.getCharge(b)-take);
                rem.set(batSlot,b);
            }
            return rem;
        }
        @Override public boolean canFit(int w,int h){return w*h>=2;}
        @Override public ItemStack getRecipeOutput(){return new ItemStack(ModItems.DRONE);}
    }
}
