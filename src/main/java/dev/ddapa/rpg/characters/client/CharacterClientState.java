package dev.ddapa.rpg.characters.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.TextComponent;

public final class CharacterClientState {
    private CharacterClientState() {}

    public static void handle(boolean hasCharacter, String characterName, String className) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!hasCharacter) {
            minecraft.setScreen(new CharacterCreationScreen());
            return;
        }
        minecraft.setScreen(null);
        if (minecraft.player != null) {
            minecraft.player.sendMessage(new TextComponent(
                    "Персонаж " + characterName + " загружен. Класс: " + className + "."), minecraft.player.getUUID());
        }
    }
}
