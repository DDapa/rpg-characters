package dev.ddapa.rpg.characters.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import java.awt.*;
import java.awt.image.BufferedImage;

/** Original Adventure-Time-inspired cartoon art generated locally for the menu. */
public final class CharacterMenuArt {
    public static final ResourceLocation WORLD=id("world"), WARRIOR=id("warrior"), ARCHER=id("archer"), PRIEST=id("priest");
    private static boolean ready;
    private CharacterMenuArt(){}
    private static ResourceLocation id(String s){return new ResourceLocation("rpg_characters","menu/"+s);}
    public static void register(){
        if(ready)return;
        Minecraft m=Minecraft.getInstance();
        m.getTextureManager().register(WORLD,texture(world()));
        m.getTextureManager().register(WARRIOR,texture(hero(0)));
        m.getTextureManager().register(ARCHER,texture(hero(1)));
        m.getTextureManager().register(PRIEST,texture(hero(2)));
        ready=true;
    }
    private static DynamicTexture texture(BufferedImage image){
        net.minecraft.client.renderer.texture.DynamicTexture texture;
        NativeImage pixels=new NativeImage(NativeImage.Format.RGBA,image.getWidth(),image.getHeight(),false);
        for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++){
            int argb=image.getRGB(x,y);
            pixels.setPixelRGBA(x,y,NativeImage.combine((argb>>16)&255,(argb>>8)&255,argb&255,(argb>>>24)&255));
        }
        return new DynamicTexture(pixels);
    }
    private static BufferedImage img(int w,int h){return new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);}
    private static BufferedImage world(){
        BufferedImage b=img(1024,576);Graphics2D g=b.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0,0,new Color(94,198,239),0,576,new Color(190,232,224)));g.fillRect(0,0,1024,576);
        g.setColor(new Color(250,250,242));cloud(g,80,65);cloud(g,410,110);cloud(g,850,75);
        g.setColor(new Color(105,185,158));g.fillOval(-130,190,500,310);g.fillOval(260,240,480,280);g.fillOval(690,190,500,330);
        g.setColor(new Color(126,199,112));g.fillRect(0,390,1024,186);
        g.setColor(new Color(93,173,105));for(int x=0;x<1024;x+=64)g.fillRect(x,425,32,151);
        g.setColor(new Color(91,188,218));g.fillOval(700,430,420,100);g.fillOval(810,450,300,90);
        g.setColor(new Color(235,211,182));g.fillRect(870,145,100,95);g.setColor(new Color(163,119,174));g.fillPolygon(new int[]{860,890,920,950,980},new int[]{145,95,145,90,145},5);
        g.setColor(new Color(58,54,59));g.setStroke(new BasicStroke(5));g.drawRect(870,145,100,95);
        tree(g,45,245);tree(g,790,290);tree(g,965,300);g.dispose();return b;
    }
    private static void cloud(Graphics2D g,int x,int y){g.fillOval(x,y+15,85,35);g.fillOval(x+20,y,55,48);g.fillOval(x+50,y+12,65,35);}
    private static void tree(Graphics2D g,int x,int y){g.setColor(new Color(113,84,65));g.fillRect(x+24,y+35,24,90);g.setColor(new Color(66,157,103));g.fillRoundRect(x,y,78,65,20,20);g.setColor(new Color(49,93,67));g.setStroke(new BasicStroke(4));g.drawRoundRect(x,y,78,65,20,20);}
    private static BufferedImage hero(int type){
        BufferedImage b=img(300,360);Graphics2D g=b.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(255,244,206,210));g.fillOval(22,8,256,256);
        Color outfit=type==0?new Color(76,91,111):type==1?new Color(58,126,69):new Color(222,224,225);
        Color accent=type==0?new Color(177,54,57):type==1?new Color(39,87,46):new Color(70,151,213);
        g.setColor(accent);g.fillPolygon(new int[]{90,210,235,65},new int[]{145,145,300,300},4);
        g.setColor(new Color(66,62,65));g.fillRoundRect(94,245,48,82,12,12);g.fillRoundRect(158,245,48,82,12,12);
        g.setColor(new Color(75,55,45));g.fillRoundRect(87,310,60,28,8,8);g.fillRoundRect(151,310,60,28,8,8);
        g.setColor(outfit);g.fillRoundRect(78,125,145,145,28,28);g.setColor(new Color(48,43,44));g.setStroke(new BasicStroke(6));g.drawRoundRect(78,125,145,145,28,28);
        g.setColor(new Color(235,166,125));g.fillRoundRect(92,35,118,112,25,25);
        g.setColor(type==1?new Color(43,111,53):type==2?new Color(232,232,226):new Color(91,57,43));g.fillRoundRect(82,25,138,55,28,28);g.fillRect(82,55,24,55);g.fillRect(196,55,24,55);
        g.setColor(Color.BLACK);g.fillOval(124,88,10,14);g.fillOval(169,88,10,14);g.setColor(new Color(154,75,67));g.drawArc(139,103,30,18,200,140);
        g.setColor(outfit);g.fillRoundRect(55,145,38,100,15,15);g.fillRoundRect(210,145,38,100,15,15);g.setColor(new Color(235,166,125));g.fillOval(58,225,32,32);g.fillOval(209,225,32,32);
        if(type==0){g.setColor(new Color(83,86,92));g.setStroke(new BasicStroke(9));g.drawLine(236,245,275,150);g.setColor(new Color(202,214,224));g.setStroke(new BasicStroke(5));g.drawLine(275,150,289,122);}
        else if(type==1){g.setColor(new Color(119,78,42));g.setStroke(new BasicStroke(8));g.drawArc(210,110,80,150,-90,180);g.setStroke(new BasicStroke(2));g.drawLine(250,110,250,260);}
        else{g.setColor(new Color(113,78,52));g.setStroke(new BasicStroke(9));g.drawLine(238,250,238,95);g.setColor(new Color(55,176,230));g.fillOval(216,68,45,45);g.setColor(Color.WHITE);g.drawOval(216,68,45,45);}
        g.dispose();return b;
    }
}