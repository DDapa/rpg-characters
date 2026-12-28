package dev.ddapa.rpg.characters.server;

import dev.ddapa.rpg.api.RpgApi;
import dev.ddapa.rpg.api.RpgServices;
import dev.ddapa.rpg.api.character.CharacterData;
import dev.ddapa.rpg.characters.network.CharacterNetwork;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

/** Starts the character flow after RPG Auth has authenticated this session. */
public final class CharacterLoginHandler {
    private CharacterLoginHandler() {}

    public static void onAuthenticated(ServerPlayer player) {
        if (player == null) return;

        RpgApi characterApi = RpgServices.getCharacterApi().orElse(null);
        if (characterApi == null) {
            player.sendMessage(new TextComponent(
                    "Не удалось подключиться к RPG Core: сервис персонажей недоступен."), player.getUUID());
            return;
        }

        Optional<CharacterData> existing = characterApi.getCharacter(player);
        if (existing.isEmpty()) {
            CharacterNetwork.sendCharacterState(player, false, "", "");
            return;
        }

        CharacterData character = existing.get();
        CharacterNetwork.sendCharacterState(player, true,
                player.getGameProfile().getName(), character.getClassName());
    }
}
