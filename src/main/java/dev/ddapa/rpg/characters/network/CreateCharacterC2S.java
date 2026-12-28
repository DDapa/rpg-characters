package dev.ddapa.rpg.characters.network;

import net.minecraft.network.FriendlyByteBuf;

public final class CreateCharacterC2S {
    private final String classId;
    public CreateCharacterC2S(String classId) { this.classId = classId == null ? "" : classId; }
    public CreateCharacterC2S(FriendlyByteBuf buffer) { this.classId = buffer.readUtf(16); }
    public void encode(FriendlyByteBuf buffer) { buffer.writeUtf(classId, 16); }
    public String getClassId() { return classId; }
}
