package dev.ddapa.rpg.characters;

import dev.ddapa.rpg.characters.command.CharacterCommand;
import dev.ddapa.rpg.characters.network.CharacterNetwork;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@Mod(RpgCharactersMod.MOD_ID)
public final class RpgCharactersMod {
    public static final String MOD_ID = "rpg_characters";
    public RpgCharactersMod() {
        CharacterNetwork.register();
        MinecraftForge.EVENT_BUS.register(this);
    }
    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        CharacterCommand.register(event.getDispatcher());
    }
}
