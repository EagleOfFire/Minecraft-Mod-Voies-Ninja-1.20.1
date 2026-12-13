package ros.eagleoffire.rosvoiesninjas.client;

import net.minecraft.client.Minecraft;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.networking.packet.UseTechniqueC2SPacket;
import ros.eagleoffire.rosvoiesninjas.screen.*;
import ros.eagleoffire.rosvoiesninjas.technique.Technique;

public class ClientHooks {
    public static void openVoiesNinjas() {
        Minecraft.getInstance().setScreen(new VoiesNinjasScreen());
    }

    public static void openFuinjutsu() {
        Minecraft.getInstance().setScreen(new FuinjutsuScreen());
    }

    public static void openTechniques() {
        Minecraft.getInstance().setScreen(new TechniquesScreen());
    }

    /** Uses a technique, or stops it. The server knows the rules. */
    public static void useTechnique(Technique technique) {
        ModMessages.sendToServer(new UseTechniqueC2SPacket(technique, Minecraft.getInstance().crosshairPickEntity));
    }

    public static void openDrawing(int sceauId) {
        Minecraft.getInstance().setScreen(new DrawSceauScreen(sceauId));
    }
}
