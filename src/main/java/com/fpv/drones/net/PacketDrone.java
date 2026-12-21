
package com.fpv.drones.net;
import com.fpv.drones.entity.EntityDrone;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
public class PacketDrone implements IMessage {
    double x,y,z,vx,vy,vz;float[] q;float thr;boolean acro,crash;
    public PacketDrone(){}
    public PacketDrone(double x,double y,double z,double vx,double vy,double vz,float[] q,float thr,boolean acro,boolean crash){
        this.x=x;this.y=y;this.z=z;this.vx=vx;this.vy=vy;this.vz=vz;this.q=q;this.thr=thr;this.acro=acro;this.crash=crash;
    }
    @Override public void toBytes(ByteBuf b){
        b.writeDouble(x);b.writeDouble(y);b.writeDouble(z);b.writeDouble(vx);b.writeDouble(vy);b.writeDouble(vz);
        for(float v:q)b.writeFloat(v);b.writeFloat(thr);b.writeBoolean(acro);b.writeBoolean(crash);
    }
    @Override public void fromBytes(ByteBuf b){
        x=b.readDouble();y=b.readDouble();z=b.readDouble();vx=b.readDouble();vy=b.readDouble();vz=b.readDouble();
        q=new float[]{b.readFloat(),b.readFloat(),b.readFloat(),b.readFloat()};thr=b.readFloat();acro=b.readBoolean();crash=b.readBoolean();
    }
    public static class Handler implements IMessageHandler<PacketDrone,IMessage>{
        @Override public IMessage onMessage(PacketDrone m,MessageContext ctx){
            EntityPlayerMP pl=ctx.getServerHandler().player;
            ((WorldServer)pl.world).addScheduledTask(()->{
                Entity e=pl.getRidingEntity();
                if(!(e instanceof EntityDrone))return;
                EntityDrone d=(EntityDrone)e;
                d.setPosition(m.x,m.y,m.z);d.motionX=m.vx;d.motionY=m.vy;d.motionZ=m.vz;
                d.q=m.q;d.throttle=m.thr;d.acro=m.acro;d.syncQuat();
                if(m.crash)d.drop();
            });
            return null;
        }
    }
}
