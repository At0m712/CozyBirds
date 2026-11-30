package atom.cozybirds.client.renderer;

import atom.cozybirds.client.model.PigeonModel;
import atom.cozybirds.entity.pigeon.PigeonEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class PigeonRenderer extends MobRenderer<PigeonEntity, PigeonModel> {

    public PigeonRenderer(EntityRendererProvider.Context context) {
        super(context, new PigeonModel(context.bakeLayer(PigeonModel.LAYER_LOCATION)), 0.22F);
    }

    @Override
    public ResourceLocation getTextureLocation(PigeonEntity entity) {
        return entity.getVariant().getTexture();
    }

    @Override
    public void render(PigeonEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        float irlScale = 0.18F;
        poseStack.scale(irlScale, irlScale, irlScale);

        float fp = entity.getFlightProgress(partialTick);
        if (fp > 0.01F) {
            poseStack.translate(0.0F, 1.20F, 0.0F);
            poseStack.mulPose(Axis.ZP.rotation(entity.getBank(partialTick) * fp));
            poseStack.mulPose(Axis.XP.rotation(entity.getPitchTilt(partialTick) * fp));
            poseStack.translate(0.0F, -1.20F, 0.0F);
        }

        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
        poseStack.popPose();
    }
}
