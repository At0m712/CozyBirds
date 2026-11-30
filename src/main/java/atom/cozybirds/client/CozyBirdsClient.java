package atom.cozybirds.client;

import atom.cozybirds.CozyBirds;
import atom.cozybirds.client.model.MagpieModel;
import atom.cozybirds.client.model.PigeonModel;
import atom.cozybirds.client.renderer.MagpieRenderer;
import atom.cozybirds.client.renderer.PigeonRenderer;
import atom.cozybirds.registry.ModEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = CozyBirds.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class CozyBirdsClient {
    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(PigeonModel.LAYER_LOCATION, PigeonModel::createBodyLayer);
        event.registerLayerDefinition(MagpieModel.LAYER_LOCATION, MagpieModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.PIGEON.get(), PigeonRenderer::new);
        event.registerEntityRenderer(ModEntities.MAGPIE.get(), MagpieRenderer::new);
    }
}
