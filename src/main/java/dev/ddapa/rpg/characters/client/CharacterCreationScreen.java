package dev.ddapa.rpg.characters.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.ddapa.rpg.characters.network.CharacterNetwork;
import dev.ddapa.rpg.characters.network.CreateCharacterC2S;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Character creation UI. The screen is deliberately presentation-only:
 * class selection remains local until the existing CreateCharacterC2S packet is sent.
 */
@OnlyIn(Dist.CLIENT)
public final class CharacterCreationScreen extends Screen {
    private static final int ART_WIDTH = 1157;
    private static final int ART_HEIGHT = 1310;

    private static final String[] CLASS_IDS = {"warrior", "archer", "priest"};
    private static final String[] CLASS_NAMES = {"Воин", "Лучник", "Жрец"};
    private static final String[] CLASS_SUBTITLES = {"Меч и щит", "Лук", "Посох и магия"};
    private static final String[][] DESCRIPTIONS = {
            {"Отважный боец,", "способный сражаться", "в ближнем бою."},
            {"Меткий стрелок,", "атакующий врагов", "с большого расстояния."},
            {"Повелитель магии,", "владеющий посохом", "и древними чарами."}
    };

    private static final ResourceLocation MENU_BASE = texture("character_creation/menu_base");
    private static final ResourceLocation[] CARD_NORMAL = {
            texture("character_creation/warrior_normal"),
            texture("character_creation/archer_normal"),
            texture("character_creation/priest_normal")
    };
    private static final ResourceLocation[] CARD_SELECTED = {
            texture("character_creation/warrior_selected"),
            texture("character_creation/archer_selected"),
            texture("character_creation/priest_selected")
    };
    private static final ResourceLocation[] CHARACTER_PREVIEWS = {
            texture("character_creation/warrior_preview"),
            texture("character_creation/archer_preview"),
            texture("character_creation/priest_preview")
    };

    private int selectedClass;
    private float scale = 1.0F;
    private float left;
    private float top;

    public CharacterCreationScreen() {
        super(new TextComponent("Создание персонажа"));
    }

    private static ResourceLocation texture(String path) {
        return new ResourceLocation("rpg_characters", "textures/gui/" + path + ".png");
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
        // Keep the 3D world visible around the compact, centered menu.
        // Fit the complete artwork into the available viewport. Do not enforce a
        // minimum scale: that can push the menu outside short or narrow windows.
        float availableWidth = Math.max(1.0F, width - 48.0F);
        float availableHeight = Math.max(1.0F, height - 48.0F);
        scale = Math.min(availableWidth / ART_WIDTH, availableHeight / ART_HEIGHT);
        left = (width - ART_WIDTH * scale) / 2.0F;
        top = (height - ART_HEIGHT * scale) / 2.0F;

        pose.pushPose();
        pose.translate(left, top, 0.0F);
        pose.scale(scale, scale, 1.0F);

        // These textures are bundled in this mod JAR. Draw them directly instead of
        // checking ResourceManager.hasResource(), which incorrectly selected the
        // generated placeholder screen on some Forge resource-manager states.
        drawTexture(pose, MENU_BASE, 0, 0, ART_WIDTH, ART_HEIGHT, ART_WIDTH, ART_HEIGHT);
        drawClassCards(pose);
        drawSelectedCharacter(pose);
        drawClassDescription(pose);
        drawCreateButtonLabel(pose);

        pose.popPose();
        super.render(pose, mouseX, mouseY, partialTick);
    }

    private void drawClassCards(PoseStack pose) {
        int[] cardY = {245, 405, 555};
        for (int i = 0; i < CLASS_IDS.length; i++) {
            ResourceLocation card = selectedClass == i ? CARD_SELECTED[i] : CARD_NORMAL[i];
            // Stretch the 340x145 card art to fill the 430x145 slots in menu_base.
            drawTexture(pose, card, 120, cardY[i], 430, 145, 340, 145);
            drawString(pose, font, CLASS_NAMES[i], 305, cardY[i] + 48, 0xFFFFE9B8);
            drawString(pose, font, CLASS_SUBTITLES[i], 305, cardY[i] + 78, 0xFFF2D7AD);
        }
    }

    private void drawSelectedCharacter(PoseStack pose) {
        ResourceLocation preview = CHARACTER_PREVIEWS[selectedClass];
        // The preview PNGs contain transparent margins. Enlarge and lower the
        // canvas so the character's feet sit on the stone pedestal in menu_base.
        drawTexture(pose, preview, 590, 420, 480, 650, 420, 520);
    }

    private void drawClassDescription(PoseStack pose) {
        int x = 150;
        int y = 775;
        for (int line = 0; line < DESCRIPTIONS[selectedClass].length; line++) {
            drawString(pose, font, DESCRIPTIONS[selectedClass][line],
                    x, y + line * 34, 0xFF493326);
        }
    }

    private void drawCreateButtonLabel(PoseStack pose) {
        drawCenteredString(pose, font, "Создать персонажа", 578, 1137, 0xFF4A3025);
    }

    private void drawTexture(PoseStack pose, ResourceLocation location,
                             int x, int y, int width, int height, int textureWidth, int textureHeight) {
        RenderSystem.setShaderTexture(0, location);
        blit(pose, x, y, width, height, 0, 0,
                textureWidth, textureHeight, textureWidth, textureHeight);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || scale <= 0.0F) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        float x = (float) ((mouseX - left) / scale);
        float y = (float) ((mouseY - top) / scale);

        int[] cardY = {245, 405, 555};
        for (int i = 0; i < cardY.length; i++) {
            if (x >= 115 && x <= 555 && y >= cardY[i] && y <= cardY[i] + 145) {
                selectedClass = i;
                return true;
            }
        }

        // The button is part of the background PNG; its text is rendered separately.
        if (x >= 280 && x <= 900 && y >= 1090 && y <= 1210) {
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
