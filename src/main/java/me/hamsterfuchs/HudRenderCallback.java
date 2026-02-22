package me.hamsterfuchs.echoofchat;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.gui.DrawContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * HudRenderCallback: Integrates EchoRenderer into the game's HUD rendering pipeline
 * 
 * This class registers the dialogue rendering with Fabric's HUD rendering event.
 * Without this, the dialogue would never actually be drawn on screen!
 */
public class HudRenderCallback implements HudRenderCallback {

    private static final Logger LOGGER = LoggerFactory.getLogger("EchoOfChat/HudRender");

    /**
     * Called every frame when the HUD is being rendered
     * This is where we draw the RPG dialogue plate
     */
    @Override
    public void onHudRender(DrawContext drawContext, float tickDelta) {
        EchoOfChat echoOfChat = EchoOfChat.getInstance();
        if (echoOfChat == null) {
            return;
        }

        DialogueMessage currentMessage = EchoOfChat.getChatProcessor().getCurrentMessage();
        if (currentMessage == null) {
            return; // Nothing to render
        }

        // Render the dialogue using EchoRenderer
        EchoOfChat.getRenderer().render(drawContext, currentMessage, tickDelta);
    }
}