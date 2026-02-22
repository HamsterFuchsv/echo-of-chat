package me.hamsterfuchs.echoofchat;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ChatProcessor: Handles message filtering, queue management, and regex cleaning.
 * Features:
 * - Wynncraft-specific filtering ([Lv. X] removal)
 * - Message queueing to prevent dialogue overlapping
 * - Speaker name extraction
 */
public class ChatProcessor {

    private static final Logger LOGGER = LoggerFactory.getLogger("EchoOfChat/Processor");

    // Regex pattern to match [Lv. X] in Wynncraft (e.g., "[Lv. 45]" or "[Lv. 99]")
    private static final Pattern WYNNCRAFT_LEVEL_PATTERN = Pattern.compile("\\[Lv\\.\\s*\\d+\\]\\s*");

    // Pattern to match numeric prefixes (e.g., "123. " or "1. ")
    private static final Pattern NUMERIC_PREFIX_PATTERN = Pattern.compile("^\\d+\\.\\s+");

    // Queue for dialogue messages
    private final List<DialogueMessage> messageQueue;

    // Currently displaying message
    private DialogueMessage currentMessage;

    // Cooldown to avoid duplicate messages within 100ms
    private long lastProcessedTime = 0;
    private static final long PROCESS_COOLDOWN_MS = 100;

    public ChatProcessor() {
        this.messageQueue = new ObjectArrayList<>();
        this.currentMessage = null;
    }

    /**
     * Process an incoming chat message
     */
    public void processMessage(String rawMessage, String sender) {
        // Apply cooldown to avoid spam
        long now = System.currentTimeMillis();
        if (now - lastProcessedTime < PROCESS_COOLDOWN_MS) {
            return;
        }
        lastProcessedTime = now;

        // Clean the message text
        String cleanedText = cleanMessage(rawMessage);
        String cleanedSender = cleanSpeaker(sender);

        // Don't queue empty messages
        if (cleanedText.isEmpty()) {
            return;
        }

        // Create dialogue message with typewriter effect
        DialogueMessage dialogue = new DialogueMessage(cleanedText, cleanedSender);
        messageQueue.add(dialogue);

        LOGGER.debug("Queued message from {}: {}", cleanedSender, cleanedText);
    }

    /**
     * Clean message text by removing Wynncraft-specific markers
     * 
     * WYNNCRAFT FILTERING IMPLEMENTATION:
     * - Removes [Lv. X] patterns where X is any digit (e.g., [Lv. 45], [Lv. 99])
     * - Removes numeric prefixes (e.g., "123. ", "1. ")
     * - Trims all whitespace
     */
    private String cleanMessage(String message) {
        if (message == null || message.isEmpty()) {
            return "";
        }

        // Step 1: Remove [Lv. X] patterns
        // Example: "Hi there [Lv. 75] warrior" -> "Hi there warrior"
        String cleaned = WYNNCRAFT_LEVEL_PATTERN.matcher(message).replaceAll("");

        // Step 2: Remove numeric prefixes
        // Example: "123. Hello world" -> "Hello world"
        cleaned = NUMERIC_PREFIX_PATTERN.matcher(cleaned).replaceAll("");

        // Step 3: Trim whitespace
        return cleaned.trim();
    }

    /**
     * Clean speaker name by removing Wynncraft markers
     * 
     * EXAMPLE:
     * - Input: "[Lv. 50] Merchant"
     * - Output: "Merchant"
     */
    private String cleanSpeaker(String speaker) {
        if (speaker == null || speaker.isEmpty()) {
            return "Unknown";
        }

        // Remove [Lv. X] patterns from speaker name
        String cleaned = WYNNCRAFT_LEVEL_PATTERN.matcher(speaker).replaceAll("");

        // Trim whitespace
        return cleaned.trim();
    }

    /**
     * Tick: Called every client tick to update animations and queue
     * Manages the message queue and transitions between messages
     */
    public void tick() {
        // If no message is currently displaying, grab the next one from the queue
        if (currentMessage == null && !messageQueue.isEmpty()) {
            currentMessage = messageQueue.remove(0);
            LOGGER.debug("Started displaying: {}", currentMessage.getSpeaker());
        }

        // Update current message's typewriter effect
        if (currentMessage != null) {
            currentMessage.tick();

            // If the message has finished (all characters shown and display time elapsed)
            if (currentMessage.isComplete()) {
                LOGGER.debug("Finished displaying message from {}", currentMessage.getSpeaker());
                currentMessage = null;
            }
        }
    }

    /**
     * Get the currently displaying message
     */
    public DialogueMessage getCurrentMessage() {
        return currentMessage;
    }

    /**
     * Get the message queue size (for debugging)
     */
    public int getQueueSize() {
        return messageQueue.size();
    }

    /**
     * Clear the entire queue and current message
     */
    public void clearQueue() {
        messageQueue.clear();
        currentMessage = null;
    }
}