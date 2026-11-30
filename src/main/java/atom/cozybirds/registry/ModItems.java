package atom.cozybirds.registry;

import atom.cozybirds.CozyBirds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CozyBirds.MOD_ID);

    public static final DeferredItem<Item> PIGEON_FEATHER = ITEMS.register("pigeon_feather", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> MAGPIE_FEATHER = ITEMS.register("magpie_feather", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> FALCON_FEATHER = ITEMS.register("falcon_feather", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> FLAMINGO_FEATHER = ITEMS.register("flamingo_feather", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> GOLDEN_EAGLE_FEATHER = ITEMS.register("golden_eagle_feather", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> PIGEON_SPAWN_EGG = ITEMS.register("pigeon_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.PIGEON, 0x70747a, 0x484b50, new Item.Properties()));
    public static final DeferredItem<Item> MAGPIE_SPAWN_EGG = ITEMS.register("magpie_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.MAGPIE, 0x1f232b, 0x3d4858, new Item.Properties()));

    private static final ResourceLocation SPAWN_EGGS_TAB_ID = ResourceLocation.fromNamespaceAndPath("minecraft", "spawn_eggs");

    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(PIGEON_FEATHER.get());
            event.accept(MAGPIE_FEATHER.get());
        } else if (event.getTabKey().location().equals(SPAWN_EGGS_TAB_ID)) {
            event.accept(PIGEON_SPAWN_EGG.get());
            event.accept(MAGPIE_SPAWN_EGG.get());
        }
    }
}
