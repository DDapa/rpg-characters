package dev.ddapa.rpg.characters.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.ddapa.rpg.characters.network.CharacterNetwork;
import dev.ddapa.rpg.characters.network.CreateCharacterC2S;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class CharacterCreationScreen extends Screen {
    private static final String[] IDS={"warrior","archer","priest"};
    private static final String[] NAMES={"Воин","Лучник","Жрец"};
    private static final String[] SUBS={"Меч и кастеты","Лук","Посох и магия"};
    private static final String[][] DESC={
        {"Отважный боец ближнего боя.","Универсален и вынослив."},
        {"Быстрый стрелок с высоким","физическим уроном."},
        {"Мастер магии с большим","запасом маны и посохом."}
    };
    private static final String[][] STATS={
        {"Среднее","Средняя","Средний","Меч / кастеты"},
        {"Низкое","Низкая","Высокий","Лук"},
        {"Низкое","Высокая","Средний","Посох"}
    };
    private int selectedClass=0;
    private float scale=1f,offsetX,offsetY;

    public CharacterCreationScreen(){super(new TextComponent("Создание персонажа"));}
    public static void open(){CharacterMenuArt.register();net.minecraft.client.Minecraft.getInstance().setScreen(new CharacterCreationScreen());}
    @Override protected void init(){CharacterMenuArt.register();}

    @Override public void render(PoseStack pose,int mouseX,int mouseY,float partialTick){
        scale=Math.min(width/1024f,height/576f);offsetX=(width-1024*scale)/2f;offsetY=(height-576*scale)/2f;
        pose.pushPose();pose.translate(offsetX,offsetY,0);pose.scale(scale,scale,1);
        texture(pose,CharacterMenuArt.WORLD,0,0,1024,576,1024,576);
        rounded(pose,344,18,336,92,0xFFFFE8BE,0xFF49372D,5);
        centered(pose,"RPG",512,38,0xFF4A3025,34);
        centered(pose,"Создание персонажа",512,82,0xFF4A3025,21);

        for(int i=0;i<3;i++){
            int y=150+i*105;
            rounded(pose,48,y,305,92,i==selectedClass?0xFFFFD978:0xFFFFEBC8,0xFF49372D,5);
            rounded(pose,55,y+7,291,78,i==selectedClass?0xFFFFF0C2:0xFFF9DDB2,0xFFB88C5D,2);
            texture(pose,heroTexture(i),62,y+8,78,76,300,360);
            drawString(pose,font,NAMES[i],153,y+31,0xFF3D2B25);
            drawString(pose,font,SUBS[i],153,y+57,0xFF604638);
            if(i==selectedClass)rounded(pose,42,y-6,317,104,0x00000000,0xFFFFD34D,5);
        }

        rounded(pose,380,145,270,330,0x66FFF1D1,0xFF594638,4);
        texture(pose,heroTexture(selectedClass),390,150,250,300,300,360);
        centered(pose,NAMES[selectedClass],515,455,0xFF3E2C25,24);

        rounded(pose,682,150,300,330,0xFFFFE8BE,0xFF49372D,6);
        rounded(pose,704,160,256,48,0xFF4A9BC7,0xFF49372D,4);
        centered(pose,NAMES[selectedClass],832,171,0xFFFFFFFF,23);
        drawString(pose,font,DESC[selectedClass][0],706,225,0xFF49372D);
        drawString(pose,font,DESC[selectedClass][1],706,248,0xFF49372D);
        rounded(pose,708,274,248,3,0xFFB98D5C,0xFFB98D5C,1);
        String[] labels={"Здоровье:","Мана:","Урон:","Оружие:"};
        for(int i=0;i<4;i++){
            drawString(pose,font,labels[i],710,294+i*36,0xFF49372D);
            drawString(pose,font,STATS[selectedClass][i],838,294+i*36,0xFF49372D);
        }
        rounded(pose,350,500,324,62,0xFFFFC45B,0xFF49372D,5);
        rounded(pose,358,506,308,50,0xFFFFD77D,0xFFB98132,2);
        centered(pose,"Создать персонажа",512,518,0xFF493020,21);
        centered(pose,"После создания класс изменить нельзя",512,562,0xFF49372D,13);
        pose.popPose();
        super.render(pose,mouseX,mouseY,partialTick);
    }

    private ResourceLocation heroTexture(int i){return i==0?CharacterMenuArt.WARRIOR:i==1?CharacterMenuArt.ARCHER:CharacterMenuArt.PRIEST;}
    private void texture(PoseStack p,ResourceLocation id,int x,int y,int w,int h,int tw,int th){RenderSystem.setShaderTexture(0,id);blit(p,x,y,w,h,0,0,tw,th,tw,th);}
    private void rounded(PoseStack p,int x,int y,int w,int h,int fillColor,int edge,int border){
        fill(p,x,y,x+w,y+h,edge);fill(p,x+border,y+border,x+w-border,y+h-border,fillColor);
    }
    private void centered(PoseStack p,String s,int x,int y,int color,int targetHeight){
        float factor=targetHeight/(float)font.lineHeight;p.pushPose();p.translate(x,y,0);p.scale(factor,factor,1);
        drawCenteredString(p,font,s,0,0,color);p.popPose();
    }
    @Override public boolean mouseClicked(double mouseX,double mouseY,int button){
        if(button==0){
            float x=(float)((mouseX-offsetX)/scale),y=(float)((mouseY-offsetY)/scale);
            for(int i=0;i<3;i++){int top=150+i*105;if(x>=42&&x<=360&&y>=top-6&&y<=top+98){selectedClass=i;return true;}}
            if(x>=350&&x<=674&&y>=500&&y<=562){CharacterNetwork.sendToServer(new CreateCharacterC2S(IDS[selectedClass]));return true;}
        }
        return super.mouseClicked(mouseX,mouseY,button);
    }
    @Override public boolean isPauseScreen(){return false;}
}
