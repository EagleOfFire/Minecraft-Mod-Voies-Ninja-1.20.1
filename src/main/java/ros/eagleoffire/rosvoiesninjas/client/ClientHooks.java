package ros.eagleoffire.rosvoiesninjas.client;

import net.minecraft.client.Minecraft;
import ros.eagleoffire.rosvoiesninjas.screen.*;

public class ClientHooks {
    public static void openVoiesNinjas() {
        Minecraft.getInstance().setScreen(new VoiesNinjasScreen());
    }

    public static void openFuinjutsu() {
        Minecraft.getInstance().setScreen(new FuinjutsuScreen());
    }

    public static void openDrawing(int sceauId) {
        Minecraft.getInstance().setScreen(new DrawSceauScreen(sceauId));
    }
}
