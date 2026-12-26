package antan.veilglass.client;

import antan.veilglass.net.MarkPayload;
import antan.veilglass.platform.Platform;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class ClientHooks {
    public static final KeyMapping MARK_KEY = new KeyMapping("key.veilglass.mark", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.veilglass");

    private ClientHooks() {
    }

    public static void tick() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            ClientState.reset();
            return;
        }
        boolean scoping = client.player.isScoping();
        ClientState.tick(scoping);
        while (MARK_KEY.consumeClick()) {
            if (scoping) {
                Platform.get().sendToServer(new MarkPayload());
            }
        }
    }
}
