package dev.ddapa.rpg.characters.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class CharacterNetwork {
    private static final String PROTOCOL = "1";
    private static SimpleChannel CHANNEL;
    private CharacterNetwork() {}

    public static void register() {
        CHANNEL = NetworkRegistry.newSimpleChannel(
                new ResourceLocation("rpg_characters", "main"),
                () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

        CHANNEL.registerMessage(0, CreateCharacterC2S.class,
                CreateCharacterC2S::encode, CreateCharacterC2S::new,
                (message, context) -> {
                    context.get().enqueueWork(() ->
                            CharacterServerHandler.handle(context.get().getSender(), message));
                    context.get().setPacketHandled(true);
                });

        CHANNEL.registerMessage(1, OpenCharacterScreenS2C.class,
                OpenCharacterScreenS2C::encode, OpenCharacterScreenS2C::new,
                (message, context) -> {
                    context.get().enqueueWork(() ->
                            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(
                                    net.minecraftforge.api.distmarker.Dist.CLIENT,
                                    () -> () -> dev.ddapa.rpg.characters.client.CharacterCreationScreen.open()));
                    context.get().setPacketHandled(true);
                });
    }

    public static void sendToServer(CreateCharacterC2S message) {
        CHANNEL.sendToServer(message);
    }

    public static void openScreen(net.minecraft.server.level.ServerPlayer player) {
        CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player),
                new OpenCharacterScreenS2C());
    }
}
