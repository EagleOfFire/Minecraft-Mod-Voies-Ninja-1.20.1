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

        INSTANCE.messageBuilder(UseTechniqueC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(UseTechniqueC2SPacket::new)
                .encoder(UseTechniqueC2SPacket::toBytes)
                .consumerMainThread(UseTechniqueC2SPacket::handle)
                .add();

        INSTANCE.messageBuilder(ChooseBrancheC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(ChooseBrancheC2SPacket::new)
                .encoder(ChooseBrancheC2SPacket::toBytes)
                .consumerMainThread(ChooseBrancheC2SPacket::handle)
                .add();

        INSTANCE.messageBuilder(NameSignatureC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(NameSignatureC2SPacket::new)
                .encoder(NameSignatureC2SPacket::toBytes)
                .consumerMainThread(NameSignatureC2SPacket::handle)
                .add();

        INSTANCE.messageBuilder(HiddenPlayerS2CPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(HiddenPlayerS2CPacket::new)
                .encoder(HiddenPlayerS2CPacket::toBytes)
                .consumerMainThread(HiddenPlayerS2CPacket::handle)
                .add();

        INSTANCE.messageBuilder(SensedPlayersS2CPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(SensedPlayersS2CPacket::new)
                .encoder(SensedPlayersS2CPacket::toBytes)
                .consumerMainThread(SensedPlayersS2CPacket::handle)
                .add();

        INSTANCE.messageBuilder(WaveS2CPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(WaveS2CPacket::new)
                .encoder(WaveS2CPacket::toBytes)
                .consumerMainThread(WaveS2CPacket::handle)
                .add();

        INSTANCE.messageBuilder(DomesS2CPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(DomesS2CPacket::new)
                .encoder(DomesS2CPacket::toBytes)
                .consumerMainThread(DomesS2CPacket::handle)
                .add();

        INSTANCE.messageBuilder(DomeImpactS2CPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(DomeImpactS2CPacket::new)
                .encoder(DomeImpactS2CPacket::toBytes)
                .consumerMainThread(DomeImpactS2CPacket::handle)
                .add();
    }

    public static <MSG> void sendToServer(MSG message) {
        INSTANCE.sendToServer(message);
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
            INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    /** Sends to those who can see the player, and to the player. */
    public static <MSG> void sendToTrackers(MSG message, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), message);
    }

    public static <MSG> void sendAround(MSG message, PacketDistributor.TargetPoint place) {
        INSTANCE.send(PacketDistributor.NEAR.with(() -> place), message);
    }

    /** Sends a player what their menus need. */
    public static void sync(ServerPlayer player) {
        sendToPlayer(new VoiesNinjasDataSyncS2CPacket(player), player);
    }

    /** After a change of the config. */
    public static void syncEverybody(MinecraftServer server) {
        server.getPlayerList().getPlayers().forEach(ModMessages::sync);
    }

    public static <MSG> void sendToClients(MSG message) {
        INSTANCE.send(PacketDistributor.ALL.noArg(), message);
    }
}
