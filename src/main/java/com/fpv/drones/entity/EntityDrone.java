
package com.fpv.drones.entity;
import com.fpv.drones.FPVDronesMod;
import com.fpv.drones.init.ModItems;
import com.fpv.drones.item.ItemBattery;
import com.fpv.drones.item.ItemDrone;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
public class EntityDrone extends Entity {
    public static final DataParameter<Float> QW=EntityDataManager.createKey(EntityDrone.class,DataSerializers.FLOAT);
    public static final DataParameter<Float> QX=EntityDataManager.createKey(EntityDrone.class,DataSerializers.FLOAT);
    public static final DataParameter<Float> QY=EntityDataManager.createKey(EntityDrone.class,DataSerializers.FLOAT);
    public static final DataParameter<Float> QZ=EntityDataManager.createKey(EntityDrone.class,DataSerializers.FLOAT);
    public static final DataParameter<Float> THR=EntityDataManager.createKey(EntityDrone.class,DataSerializers.FLOAT);
    public static final DataParameter<Boolean> MODE=EntityDataManager.createKey(EntityDrone.class,DataSerializers.BOOLEAN);
    public static final DataParameter<Boolean> HASB=EntityDataManager.createKey(EntityDrone.class,DataSerializers.BOOLEAN);
    public static final DataParameter<Integer> CHG=EntityDataManager.createKey(EntityDrone.class,DataSerializers.VARINT);
    // настройки полёта (можно крутить)
    public static final float GRAV=0.045F,THRUST=0.10F,DRAG=0.985F,CRASH=0.55F;
    public static final float RATE_PR=20F,RATE_YAW=12F,ANGLE_MAX=35F;
    public float[] q={1,0,0,0};
    public float throttle=0,yawAngle=0;
    public boolean acro=true;
    double sx,sy,sz,svx,svy,svz; boolean local=false;
    int drain=0;
    public EntityDrone(World w){super(w);setSize(0.9F,0.35F);}
    @Override protected void entityInit(){
        dataManager.register(QW,1f);dataManager.register(QX,0f);dataManager.register(QY,0f);dataManager.register(QZ,0f);
        dataManager.register(THR,0f);dataManager.register(MODE,true);dataManager.register(HASB,false);dataManager.register(CHG,0);
    }
    public float[] quat(){return new float[]{dataManager.get(QW),dataManager.get(QX),dataManager.get(QY),dataManager.get(QZ)};}
    public boolean hasBat(){return dataManager.get(HASB);}
    public int charge(){return dataManager.get(CHG);}
    public boolean acro(){return dataManager.get(MODE);}
    public float thr(){return dataManager.get(THR);}
    // ---- математика кватернионов ----
    public static float[] mul(float[] a,float[] b){
        return new float[]{a[0]*b[0]-a[1]*b[1]-a[2]*b[2]-a[3]*b[3],
            a[0]*b[1]+a[1]*b[0]+a[2]*b[3]-a[3]*b[2],
            a[0]*b[2]-a[1]*b[3]+a[2]*b[0]+a[3]*b[1],
            a[0]*b[3]+a[1]*b[2]-a[2]*b[1]+a[3]*b[0]};
    }
    public static float[] axis(float[] ax,float deg){
        double r=Math.toRadians(deg)/2,s=Math.sin(r);
        return new float[]{(float)Math.cos(r),(float)(ax[0]*s),(float)(ax[1]*s),(float)(ax[2]*s)};
    }
    public static float[] rot(float[] q,float[] v){
        float[] p={0,v[0],v[1],v[2]};
        float[] c={q[0],-q[1],-q[2],-q[3]};
        float[] r=mul(mul(q,p),c);
        return new float[]{r[1],r[2],r[3]};
    }
    public static float[] norm(float[] q){
        float l=(float)Math.sqrt(q[0]*q[0]+q[1]*q[1]+q[2]*q[2]+q[3]*q[3]);
        if(l<1e-6)return new float[]{1,0,0,0};
        return new float[]{q[0]/l,q[1]/l,q[2]/l,q[3]/l};
    }
    public static float[] nlerp(float[] a,float[] b,float t){
        float d=a[0]*b[0]+a[1]*b[1]+a[2]*b[2]+a[3]*b[3];
        float s=d<0?-1:1;
        return norm(new float[]{a[0]+(b[0]*s-a[0])*t,a[1]+(b[1]*s-a[1])*t,a[2]+(b[2]*s-a[2])*t,a[3]+(b[3]*s-a[3])*t});
    }
    public static float[] euler(float yaw,float pitch,float roll){
        return mul(mul(axis(new float[]{0,1,0},yaw),axis(new float[]{1,0,0},pitch)),axis(new float[]{0,0,1},roll));
    }
    boolean collides(double dx,double dy,double dz){
        AxisAlignedBB bb=getEntityBoundingBox().offset(dx,dy,dz);
        return !world.getCollisionBoxes(this,bb).isEmpty();
    }
    // клиентская симуляция (пульт)
    public void clientSim(float inP,float inR,float inY,float gasUp,float gasDn){
        if(!local){sx=posX;sy=posY;sz=posZ;svx=motionX;svy=motionY;svz=motionZ;q=quat();local=true;}
        float[] R=rot(q,new float[]{1,0,0}),U=rot(q,new float[]{0,1,0}),Fw=rot(q,new float[]{0,0,1});
        if(acro){
            q=mul(q,axis(R,inP*RATE_PR));
            q=mul(q,axis(Fw,inR*RATE_PR));
            q=mul(q,axis(U,inY*RATE_YAW));
        }else{
            yawAngle+=inY*RATE_YAW;
            float[] des=euler(yawAngle,inP*ANGLE_MAX,inR*ANGLE_MAX);
            q=nlerp(q,des,0.25F);
        }
        q=norm(q);
        throttle=Math.max(0,Math.min(1,throttle+gasUp*0.02F-gasDn*0.03F));
        float th=(hasBat()&&charge()>0)?throttle*THRUST:0;
        float[] up=rot(q,new float[]{0,1,0});
        svx=svx*DRAG+up[0]*th; svy=svy*DRAG+up[1]*th-GRAV; svz=svz*DRAG+up[2]*th;
        boolean crash=false;
        if(collides(svx,svy,svz)){
            double sp=Math.sqrt(svx*svx+svy*svy+svz*svz);
            if(sp>CRASH)crash=true;
            if(!collides(svx,0,0))sz+=0; else svx=0;
            if(!collides(0,svy,0)){} else svy=0;
            if(!collides(0,0,svz)){} else svz=0;
        }
        sx+=svx;sy+=svy;sz+=svz;
        setPosition(sx,sy,sz);motionX=svx;motionY=svy;motionZ=svz;
        syncQuat();
        FPVDronesMod.NET.sendToServer(new com.fpv.drones.net.PacketDrone(sx,sy,sz,svx,svy,svz,q,throttle,acro,crash));
    }
    void syncQuat(){dataManager.set(QW,q[0]);dataManager.set(QX,q[1]);dataManager.set(QY,q[2]);dataManager.set(QZ,q[3]);dataManager.set(THR,throttle);dataManager.set(MODE,acro);}
    @Override public void onUpdate(){
        super.onUpdate();
        if(world.isRemote){
            if(!(getControllingPassenger() instanceof EntityPlayer)||!isBeingRidden()){/* ждём пульт */}
            return;
        }
        // сервер: разряд батареи
        if(hasBat()&&charge()>0&&thr()>0){drain++;if(drain>=5){drain=0;dataManager.set(CHG,charge()-1);}}
        if(!isBeingRidden()){
            motionY-=GRAV;motionX*=DRAG;motionY*=DRAG;motionZ*=DRAG;
            if(collides(motionX,motionY,motionZ)){
                double sp=Math.sqrt(motionX*motionX+motionY*motionY+motionZ*motionZ);
                if(sp>CRASH){drop();return;}
                motionX=0;motionY=0;motionZ=0;
            }
            setPosition(posX+motionX,posY+motionY,posZ+motionZ);
        }
    }
    void drop(){
        ItemStack s=new ItemStack(ModItems.DRONE);
        NBTTagCompound t=new NBTTagCompound();
        t.setInteger("Charge",charge());t.setBoolean("HasBattery",hasBat());
        s.setTagCompound(t);
        entityDropItem(s,0);
        setDead();
    }
    @Override public boolean processInitialInteract(EntityPlayer pl,EnumHand hand){
        if(world.isRemote)return true;
        ItemStack held=pl.getHeldItem(hand);
        if(pl.isSneaking()){drop();return true;}
        if(held.getItem()==ModItems.BATTERY){
            int add=ItemBattery.getCharge(held);
            dataManager.set(HASB,true);
            dataManager.set(CHG,Math.min(ItemBattery.CAPACITY,charge()+add));
            ItemBattery.setCharge(held,0);
            return true;
        }
        if(hasBat()&&!isBeingRidden()){pl.startRiding(this);return true;}
        return true;
    }
    @Override public boolean canBeCollidedWith(){return true;}
    @Override protected void readEntityFromNBT(NBTTagCompound t){
        dataManager.set(CHG,t.getInteger("Charge"));dataManager.set(HASB,t.getBoolean("HasBattery"));
    }
    @Override protected void writeEntityToNBT(NBTTagCompound t){
        t.setInteger("Charge",charge());t.setBoolean("HasBattery",hasBat());
    }
}
