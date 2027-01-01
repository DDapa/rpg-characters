package dev.ddapa.rpg.characters.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.ddapa.rpg.characters.network.CharacterNetwork;
import dev.ddapa.rpg.characters.network.CreateCharacterC2S;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Vanilla-styled character creation screen.
 * All panels and decorations are drawn with Minecraft GUI primitives;
 * the preview uses the live player model and the existing create packet.
 */
@OnlyIn(Dist.CLIENT)
public final class CharacterCreationScreen extends Screen {
    private static final int PANEL_WIDTH = 420;
    private static final int PANEL_HEIGHT = 300;

    private static final String[] CLASS_IDS = {"warrior", "archer", "priest"};
    private static final String[] CLASS_NAMES = {"Воин", "Лучник", "Жрец"};
    private static final String[] CLASS_SUBTITLES = {"Меч и щит", "Лук", "Посох и магия"};
    private static final String[][] DESCRIPTIONS = {
            {"Отважный боец, способный сражаться", "с противниками в ближнем бою."},
            {"Меткий стрелок, поражающий врагов", "с большого расстояния."},
            {"Повелитель магии, владеющий посохом", "и древними чарами."}
    };

    private int selectedClass;
    private float scale = 1.0F;
    private float left;
    private float top;

    public CharacterCreationScreen() {
        super(new TextComponent("Создание персонажа"));
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new CharacterCreationScreen());
    }

    @Override
    protected void init() {
        selectedClass = 0;
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        // Compact centered layout, fitted to both width and height.
        scale = Math.min((width - 32.0F) / PANEL_WIDTH, (height - 32.0F) / PANEL_HEIGHT);
        scale = Math.max(0.1F, scale);
        left = (width - PANEL_WIDTH * scale) / 2.0F;
        top = (height - PANEL_HEIGHT * scale) / 2.0F;

        pose.pushPose();
        pose.translate(left, top, 0.0F);
        pose.scale(scale, scale, 1.0F);

        // Outer frame and header.
        fill(pose, 0, 0, PANEL_WIDTH, PANEL_HEIGHT, 0xFF171717);
        border(pose, 0, 0, PANEL_WIDTH, PANEL_HEIGHT, 0xFF777777);
        fill(pose, 2, 2, PANEL_WIDTH - 2, 30, 0xFF303030);
        border(pose, 2, 2, PANEL_WIDTH - 2, 30, 0xFF9A793F);
        drawCenteredString(pose, font, "Создание персонажа", PANEL_WIDTH / 2, 11, 0xFFFFD978);

        // Left class list.
        drawString(pose, font, "Выберите класс", 14, 39, 0xFFE6E6E6);
        for (int i = 0; i < CLASS_IDS.length; i++) {
            int y = 55 + i * 48;
            boolean selected = selectedClass == i;
            fill(pose, 12, y, 205, y + 42, selected ? 0xFF514126 : 0xFF292929);
            border(pose, 12, y, 205, y + 42, selected ? 0xFFFFD05A : 0xFF686868);
            drawString(pose, font, CLASS_NAMES[i], 22, y + 8,
                    selected ? 0xFFFFD978 : 0xFFFFFFFF);
            drawString(pose, font, CLASS_SUBTITLES[i], 22, y + 23, 0xFFBDBDBD);
            if (selected) {
                drawString(pose, font, ">", 193, y + 15, 0xFFFFD05A);
            }
        }

        // Description panel.
        fill(pose, 12, 207, 217, 267, 0xFF222222);
        border(pose, 12, 207, 217, 267, 0xFF686868);
        drawString(pose, font, "Особенности класса", 22, 216, 0xFFFFD978);
        drawString(pose, font, DESCRIPTIONS[selectedClass][0], 22, 235, 0xFFE5E5E5);
        drawString(pose, font, DESCRIPTIONS[selectedClass][1], 22, 249, 0xFFE5E5E5);

        // Right preview panel.
        fill(pose, 225, 39, 408, 267, 0xFF252525);
        border(pose, 225, 39, 408, 267, 0xFF9A793F);
        drawCenteredString(pose, font, "Ваш персонаж", 316, 49, 0xFFFFD978);
        drawCenteredString(pose, font, CLASS_NAMES[selectedClass], 316, 250, 0xFFFFFFFF);

        // Use the actual in-game player model, not a flat image.
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            int modelScale = Math.max(12, Math.round(48.0F * scale));
            InventoryScreen.renderEntityInInventory(
                    Math.round(left + 316.0F * scale),
                    Math.round(top + 218.0F * scale),
                    modelScale,
                    (float) (left + 316.0F * scale - mouseX),
                    (float) (top + 145.0F * scale - mouseY),
                    player
            );
        }

        // Create button.
        boolean hovered = mouseX >= left + 130 * scale && mouseX <= left + 290 * scale
                && mouseY >= top + 273 * scale && mouseY <= top + 297 * scale;
        fill(pose, 130, 273, 290, 297, hovered ? 0xFF80602A : 0xFF5D4825);
        border(pose, 130, 273, 290, 297, 0xFFFFD05A);
        drawCenteredString(pose, font, "Создать персонажа", 210, 281, 0xFFFFE6A3);

        pose.popPose();
        super.render(pose, mouseX, mouseY, partialTick);
    }

    private void border(PoseStack pose, int x1, int y1, int x2, int y2, int color) {
        fill(pose, x1, y1, x2, y1 + 1, color);
        fill(pose, x1, y2 - 1, x2, y2, color);
        fill(pose, x1, y1, x1 + 1, y2, color);
        fill(pose, x2 - 1, y1, x2, y2, color);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || scale <= 0.0F) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        float x = (float) ((mouseX - left) / scale);
        float y = (float) ((mouseY - top) / scale);

        for (int i = 0; i < CLASS_IDS.length; i++) {
            int cardY = 55 + i * 48;
            if (x >= 12 && x <= 205 && y >= cardY && y <= cardY + 42) {
                selectedClass = i;
                return true;
            }
        }

        if (x >= 130 && x <= 290 && y >= 273 && y <= 297) {
            CharacterNetwork.sendToServer(new CreateCharacterC2S(CLASS_IDS[selectedClass]));
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
