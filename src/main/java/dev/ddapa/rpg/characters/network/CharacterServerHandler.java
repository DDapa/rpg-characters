package dev.ddapa.rpg.characters.network;

import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerPlayer;

public final class CharacterServerHandler {
    private CharacterServerHandler() {}
    public static void handle(ServerPlayer player, CreateCharacterC2S message) {
        if (player == null) return;
        // The authoritative create operation will be connected to RPG Core in the next integration step.
        player.sendMessage(new TextComponent("Выбран класс: " + message.getClassId() + ". Серверное создание персонажа ещё подключается к RPG Core."), player.getUUID());
    }
}
