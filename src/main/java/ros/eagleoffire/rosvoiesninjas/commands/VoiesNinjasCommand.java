package ros.eagleoffire.rosvoiesninjas.commands;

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
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.networking.packet.VoiesNinjasDataSyncS2CPacket;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjasProvider;
import ros.eagleoffire.rosvoiesninjas.voies.VoieNinja;

import static com.mojang.brigadier.arguments.IntegerArgumentType.getInteger;
import static com.mojang.brigadier.arguments.IntegerArgumentType.integer;

/**
 * /voies_ninjas, for operators: reads and changes the points of a player.
 * <ul>
 *   <li>info &lt;player&gt;</li>
 *   <li>points add|remove &lt;player&gt; &lt;amount&gt;: points left to spend</li>
 *   <li>voie &lt;player&gt; &lt;path&gt; &lt;level&gt;: level of a path, one per invested point</li>
 *   <li>reset &lt;player&gt;</li>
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
        return Commands.argument(AMOUNT, integer(1, PlayerVoiesNinjas.MAX_TOTAL_POINTS));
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
            context.getSource().sendFailure(Component.translatable(KEY + "impossible", PlayerVoiesNinjas.MAX_TOTAL_POINTS)
                    .append("\n").append(describe(player, voies)));
            return 0;
        }
        ModMessages.sendToPlayer(new VoiesNinjasDataSyncS2CPacket(voies), player);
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
        return text;
    }
}
