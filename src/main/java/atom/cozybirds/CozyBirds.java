package atom.cozybirds;

import atom.cozybirds.registry.ModEntities;
import atom.cozybirds.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CozyBirds implements ModInitializer {
	public static final String MOD_ID = "cozybirds";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing CozyBirds Mod (1.21.1 Fabric)!");
		ModItems.init();
		ModEntities.init();
		atom.cozybirds.entity.spawner.BirdWorldSpawner.init();
		atom.cozybirds.command.ModCommands.init();
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
