package fr.swe;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.client.renderer.texture.OverlayTexture;
import com.mojang.math.Axis;

public class TruckRenderer extends EntityRenderer<TruckEntity> {
    public TruckRenderer(EntityRendererProvider.Context context) { super(context); shadowRadius = 0.9f; }
    @Override public ResourceLocation getTextureLocation(TruckEntity entity) {
        return new ResourceLocation("minecraft", "textures/atlas/blocks.png");
    }
    private void part(PoseStack pose, MultiBufferSource buffer, int light, net.minecraft.world.level.block.Block block,
                      float x,float y,float z,float w,float h,float d) {
        pose.pushPose();
        pose.translate(x,y,z);
        pose.scale(w,h,d);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(block.defaultBlockState(),pose,buffer,light,OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
    @Override public void render(TruckEntity e,float yaw,float partial,PoseStack p,MultiBufferSource b,int light) {
        p.pushPose();
        p.mulPose(Axis.YP.rotationDegrees(-yaw));
        part(p,b,light,Blocks.GRAY_CONCRETE,-0.8f,0.35f,-1.5f,1.6f,0.25f,3);
        part(p,b,light,Blocks.GREEN_TERRACOTTA,-0.8f,0.6f,-1.5f,1.6f,1.1f,1.1f);
        part(p,b,light,Blocks.LIGHT_BLUE_STAINED_GLASS,-0.7f,1.1f,-1.52f,1.4f,0.45f,0.08f);
        part(p,b,light,Blocks.GREEN_TERRACOTTA,-0.8f,0.6f,-0.35f,1.6f,0.15f,1.85f);
        for(float x:new float[]{-0.8f,0.5f}) for(float z:new float[]{-1.15f,0.65f})
            part(p,b,light,Blocks.BLACK_CONCRETE,x,0,z,0.3f,0.6f,0.6f);
        p.popPose();
        super.render(e,yaw,partial,p,b,light);
    }
}
