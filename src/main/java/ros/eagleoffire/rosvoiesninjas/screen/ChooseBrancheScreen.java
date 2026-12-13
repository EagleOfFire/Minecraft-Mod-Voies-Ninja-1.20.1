package ros.eagleoffire.rosvoiesninjas.screen;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.client.ClientVoiesNinjasData;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.networking.packet.ChooseBrancheC2SPacket;
import ros.eagleoffire.rosvoiesninjas.sensoriel.Branche;
import ros.eagleoffire.rosvoiesninjas.sensoriel.SensorielData;
import ros.eagleoffire.rosvoiesninjas.voies.VoieNinja;

/** The sensory path: two branches, and one technique to take at each level. Levels 3 and 5 follow the choice of level 1. */
public class ChooseBrancheScreen extends FullScreenMenu {
    private static final String KEY = "gui." + ROSVoiesNinjas.MODID + ".techniques.";

    private static final int BUTTON_WIDTH = 120;
    private static final int COLUMN_SPACING = 126;
    private static final int ROW_SPACING = 24;

    private final Screen parent;
    private int pendingChoice;

    public ChooseBrancheScreen(Screen parent) {
        super(Component.translatable("gui." + ROSVoiesNinjas.MODID + ".branches_screen"));
        this.parent = parent;
    }

    private static int sensorielLevel() {
        return ClientVoiesNinjasData.get().getLevel(VoieNinja.SENSORIEL);
    }

    private static SensorielData data() {
        return ClientVoiesNinjasData.get().getSensorielData();
    }

    private int columnX(Branche branche) {
        return this.width / 2 - 95 + branche.ordinal() * COLUMN_SPACING;
    }

    private int rowY(int level) {
        return this.height / 4 + 10 + (level - 1) * ROW_SPACING;
    }

    @Override
    protected void init() {
        super.init();
        pendingChoice = data().nextChoice(sensorielLevel());
        for (int level = 1; level <= VoieNinja.MAX_LEVEL; level++) {
            Branche taken = data().getBranche(Branche.CHOICE_LEVELS.contains(level) ? level : 1);
            for (Branche branche : Branche.values()) {
                Component name = branche.techniqueAt(level);
                boolean known = branche == taken && level <= sensorielLevel();
                int choiceLevel = level;
                Button button = Button.builder(known ? name.copy().withStyle(ChatFormatting.GREEN) : name, pressed -> this.choose(choiceLevel, branche))
                        .bounds(this.columnX(branche), this.rowY(level), BUTTON_WIDTH, 20)
                        .tooltip(Tooltip.create(branche.descriptionAt(level))).build();
                button.active = level == pendingChoice;
                this.addRenderableWidget(button);
            }
        }
    }

    private void choose(int level, Branche branche) {
        this.minecraft.setScreen(new ConfirmChoiceScreen(this, branche.techniqueAt(level),
                () -> ModMessages.sendToServer(new ChooseBrancheC2SPacket(level, branche))));
    }

    /** The answer of the server arrives a little after the choice. */
    @Override
    public void tick() {
        super.tick();
        if (pendingChoice != data().nextChoice(sensorielLevel())) this.rebuildWidgets();
    }

    @Override
    protected void renderImages(GuiGraphics graphics, double mouseX, double mouseY) {
        blitFullScreen(graphics, ScreensTextures.POPUP_BACKGROUND);
    }

    @Override
    protected void renderTexts(GuiGraphics graphics, double mouseX, double mouseY) {
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.rowY(1) - 40, YELLOW);
        for (Branche branche : Branche.values()) {
            graphics.drawCenteredString(this.font, branche.getDisplayName(), this.columnX(branche) + BUTTON_WIDTH / 2, this.rowY(1) - 18, 0xFFFFFF);
        }
        for (int level = 1; level <= VoieNinja.MAX_LEVEL; level++) {
            graphics.drawString(this.font, Component.translatable(KEY + "level", level), this.width / 2 - 150, this.rowY(level) + 6,
                    level <= sensorielLevel() ? 0xFFFFFF : GREY);
        }
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }
}
