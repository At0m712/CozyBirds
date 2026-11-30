package atom.cozybirds;

import atom.cozybirds.command.ModCommands;
import atom.cozybirds.entity.spawner.BirdWorldSpawner;
import atom.cozybirds.registry.ModEntities;
import atom.cozybirds.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(CozyBirds.MOD_ID)
public class CozyBirds {
	public static final String MOD_ID = "cozybirds";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public CozyBirds(IEventBus modEventBus, ModContainer modContainer) {
		LOGGER.info("Initializing CozyBirds Mod (1.21.1 NeoForge)!");
		ModItems.ITEMS.register(modEventBus);
		ModEntities.ENTITY_TYPES.register(modEventBus);

		modEventBus.addListener(ModEntities::registerAttributes);
		modEventBus.addListener(ModEntities::registerSpawnPlacements);
		modEventBus.addListener(ModItems::addCreative);

		NeoForge.EVENT_BUS.addListener(BirdWorldSpawner::onLevelTick);
		NeoForge.EVENT_BUS.addListener(ModCommands::onRegisterCommands);
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
