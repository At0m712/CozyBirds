package atom.cozybirds.client.renderer;

import atom.cozybirds.CozyBirds;
import atom.cozybirds.client.model.MagpieModel;
import atom.cozybirds.entity.magpie.MagpieEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MagpieRenderer extends MobRenderer<MagpieEntity, MagpieModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(CozyBirds.MOD_ID, "textures/entity/magpie/magpie.png");

    public MagpieRenderer(EntityRendererProvider.Context context) {
        super(context, new MagpieModel(context.bakeLayer(MagpieModel.LAYER_LOCATION)), 0.20F);
    }

    @Override
    public ResourceLocation getTextureLocation(MagpieEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(MagpieEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        float irlScale = 0.26F;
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
