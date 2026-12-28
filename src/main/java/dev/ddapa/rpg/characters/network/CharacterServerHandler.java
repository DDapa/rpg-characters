package dev.ddapa.rpg.characters.network;

import dev.ddapa.rpg.api.RpgApi;
import dev.ddapa.rpg.api.RpgServices;
import dev.ddapa.rpg.api.auth.AuthenticationService;
import dev.ddapa.rpg.api.character.CharacterCreationResult;
import dev.ddapa.rpg.api.character.CharacterData;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public final class CharacterServerHandler {
    private CharacterServerHandler() {}

    public static void handle(ServerPlayer player, CreateCharacterC2S message) {
        if (player == null || message == null) return;

        AuthenticationService auth = RpgServices.getAuthenticationService().orElse(null);
        if (auth == null || !auth.isAuthenticated(player.getUUID())) {
            tell(player, "Сначала необходимо авторизоваться в RPG-аккаунте.");
            return;
        }

        RpgApi characterApi = RpgServices.getCharacterApi().orElse(null);
        if (characterApi == null) {
            tell(player, "Сервис персонажей RPG Core пока недоступен.");
            return;
        }

        CharacterCreationResult result = characterApi.createCharacter(player, message.getClassId());
        if (result == CharacterCreationResult.ALREADY_EXISTS) {
            tell(player, "У тебя уже есть персонаж. Повторное создание запрещено.");
            return;
        }
        if (result == CharacterCreationResult.INVALID_CLASS) {
            tell(player, "Неизвестный класс персонажа.");
            return;
        }
        if (result != CharacterCreationResult.CREATED) {
            tell(player, "Не удалось создать персонажа. Попробуй ещё раз.");
            return;
        }

        Optional<CharacterData> created = characterApi.getCharacter(player);
        if (created.isPresent()) {
            CharacterData data = created.get();
            CharacterNetwork.sendCharacterState(player, true,
                    player.getGameProfile().getName(), data.getClassName());
            tell(player, "Персонаж создан! Класс: " + data.getClassName() + ".");
        } else {
            tell(player, "Персонаж создан, но не удалось обновить его отображение. Перезайди на сервер.");
        }
    }

    private static void tell(ServerPlayer player, String message) {
        player.sendMessage(new TextComponent(message), player.getUUID());
    }
}
