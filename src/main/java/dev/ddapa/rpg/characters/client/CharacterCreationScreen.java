package dev.ddapa.rpg.characters.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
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
        CharacterMenuArt.register();
        Minecraft.getInstance().setScreen(new CharacterCreationScreen());
    }

    @Override
    protected void init() {
        CharacterMenuArt.register();
        selectedClass = 0;
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        // Keep the 3D world visible around the compact, centered menu.
        scale = Math.min((width - 32.0F) / ART_WIDTH, (height - 24.0F) / ART_HEIGHT);
        scale = Math.max(0.35F, scale);
        left = (width - ART_WIDTH * scale) / 2.0F;
        top = (height - ART_HEIGHT * scale) / 2.0F;

        pose.pushPose();
        pose.translate(left, top, 0.0F);
        pose.scale(scale, scale, 1.0F);

        if (hasTexture(MENU_BASE)) {
            drawTexture(pose, MENU_BASE, 0, 0, ART_WIDTH, ART_HEIGHT, ART_WIDTH, ART_HEIGHT);
            drawClassCards(pose);
            drawSelectedCharacter(pose);
            drawClassDescription(pose);
            drawCreateButtonLabel(pose);
        } else {
            // Temporary fallback keeps the screen usable until the approved PNG pack
            // is copied into this mod's resources folder.
            renderFallback(pose);
        }

        pose.popPose();
        super.render(pose, mouseX, mouseY, partialTick);
    }

    private void drawClassCards(PoseStack pose) {
        int[] cardY = {245, 405, 550};
        for (int i = 0; i < CLASS_IDS.length; i++) {
            ResourceLocation card = selectedClass == i ? CARD_SELECTED[i] : CARD_NORMAL[i];
            if (hasTexture(card)) {
                drawTexture(pose, card, 112, cardY[i], 430, 145, 340, 145);
            }
            drawString(pose, font, CLASS_NAMES[i], 300, cardY[i] + 47, 0xFFFFE9B8);
            drawString(pose, font, CLASS_SUBTITLES[i], 300, cardY[i] + 78, 0xFFF2D7AD);
        }
    }

    private void drawSelectedCharacter(PoseStack pose) {
        ResourceLocation preview = CHARACTER_PREVIEWS[selectedClass];
        if (hasTexture(preview)) {
            // The preview PNGs share a 420x520 canvas and are centered on the same pedestal.
            drawTexture(pose, preview, 625, 390, 390, 483, 420, 520);
        } else {
            drawTexture(pose, fallbackHero(selectedClass), 650, 400, 340, 430, 300, 360);
        }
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

    private void renderFallback(PoseStack pose) {
        // The fallback is only for missing-resource development builds.
        drawTexture(pose, CharacterMenuArt.WORLD, 0, 0, ART_WIDTH, ART_HEIGHT, 1024, 576);
        drawCenteredString(pose, font, "Создание персонажа", ART_WIDTH / 2, 70, 0xFFFFFFFF);
        for (int i = 0; i < CLASS_IDS.length; i++) {
            int y = 245 + i * 160;
            drawString(pose, font, CLASS_NAMES[i], 150, y + 40, 0xFFFFFFFF);
            drawString(pose, font, CLASS_SUBTITLES[i], 150, y + 70, 0xFFFFFFFF);
        }
        drawTexture(pose, fallbackHero(selectedClass), 650, 400, 340, 430, 300, 360);
        drawClassDescription(pose);
        drawCreateButtonLabel(pose);
    }

    private ResourceLocation fallbackHero(int index) {
        return index == 0 ? CharacterMenuArt.WARRIOR
                : index == 1 ? CharacterMenuArt.ARCHER : CharacterMenuArt.PRIEST;
    }

    private boolean hasTexture(ResourceLocation location) {
        return Minecraft.getInstance().getResourceManager().hasResource(location);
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

        int[] cardY = {245, 405, 550};
        for (int i = 0; i < cardY.length; i++) {
            if (x >= 105 && x <= 550 && y >= cardY[i] && y <= cardY[i] + 145) {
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
