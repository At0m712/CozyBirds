package atom.cozybirds.entity.pigeon;

import atom.cozybirds.CozyBirds;
import net.minecraft.resources.ResourceLocation;

public enum PigeonVariant {
    CITY(0, "pigeon_city"),
    DARK(1, "pigeon_dark"),
    LIGHT(2, "pigeon_light");

    private final int id;
    private final String name;
    private final ResourceLocation texture;

    PigeonVariant(int id, String name) {
        this.id = id;
        this.name = name;
        this.texture = ResourceLocation.fromNamespaceAndPath(CozyBirds.MOD_ID, "textures/entity/pigeon/" + name + ".png");
    }

    public int getId() {
        return id;
    }

    public ResourceLocation getTexture() {
        return texture;
    }

    public static PigeonVariant byId(int id) {
        for (PigeonVariant v : values()) {
            if (v.id == id) return v;
        }
        return CITY;
    }
}
