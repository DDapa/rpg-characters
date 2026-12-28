package dev.ddapa.rpg.characters.network;

import net.minecraft.network.FriendlyByteBuf;

public final class CharacterStateS2C {
    final boolean hasCharacter;
    final String characterName;
    final String className;

    public CharacterStateS2C(boolean hasCharacter, String characterName, String className) {
        this.hasCharacter = hasCharacter;
        this.characterName = characterName == null ? "" : characterName;
        this.className = className == null ? "" : className;
    }

    public CharacterStateS2C(FriendlyByteBuf buffer) {
        this(buffer.readBoolean(), buffer.readUtf(32), buffer.readUtf(32));
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(hasCharacter);
        buffer.writeUtf(characterName, 32);
        buffer.writeUtf(className, 32);
    }
}
