
package com.fpv.drones.client;
import com.fpv.drones.entity.EntityDrone;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;
@Mod.EventBusSubscriber(value=Side.CLIENT,modid="fpvdrones")
public class ClientEvents {
    public static final KeyBinding GAS_DN=new KeyBinding("fpv.gasdn",Keyboard.KEY_C,"fpv");
    public static final KeyBinding YAW_L=new KeyBinding("fpv.yawl",Keyboard.KEY_Z,"fpv");
    public static final KeyBinding YAW_R=new KeyBinding("fpv.yawr",Keyboard.KEY_X,"fpv");
    public static final KeyBinding MODE=new KeyBinding("fpv.mode",Keyboard.KEY_B,"fpv");
    public static final KeyBinding CAM=new KeyBinding("fpv.cam",Keyboard.KEY_V,"fpv");
    public static float ROLL_SIGN=1F,CAM_TILT=25F;
    public static boolean fpv=true;
    static EntityDrone riding(){
        Minecraft mc=Minecraft.getMinecraft();
        return mc.player!=null&&mc.player.getRidingEntity() instanceof EntityDrone?(EntityDrone)mc.player.getRidingEntity():null;
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        Minecraft mc=Minecraft.getMinecraft();
        EntityDrone d=riding();
        if(d==null){if(mc.getRenderViewEntity()!=mc.player)mc.setRenderViewEntity(mc.player);mc.gameSettings.thirdPersonView=0;return;}
        if(MODE.isPressed()){d.acro=!d.acro;d.getDataManager().set(EntityDrone.MODE,d.acro);}
        if(CAM.isPressed())fpv=!fpv;
        float inP=(mc.gameSettings.keyBindForward.isKeyDown()?1:0)-(mc.gameSettings.keyBindBack.isKeyDown()?1:0);
        float inR=(mc.gameSettings.keyBindRight.isKeyDown()?1:0)-(mc.gameSettings.keyBindLeft.isKeyDown()?1:0);
        float inY=(YAW_R.isKeyDown()?1:0)-(YAW_L.isKeyDown()?1:0);
        float up=mc.gameSettings.keyBindJump.isKeyDown()?1:0;
        float dn=GAS_DN.isKeyDown()?1:0;
        d.clientSim(inP,inR,inY,up,dn);
        if(fpv){mc.setRenderViewEntity(d);mc.gameSettings.thirdPersonView=0;}
        else{mc.setRenderViewEntity(mc.player);mc.gameSettings.thirdPersonView=1;}
    }
    @SubscribeEvent public static void camera(EntityViewRenderEvent.CameraSetup e){
        EntityDrone d=riding();
        if(d==null||!fpv)return;
        float[] q=d.quat();
        float[] f=EntityDrone.rot(q,new float[]{0,0,1});
        float[] u=EntityDrone.rot(q,new float[]{0,1,0});
        float[] r=EntityDrone.rot(q,new float[]{1,0,0});
        e.setYaw((float)Math.toDegrees(Math.atan2(-f[0],f[2])));
        e.setPitch((float)Math.toDegrees(-Math.asin(Math.max(-1,Math.min(1,f[1]))))-CAM_TILT);
        e.setRoll((float)Math.toDegrees(Math.atan2(r[1],u[1]))*ROLL_SIGN);
    }
    @SubscribeEvent public static void hud(RenderGameOverlayEvent.Post e){
        if(e.getType()!=RenderGameOverlayEvent.ElementType.ALL)return;
        EntityDrone d=riding();
        if(d==null)return;
        Minecraft mc=Minecraft.getMinecraft();
        mc.fontRenderer.drawStringWithShadow("GAS "+(int)(d.thr()*100)+"%",4,4,0xFFFFFF);
        mc.fontRenderer.drawStringWithShadow("BAT "+(d.charge()*100/1000)+"%",4,14,0x55FF55);
        mc.fontRenderer.drawStringWithShadow(d.acro()?"ACRO":"ANGLE",4,24,0xFFAA00);
        mc.fontRenderer.drawStringWithShadow(fpv?"FPV":"3RD",4,34,0x55FFFF);
    }
}
