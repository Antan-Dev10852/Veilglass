package antan.veilglass;

import antan.veilglass.config.Configs;
import antan.veilglass.platform.Platform;
import net.minecraft.resources.ResourceLocation;

public final class Veilglass {
    public static final String MOD_ID = "veilglass";

    private Veilglass() {
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void init(Platform platform) {
        Platform.set(platform);
        Configs.load(platform.configDir());
    }
}
