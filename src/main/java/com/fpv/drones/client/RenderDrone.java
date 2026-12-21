
package com.fpv.drones.client;
import com.fpv.drones.entity.EntityDrone;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
public class RenderDrone extends Render<EntityDrone> {
    static final ResourceLocation TEX=new ResourceLocation("fpvdrones","textures/entity/white.png");
    ModelBase model=new ModelBase(){};
    ModelRenderer arm1,arm2,m1,m2,m3,m4,p1,p2,p3,p4,bat,cam;
    public RenderDrone(RenderManager rm){
        super(rm);
        arm1=new ModelRenderer(model,0,0);arm1.addBox(-7,-1,-1,14,2,2);
        arm2=new ModelRenderer(model,0,0);arm2.addBox(-1,-1,-7,2,2,14);
        m1=new ModelRenderer(model,0,0);m1.addBox(-1,0,-1,2,2,2);
        m2=new ModelRenderer(model,0,0);m2.addBox(-1,0,-1,2,2,2);
        m3=new ModelRenderer(model,0,0);m3.addBox(-1,0,-1,2,2,2);
        m4=new ModelRenderer(model,0,0);m4.addBox(-1,0,-1,2,2,2);
        p1=new ModelRenderer(model,0,0);p1.addBox(-4,0,-0.5F,8,1,1);
        p2=new ModelRenderer(model,0,0);p2.addBox(-4,0,-0.5F,8,1,1);
        p3=new ModelRenderer(model,0,0);p3.addBox(-4,0,-0.5F,8,1,1);
        p4=new ModelRenderer(model,0,0);p4.addBox(-4,0,-0.5F,8,1,1);
        bat=new ModelRenderer(model,0,0);bat.addBox(-2,1,-3,4,3,6);
        cam=new ModelRenderer(model,0,0);cam.addBox(-1,0,4,2,2,2);
    }
    @Override protected ResourceLocation getEntityTexture(EntityDrone e){return TEX;}
    @Override public void doRender(EntityDrone e,double x,double y,double z,float yaw,float pt){
        GlStateManager.pushMatrix();
        GlStateManager.translate(x,y+0.2,z);
        float[] q=e.quat();
        float[] f=EntityDrone.rot(q,new float[]{0,0,1});
        float[] u=EntityDrone.rot(q,new float[]{0,1,0});
        float[] r=EntityDrone.rot(q,new float[]{1,0,0});
        float yw=(float)Math.toDegrees(Math.atan2(-f[0],f[2]));
        float pi=(float)Math.toDegrees(-Math.asin(Math.max(-1,Math.min(1,f[1]))));
        float ro=(float)Math.toDegrees(Math.atan2(r[1],u[1]));
        GlStateManager.rotate(180-yw,0,1,0);
        GlStateManager.rotate(pi,1,0,0);
        GlStateManager.rotate(ro,0,0,1);
        GlStateManager.disableTexture2D();
        GlStateManager.color(0.2F,0.2F,0.22F);
        arm1.render(0.0625F);arm2.render(0.0625F);
        GlStateManager.color(0.5F,0.5F,0.55F);
        float spin=(e.ticksExisted*20)*(0.2F+e.thr());
        m1.setRotationPoint(-6,1,-6);m2.setRotationPoint(6,1,-6);m3.setRotationPoint(-6,1,6);m4.setRotationPoint(6,1,6);
        m1.render(0.0625F);m2.render(0.0625F);m3.render(0.0625F);m4.render(0.0625F);
        GlStateManager.color(0.05F,0.05F,0.05F);
        p1.setRotationPoint(-6,3,-6);p2.setRotationPoint(6,3,-6);p3.setRotationPoint(-6,3,6);p4.setRotationPoint(6,3,6);
        p1.rotateAngleY=spin;p2.rotateAngleY=-spin;p3.rotateAngleY=-spin;p4.rotateAngleY=spin;
        p1.render(0.0625F);p2.render(0.0625F);p3.render(0.0625F);p4.render(0.0625F);
        GlStateManager.color(0.1F,0.35F,0.85F);bat.render(0.0625F);
        GlStateManager.color(0.05F,0.05F,0.05F);cam.render(0.0625F);
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }
}
