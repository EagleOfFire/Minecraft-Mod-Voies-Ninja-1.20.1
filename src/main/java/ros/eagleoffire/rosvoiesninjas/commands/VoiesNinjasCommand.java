package ros.eagleoffire.rosvoiesninjas.commands;

import com.electronwill.nightconfig.core.io.ParsingException;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;
import ros.eagleoffire.rosvoiesninjas.sensoriel.Branche;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjasProvider;
import ros.eagleoffire.rosvoiesninjas.voies.VoieNinja;

import java.util.List;

import static com.mojang.brigadier.arguments.IntegerArgumentType.getInteger;
import static com.mojang.brigadier.arguments.IntegerArgumentType.integer;

/**
 * /voies_ninjas, for operators: reads and changes the points of a player.
 * <ul>
 *   <li>info &lt;player&gt;</li>
 *   <li>points add|remove &lt;player&gt; &lt;amount&gt;: points left to spend</li>
 *   <li>voie &lt;player&gt; &lt;path&gt; &lt;level&gt;: level of a path, one per invested point</li>
 *   <li>sceaux reset &lt;player&gt;: lets the player choose their types of seals again</li>
 *   <li>sensoriel reset &lt;player&gt;: lets the player choose their sensory techniques again</li>
 *   <li>recharge &lt;player&gt;: ends the cooldowns of their techniques</li>
 *   <li>reset &lt;player&gt;</li>
 *   <li>reload: reads the config file again</li>
 * </ul>
 */
public class VoiesNinjasCommand {
    private static final String KEY = "commands." + ROSVoiesNinjas.MODID + ".";
    private static final String PLAYER = "joueur";
    private static final String AMOUNT = "points";
    private static final String LEVEL = "niveau";
    private static final SimpleCommandExceptionType DEAD = new SimpleCommandExceptionType(Component.translatable(KEY + "dead"));

    @FunctionalInterface
    private interface Change {
        /** @return whether the change was possible */
        boolean apply(PlayerVoiesNinjas voies, CommandContext<CommandSourceStack> context);
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        RequiredArgumentBuilder<CommandSourceStack, EntitySelector> playerThenVoie = player();
        for (VoieNinja voie : VoieNinja.values()) {
            playerThenVoie.then(Commands.literal(voie.getId())
                    .then(Commands.argument(LEVEL, integer(0, VoieNinja.MAX_LEVEL))
                            .executes(context -> change(context, (voies, c) -> voies.setLevel(voie, getInteger(c, LEVEL))))));
        }

        dispatcher.register(Commands.literal("voies_ninjas")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("info")
                        .then(player().executes(VoiesNinjasCommand::info)))
                .then(Commands.literal("points")
                        .then(Commands.literal("add")
                                .then(player().then(amount().executes(context -> change(context,
                                        (voies, c) -> voies.setAvailablePoints(voies.getAvailablePoints() + getInteger(c, AMOUNT)))))))
                        .then(Commands.literal("remove")
                                .then(player().then(amount().executes(context -> change(context,
                                        (voies, c) -> voies.setAvailablePoints(voies.getAvailablePoints() - getInteger(c, AMOUNT))))))))
                .then(Commands.literal("voie")
                        .then(playerThenVoie))
                .then(Commands.literal("reload").executes(VoiesNinjasCommand::reload))
                .then(Commands.literal("sceaux")
                        .then(Commands.literal("reset")
                                .then(player().executes(context -> change(context, (voies, c) -> {
                                    voies.forgetSceaux();
                                    return true;
                                })))))
                .then(Commands.literal("sensoriel")
                        .then(Commands.literal("reset")
                                .then(player().executes(context -> change(context, (voies, c) -> {
                                    voies.getSensorielData().forgetChoicesAbove(0);
                                    return true;
                                })))))
                .then(Commands.literal("recharge")
                        .then(player().executes(context -> change(context, (voies, c) -> {
                            voies.endCooldowns();
                            return true;
                        }))))
                .then(Commands.literal("reset")
                        .then(player().executes(context -> change(context, (voies, c) -> {
                            voies.reset();
                            return true;
                        })))));
    }

    private static RequiredArgumentBuilder<CommandSourceStack, EntitySelector> player() {
        return Commands.argument(PLAYER, EntityArgument.player());
    }

    private static RequiredArgumentBuilder<CommandSourceStack, Integer> amount() {
        return Commands.argument(AMOUNT, integer(1));
    }

    private static int reload(CommandContext<CommandSourceStack> context) {
        try {
            ModCommonConfigs.reload();
        } catch (ParsingException e) {
            context.getSource().sendFailure(Component.translatable(KEY + "reload_failed", e.getMessage()));
            return 0;
        }
        ModMessages.syncEverybody(context.getSource().getServer());
        context.getSource().sendSuccess(() -> Component.translatable(KEY + "reload"), true);
        return 1;
    }

    private static int info(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, PLAYER);
        Component description = describe(player, voies(player));
        context.getSource().sendSuccess(() -> description, false);
        return 1;
    }

    private static int change(CommandContext<CommandSourceStack> context, Change change) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, PLAYER);
        PlayerVoiesNinjas voies = voies(player);
        if (!change.apply(voies, context)) {
            context.getSource().sendFailure(Component.translatable(KEY + "impossible", PlayerVoiesNinjas.maxTotalPoints())
                    .append("\n").append(describe(player, voies)));
            return 0;
        }
        ModMessages.sync(player);
        Component description = describe(player, voies);
        context.getSource().sendSuccess(() -> description, true);
        return 1;
    }

    /** The points are out of reach while the player is on the death screen. */
    private static PlayerVoiesNinjas voies(ServerPlayer player) throws CommandSyntaxException {
        return player.getCapability(PlayerVoiesNinjasProvider.PLAYER_VOIES_NINJAS).orElseThrow(DEAD::create);
    }

    /** For example: "Steve: 2 point(s) available", then one line per path the player has started. */
    private static Component describe(ServerPlayer player, PlayerVoiesNinjas voies) {
        MutableComponent text = Component.translatable(KEY + "available", player.getDisplayName(), voies.getAvailablePoints());
        for (VoieNinja voie : VoieNinja.values()) {
            int level = voies.getLevel(voie);
            if (level > 0) {
                text.append("\n").append(Component.translatable(KEY + "voie", voie.getDisplayName(), level));
            }
        }
        if (!voies.getChosenSceaux().isEmpty()) {
            Component sceaux = ComponentUtils.formatList(voies.getChosenSceaux(), SceauType::getDisplayName);
            text.append("\n").append(Component.translatable(KEY + "sceaux", sceaux));
        }
        List<Component> techniques = Branche.CHOICE_LEVELS.stream().filter(level -> voies.getSensorielData().getBranche(level) != null)
                .map(level -> voies.getSensorielData().getBranche(level).techniqueAt(level)).toList();
        if (!techniques.isEmpty()) {
            text.append("\n").append(Component.translatable(KEY + "sensoriel", ComponentUtils.formatList(techniques, technique -> technique)));
        }
        return text;
    }
}
