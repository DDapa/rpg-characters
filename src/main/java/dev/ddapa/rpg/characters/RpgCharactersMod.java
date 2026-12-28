package dev.ddapa.rpg.characters;

import dev.ddapa.rpg.api.event.PlayerAuthenticatedEvent;
import dev.ddapa.rpg.characters.command.CharacterCommand;
import dev.ddapa.rpg.characters.network.CharacterNetwork;
import dev.ddapa.rpg.characters.server.CharacterLoginHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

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

    @SubscribeEvent
    public void onPlayerAuthenticated(PlayerAuthenticatedEvent event) {
        CharacterLoginHandler.onAuthenticated(event.getPlayer());
    }
}
