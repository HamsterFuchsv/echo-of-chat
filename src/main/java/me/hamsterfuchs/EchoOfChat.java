package me.hamsterfuchs.echoofchat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * EchoOfChat Main Entry Point
 * Registers event listeners for chat interception and tick events.
 */
public class EchoOfChat implements ClientModInitializer {

    public static final String MOD_ID = "echo_of_chat";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static ChatProcessor chatProcessor;
    private static EchoRenderer renderer;
    private static ModConfig config;
    private static EchoOfChat instance;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initializing Echo of Chat for Minecraft 1.21.4");

        instance = this;

        // Initialize config
        config = ModConfig.getInstance();

        // Initialize chat processor
        chatProcessor = new ChatProcessor();

        // Initialize renderer
        renderer = new EchoRenderer();

        // Register event listeners
        registerEventListeners();

        // Register HUD rendering (CRITICAL!)
        HudRenderCallback.EVENT.register(new HudRenderCallback() {
            @Override
            public void onHudRender(net.minecraft.client.gui.DrawContext drawContext, float tickDelta) {
                DialogueMessage currentMessage = chatProcessor.getCurrentMessage();
                if (currentMessage != null) {
                    renderer.render(drawContext, currentMessage, tickDelta);
                }
            }
        });

        LOGGER.info("Echo of Chat initialized successfully!");
    }

    private void registerEventListeners() {
        // Intercept incoming chat messages
        ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, receptionTimestamp) -> {
            // Only process if mod is enabled
            if (!config.isModEnabled()) {
                return;
            }

            String messageText = message.getString();
            LOGGER.debug("Intercepted chat: {}", messageText);

            // Pass to chat processor
            chatProcessor.processMessage(messageText, sender);
        });

        // Register client tick event for rendering & animation updates
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!config.isModEnabled() || client.player == null) {
                return;
            }

            // Update dialogue animations and queue
            chatProcessor.tick();
        });
    }

    public static EchoOfChat getInstance() {
        return instance;
    }

    /**
     * Get the chat processor instance
     */
    public static ChatProcessor getChatProcessor() {
        return chatProcessor;
    }

    /**
     * Get the renderer instance
     */
    public static EchoRenderer getRenderer() {
        return renderer;
    }

    /**
     * Get the mod config instance
     */
    public static ModConfig getConfig() {
        return config;
    }
}