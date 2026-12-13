package ros.eagleoffire.rosvoiesninjas.networking;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.networking.packet.*;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjas;

public class ModMessages {
    private static SimpleChannel INSTANCE;

    private static int packetId = 0;
    private static int id() {
        return packetId++;
    }

    public static void register() {
        INSTANCE = NetworkRegistry.ChannelBuilder
                .named(new ResourceLocation(ROSVoiesNinjas.MODID, "messages"))
                .networkProtocolVersion(() -> "1.0")
                .clientAcceptedVersions(s -> true)
                .serverAcceptedVersions(s -> true)
                .simpleChannel();

        INSTANCE.messageBuilder(VoiesNinjasDataSyncS2CPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(VoiesNinjasDataSyncS2CPacket::new)
                .encoder(VoiesNinjasDataSyncS2CPacket::toBytes)
                .consumerMainThread(VoiesNinjasDataSyncS2CPacket::handle)
                .add();

        INSTANCE.messageBuilder(InvestPointC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(InvestPointC2SPacket::new)
                .encoder(InvestPointC2SPacket::toBytes)
                .consumerMainThread(InvestPointC2SPacket::handle)
                .add();

        INSTANCE.messageBuilder(ChooseSceauC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(ChooseSceauC2SPacket::new)
                .encoder(ChooseSceauC2SPacket::toBytes)
                .consumerMainThread(ChooseSceauC2SPacket::handle)
                .add();

        INSTANCE.messageBuilder(StartDrawingC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(StartDrawingC2SPacket::new)
                .encoder(StartDrawingC2SPacket::toBytes)
                .consumerMainThread(StartDrawingC2SPacket::handle)
                .add();

        INSTANCE.messageBuilder(StopDrawingC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(StopDrawingC2SPacket::new)
                .encoder(StopDrawingC2SPacket::toBytes)
                .consumerMainThread(StopDrawingC2SPacket::handle)
                .add();

        INSTANCE.messageBuilder(UseSceauC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(UseSceauC2SPacket::new)
                .encoder(UseSceauC2SPacket::toBytes)
                .consumerMainThread(UseSceauC2SPacket::handle)
                .add();

        INSTANCE.messageBuilder(SetTimerC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(SetTimerC2SPacket::new)
                .encoder(SetTimerC2SPacket::toBytes)
                .consumerMainThread(SetTimerC2SPacket::handle)
                .add();

        INSTANCE.messageBuilder(OpenDrawingS2CPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(OpenDrawingS2CPacket::new)
                .encoder(OpenDrawingS2CPacket::toBytes)
                .consumerMainThread(OpenDrawingS2CPacket::handle)
                .add();
    }

    public static <MSG> void sendToServer(MSG message) {
        INSTANCE.sendToServer(message);
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
            INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    /** Sends every player their own data again, after a change of the config. */
    public static void syncEverybody(MinecraftServer server) {
        server.getPlayerList().getPlayers().forEach(player ->
                sendToPlayer(new VoiesNinjasDataSyncS2CPacket(PlayerVoiesNinjas.of(player)), player));
    }

    public static <MSG> void sendToClients(MSG message) {
        INSTANCE.send(PacketDistributor.ALL.noArg(), message);
    }
}
