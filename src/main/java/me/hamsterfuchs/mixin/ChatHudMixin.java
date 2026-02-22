package me.hamsterfuchs.echoofchat.mixin;

import me.hamsterfuchs.echoofchat.EchoOfChat;
import net.minecraft.client.gui.hud.ChatHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.callback.CallbackInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * ChatHudMixin: Suppress vanilla chat rendering when RPG dialogue is active
 * 
 * VANILLA CHAT SUPPRESSION IMPLEMENTATION:
 * - Injects into ChatHud.render() method
 * - When a dialogue message is active, cancels vanilla chat rendering
 * - Allows custom RPG dialogue to take full precedence
 * 
 * This ensures:
 * 1. Only ONE chat display is visible at a time (RPG dialogue OR vanilla chat)
 * 2. RPG dialogue is immersive and clean
 * 3. Vanilla chat still works when not in dialogue mode
 */
@Mixin(ChatHud.class)
public class ChatHudMixin {

    private static final Logger LOGGER = LoggerFactory.getLogger("EchoOfChat/Mixin");

    /**
     * INJECTION POINT: ChatHud.render()
     * 
     * This method is called every frame when the chat is being rendered.
     * We inject at the HEAD (before any vanilla code runs) with cancellable = true
     * so we can prevent the vanilla chat from rendering.
     * 
     * METHOD: render(DrawContext, int, int, boolean)
     * The annotation @Inject with AT("HEAD") means:
     * - Execute this code BEFORE the original method runs
     * - cancellable = true means we can call ci.cancel() to skip original code
     */
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void onChatHudRender(CallbackInfo ci) {
        // Check if Echo of Chat has an active dialogue message
        if (EchoOfChat.getChatProcessor() != null &&
            EchoOfChat.getChatProcessor().getCurrentMessage() != null) {
            
            // CANCEL vanilla chat rendering
            // This prevents the default Minecraft chat HUD from drawing
            ci.cancel();
            
            LOGGER.debug("Vanilla chat suppressed - RPG dialogue is active");
            return;
        }

        // If no RPG dialogue is active, allow vanilla chat to render normally
        // (do nothing, let the original method proceed)
    }
}