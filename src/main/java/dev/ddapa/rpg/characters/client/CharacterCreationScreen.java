package dev.ddapa.rpg.characters.client;

import dev.ddapa.rpg.characters.network.CharacterNetwork;
import dev.ddapa.rpg.characters.network.CreateCharacterC2S;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

@OnlyIn(Dist.CLIENT)
public final class CharacterCreationScreen extends Screen {
    private int selectedClass;
    private Button createButton;
    private static final String[] IDS = {"warrior", "archer", "priest"};
    private static final String[] NAMES = {"Воин", "Лучник", "Жрец"};
    private static final String[] DESCRIPTIONS = {
        "Средние здоровье, мана и урон. Меч или кастеты.",
        "Низкие здоровье и мана, высокий урон. Лук.",
        "Мало здоровья, много маны. Магический урон и посох."
    };
    public CharacterCreationScreen() { super(new TextComponent("Создание персонажа")); }
    public static void open() { Minecraft.getInstance().setScreen(new CharacterCreationScreen()); }
    @Override protected void init() {
        int left = width / 2 - 150;
        int top = height / 2 - 65;
        for (int i = 0; i < NAMES.length; i++) {
            final int index = i;
            addRenderableWidget(new Button(left + i * 102, top, 96, 20, new TextComponent(NAMES[i]), b -> {
                selectedClass = index;
                updateCreateButton();
            }));
        }
        createButton = addRenderableWidget(new Button(width / 2 - 75, top + 105, 150, 20,
            new TextComponent("Создать персонажа"), b -> CharacterNetwork.sendToServer(new CreateCharacterC2S(IDS[selectedClass]))));
        updateCreateButton();
    }
    private void updateCreateButton() {
        if (createButton != null) createButton.setMessage(new TextComponent("Создать: " + NAMES[selectedClass]));
    }
    @Override public void render(com.mojang.blaze3d.vertex.PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        drawCenteredString(pose, font, title, width / 2, height / 2 - 95, 0xFFFFFF);
        drawCenteredString(pose, font, NAMES[selectedClass], width / 2, height / 2 - 5, 0xFFFFFF);
        drawCenteredString(pose, font, DESCRIPTIONS[selectedClass], width / 2, height / 2 + 18, 0xD0D0D0);
        drawCenteredString(pose, font, "Имя персонажа будет взято из Minecraft-профиля.", width / 2, height / 2 + 42, 0xA0A0A0);
        super.render(pose, mouseX, mouseY, partialTick);
    }
    @Override public boolean isPauseScreen() { return false; }
}
