package ros.eagleoffire.rosvoiesninjas.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.client.ClientHooks;
import ros.eagleoffire.rosvoiesninjas.client.ClientVoiesNinjasData;
import ros.eagleoffire.rosvoiesninjas.technique.Technique;
import ros.eagleoffire.rosvoiesninjas.technique.Techniques;
import ros.eagleoffire.rosvoiesninjas.voies.VoieNinja;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** The techniques of the player, one column per path. A click uses the technique, or stops it. */
public class TechniquesScreen extends FullScreenMenu {
    private static final String KEY = "gui." + ROSVoiesNinjas.MODID + ".techniques.";
    private static final List<VoieNinja> COLUMNS = List.of(VoieNinja.INFILTRATION, VoieNinja.SENSORIEL);

    private static final int BUTTON_WIDTH = 150;
    private static final int COLUMN_SPACING = 160;
    private static final int ROW_SPACING = 24;

    private final Map<Technique, Button> buttons = new EnumMap<>(Technique.class);
    /** Level of the sensory technique that the player has to choose, 0 if there is none. */
    private int pendingChoice;

    public TechniquesScreen() {
        super(Component.translatable("gui." + ROSVoiesNinjas.MODID + ".techniques_screen"));
    }

    private static int level(VoieNinja voie) {
        return ClientVoiesNinjasData.get().getLevel(voie);
    }

    private static int nextChoice() {
        return ClientVoiesNinjasData.get().getSensorielData().nextChoice(level(VoieNinja.SENSORIEL));
    }

    private int columnX(VoieNinja voie) {
        return this.width / 2 - COLUMN_SPACING + 5 + COLUMNS.indexOf(voie) * COLUMN_SPACING;
    }

    private int firstRowY() {
        return this.height / 4 + 10;
    }

    @Override
    protected void init() {
        super.init();
        buttons.clear();
        Map<VoieNinja, Integer> rows = new EnumMap<>(VoieNinja.class);
        for (Technique technique : ClientVoiesNinjasData.getTechniques().keySet()) {
            int row = rows.merge(technique.getVoie(), 1, Integer::sum) - 1;
            Button button = Button.builder(Component.empty(), pressed -> this.use(technique))
                    .bounds(this.columnX(technique.getVoie()), this.firstRowY() + row * ROW_SPACING, BUTTON_WIDTH, 20)
                    .tooltip(Tooltip.create(technique.getDescription())).build();
            buttons.put(technique, this.addRenderableWidget(button));
        }

        pendingChoice = nextChoice();
        if (level(VoieNinja.SENSORIEL) > 0) {
            this.addRenderableWidget(Button.builder(Component.translatable(KEY + (pendingChoice > 0 ? "choose" : "branches")),
                            pressed -> this.minecraft.setScreen(new ChooseBrancheScreen(this)))
                    .bounds(this.columnX(VoieNinja.SENSORIEL), this.firstRowY() + rows.getOrDefault(VoieNinja.SENSORIEL, 0) * ROW_SPACING, BUTTON_WIDTH, 20)
                    .build());
        }
        this.updateButtons();
    }

    /** The camouflage is only switched on or off: the menu stays open to show it. */
    private void use(Technique technique) {
        ClientHooks.useTechnique(technique);
        if (technique != Technique.CAMOUFLAGE) this.onClose();
    }

    @Override
    public void tick() {
        super.tick();
        if (!buttons.keySet().equals(ClientVoiesNinjasData.getTechniques().keySet()) || pendingChoice != nextChoice()) {
            this.rebuildWidgets();
        }
        this.updateButtons();
    }

    private void updateButtons() {
        buttons.forEach((technique, button) -> {
            Techniques.Status status = ClientVoiesNinjasData.getTechniques().get(technique);
            if (status == null) return;
            long cooldown = ClientVoiesNinjasData.cooldownMillis(technique);
            Component name = technique.getDisplayName();
            Component label = technique == Technique.CAMOUFLAGE ? Component.translatable(KEY + (status.active() ? "on" : "off"), name)
                    : status.active() ? Component.translatable(KEY + "stop", name)
                    : cooldown > 0 ? Component.translatable(KEY + "cooldown", name, Techniques.duration(cooldown))
                    : status.chakra() > 0 ? Component.translatable(KEY + "chakra", name, status.chakra()) : name;
            button.setMessage(label);
            button.active = status.active() || cooldown == 0 || this.minecraft.player.getAbilities().instabuild;
        });
    }

    @Override
    protected void renderImages(GuiGraphics graphics, double mouseX, double mouseY) {
        blitFullScreen(graphics, ScreensTextures.POPUP_BACKGROUND);
    }

    @Override
    protected void renderTexts(GuiGraphics graphics, double mouseX, double mouseY) {
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.firstRowY() - 40, YELLOW);
        for (VoieNinja voie : COLUMNS) {
            Component heading = Component.translatable(KEY + "heading", voie.getDisplayName(), level(voie));
            graphics.drawCenteredString(this.font, heading, this.columnX(voie) + BUTTON_WIDTH / 2, this.firstRowY() - 18, level(voie) > 0 ? 0xFFFFFF : GREY);
            if (level(voie) == 0) {
                graphics.drawCenteredString(this.font, Component.translatable(KEY + "no_point"), this.columnX(voie) + BUTTON_WIDTH / 2, this.firstRowY() + 6, GREY);
            }
        }
    }
}
