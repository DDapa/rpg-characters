package dev.ddapa.rpg.characters.network;

import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.UUID;

public final class CharacterServerHandler {
    private CharacterServerHandler() {}

    public static void handle(ServerPlayer player, CreateCharacterC2S message) {
        if (player == null) return;
        if (!ModList.get().isLoaded("rpgauth") || !ModList.get().isLoaded("rpg_core")) {
            tell(player, "Не найдены обязательные модули RPG Auth или RPG Core.");
            return;
        }

        try {
            Class<?> authEvents = Class.forName("dev.ddapa.rpg.auth.server.AuthEvents");
            Method authenticatedMethod = authEvents.getMethod("isAuthenticated", ServerPlayer.class);
            if (!Boolean.TRUE.equals(authenticatedMethod.invoke(null, player))) {
                tell(player, "Сначала необходимо авторизоваться в RPG-аккаунте.");
                return;
            }

            Class<?> classType = Class.forName("dev.ddapa.rpg.core.character.CharacterClass");
            Method byId = classType.getMethod("byId", String.class);
            Object selectedClass;
            try {
                selectedClass = byId.invoke(null, message.getClassId());
            } catch (java.lang.reflect.InvocationTargetException ex) {
                tell(player, "Неизвестный класс персонажа.");
                return;
            }

            Class<?> dataType = Class.forName("dev.ddapa.rpg.core.data.RpgWorldData");
            Object data = dataType.getMethod("get", net.minecraft.server.MinecraftServer.class)
                    .invoke(null, player.getServer());
            Method getCharacter = dataType.getMethod("getCharacter", UUID.class);
            Optional<?> existing = (Optional<?>) getCharacter.invoke(data, player.getUUID());
            if (existing.isPresent()) {
                tell(player, "У тебя уже есть персонаж. Повторное создание запрещено.");
                return;
            }

            Method createCharacter = dataType.getMethod("createCharacter", UUID.class, classType);
            boolean created = Boolean.TRUE.equals(createCharacter.invoke(data, player.getUUID(), selectedClass));
            if (!created) {
                tell(player, "Не удалось создать персонажа: персонаж уже существует.");
                return;
            }

            String className = (String) classType.getMethod("getDisplayName").invoke(selectedClass);
            tell(player, "Персонаж " + player.getGameProfile().getName()
                    + " создан! Класс: " + className + ".");
        } catch (ReflectiveOperationException ex) {
            tell(player, "Ошибка связи модулей RPG. Проверь совместимость версий RPG Auth и RPG Core.");
            ex.printStackTrace();
        }
    }

    private static void tell(ServerPlayer player, String message) {
        player.sendMessage(new TextComponent(message), player.getUUID());
    }
}
