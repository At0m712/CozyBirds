package atom.cozybirds.registry;

import atom.cozybirds.CozyBirds;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

import java.util.function.Function;

public class ModItems {
    public static final Item PIGEON_FEATHER = registerItem("pigeon_feather", Item::new);
    public static final Item MAGPIE_FEATHER = registerItem("magpie_feather", Item::new);
    public static final Item FALCON_FEATHER = registerItem("falcon_feather", Item::new);
    public static final Item FLAMINGO_FEATHER = registerItem("flamingo_feather", Item::new);
    public static final Item GOLDEN_EAGLE_FEATHER = registerItem("golden_eagle_feather", Item::new);

    public static final Item PIGEON_SPAWN_EGG = registerItem("pigeon_spawn_egg",
            properties -> new SpawnEggItem(ModEntities.PIGEON, 0x70747a, 0x484b50, properties));
    public static final Item MAGPIE_SPAWN_EGG = registerItem("magpie_spawn_egg",
            properties -> new SpawnEggItem(ModEntities.MAGPIE, 0x1f232b, 0x3d4858, properties));

    public static final ResourceKey<CreativeModeTab> SPAWN_EGGS_KEY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath("minecraft", "spawn_eggs"));

    public static <T extends Item> T registerItem(String name, Function<Item.Properties, T> factory) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(CozyBirds.MOD_ID, name);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
        T item = factory.apply(new Item.Properties());
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void init() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(output -> {
            output.accept(PIGEON_FEATHER);
            output.accept(MAGPIE_FEATHER);
        });

        ItemGroupEvents.modifyEntriesEvent(SPAWN_EGGS_KEY).register(output -> {
            output.accept(PIGEON_SPAWN_EGG);
            output.accept(MAGPIE_SPAWN_EGG);
        });
    }
}
