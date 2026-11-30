package atom.cozybirds.registry;

import atom.cozybirds.CozyBirds;
import atom.cozybirds.entity.magpie.MagpieEntity;
import atom.cozybirds.entity.pigeon.PigeonEntity;
import atom.cozybirds.entity.spawner.BirdSpawnConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, CozyBirds.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<PigeonEntity>> PIGEON = ENTITY_TYPES.register("pigeon",
            () -> EntityType.Builder.of(PigeonEntity::new, MobCategory.AMBIENT)
                    .sized(0.4F, 0.5F)
                    .clientTrackingRange(10)
                    .updateInterval(2)
                    .build("pigeon"));

    public static final DeferredHolder<EntityType<?>, EntityType<MagpieEntity>> MAGPIE = ENTITY_TYPES.register("magpie",
            () -> EntityType.Builder.of(MagpieEntity::new, MobCategory.AMBIENT)
                    .sized(0.35F, 0.35F)
                    .clientTrackingRange(10)
                    .updateInterval(2)
                    .build("magpie"));

    public static boolean checkBirdSpawnRules(
            EntityType<? extends Animal> type,
            LevelAccessor level,
            MobSpawnType reason,
            BlockPos pos,
            RandomSource random) {
        if (type == PIGEON.get() && !BirdSpawnConfig.PIGEON_SPAWN_ENABLED) return false;
        if (type == MAGPIE.get() && !BirdSpawnConfig.MAGPIE_SPAWN_ENABLED) return false;

        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);
        boolean validGround = !belowState.isAir() && belowState.getFluidState().isEmpty();
        return validGround && level.getRawBrightness(pos, 0) > 4;
    }

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(PIGEON.get(), PigeonEntity.createPigeonAttributes().build());
        event.put(MAGPIE.get(), MagpieEntity.createMagpieAttributes().build());
    }

    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(PIGEON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING,
                ModEntities::checkBirdSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(MAGPIE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING,
                ModEntities::checkBirdSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
