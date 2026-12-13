package ros.eagleoffire.rosvoiesninjas.sensoriel;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import org.jetbrains.annotations.Nullable;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;

import java.util.OptionalInt;

/** How a detected person appears in the chat: a bar code, or the name that the player gave to it. A click names it. */
public class Signature {
    private static final char[] BARS = {'│', '║', '▌', '▐', '█'};
    private static final int LENGTH = 10;
    /** Not a command: the client recognizes it and opens the screen that asks for the name, see ClientSensoriel. */
    private static final String CLICK = "/" + ROSVoiesNinjas.MODID + ":signature ";

    /** @param levelToName sensory level still needed to name it, 0 if the player can */
    public static Component toComponent(int signature, @Nullable String name, int levelToName) {
        String key = "sensoriel." + ROSVoiesNinjas.MODID + ".";
        Component hover = levelToName > 0
                ? Component.translatable(key + "name_level", levelToName) : Component.translatable(key + "name_click");
        return Component.literal(name == null ? barCode(signature) : name).withStyle(style -> {
            Style shown = style.withColor(name == null ? ChatFormatting.AQUA : ChatFormatting.GOLD)
                    .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hover));
            return levelToName > 0 ? shown : shown.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, CLICK + signature));
        });
    }

    /** The signature that a click on this style names, empty if it is something else. */
    public static OptionalInt clicked(@Nullable Style style) {
        ClickEvent click = style == null ? null : style.getClickEvent();
        return click != null && click.getValue().startsWith(CLICK)
                ? OptionalInt.of(Integer.parseInt(click.getValue().substring(CLICK.length()))) : OptionalInt.empty();
    }

    public static String barCode(int signature) {
        StringBuilder bars = new StringBuilder();
        long rest = Integer.toUnsignedLong(signature);
        for (int i = 0; i < LENGTH; i++) {
            bars.append(BARS[(int) (rest % BARS.length)]);
            rest /= BARS.length;
        }
        return bars.toString();
    }
}
