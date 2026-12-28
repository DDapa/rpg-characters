package dev.ddapa.rpg.characters.server;

import dev.ddapa.rpg.characters.network.CharacterNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.UUID;

/** Starts the character flow after RPG Auth has authenticated this session. */
public final class CharacterLoginHandler {
    private CharacterLoginHandler() {}

    public static void onAuthenticated(ServerPlayer player) {
        if (player == null || !ModList.get().isLoaded("rpg_core")) return;
        try {
            Class<?> dataType = Class.forName("dev.ddapa.rpg.core.data.RpgWorldData");
            Object data = dataType.getMethod("get", net.minecraft.server.MinecraftServer.class)
                    .invoke(null, player.getServer());
            Method getCharacter = dataType.getMethod("getCharacter", UUID.class);
            Optional<?> existing = (Optional<?>) getCharacter.invoke(data, player.getUUID());

            if (existing.isEmpty()) {
                CharacterNetwork.sendCharacterState(player, false, "", "");
                return;
            }

            Object profile = existing.get();
            String className = (String) profile.getClass()
                    .getMethod("getCharacterClass")
                    .invoke(profile)
                    .getClass().getMethod("getDisplayName")
                    .invoke(profile.getClass().getMethod("getCharacterClass").invoke(profile));

            CharacterNetwork.sendCharacterState(player, true,
                    player.getGameProfile().getName(), className);
        } catch (ReflectiveOperationException ex) {
            player.sendMessage(new net.minecraft.network.chat.TextComponent(
                    "Не удалось загрузить RPG-персонажа. Подробности в консоли сервера."), player.getUUID());
            ex.printStackTrace();
        }
    }
}
