package atom.cozybirds;

import atom.cozybirds.command.ModCommands;
import atom.cozybirds.entity.spawner.BirdWorldSpawner;
import atom.cozybirds.registry.ModEntities;
import atom.cozybirds.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(CozyBirds.MOD_ID)
public class CozyBirds {
	public static final String MOD_ID = "cozybirds";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public CozyBirds() {
		LOGGER.info("Initializing CozyBirds Mod (1.20.1 Forge)!");
		IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

		ModItems.ITEMS.register(modEventBus);
		ModEntities.ENTITY_TYPES.register(modEventBus);

		modEventBus.addListener(ModEntities::registerAttributes);
		modEventBus.addListener(ModEntities::registerSpawnPlacements);
		modEventBus.addListener(ModItems::addCreative);

		MinecraftForge.EVENT_BUS.addListener(BirdWorldSpawner::onLevelTick);
		MinecraftForge.EVENT_BUS.addListener(ModCommands::onRegisterCommands);
	}

	public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}
}
