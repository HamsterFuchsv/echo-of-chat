package me.hamsterfuchs.echoofchat;

import net.minecraft.sound.SoundEvents;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * DialogueMessage: Data class representing a single dialogue with typewriter effect.
 * 
 * TYPEWRITER ANIMATION IMPLEMENTATION:
 * - Characters appear one-by-one (configurable speed)
 * - Sound plays for each character (SoundEvents.UI_BUTTON_CLICK at pitch 1.5f)
 * - Automatic fade-out after display duration
 * 
 * Manages:
 * - Text content and speaker name
 * - Typewriter character-by-character display
 * - Display duration and fading
 * - Sound triggers for typewriter effect
 */
public class DialogueMessage {

    private static final Logger LOGGER = LoggerFactory.getLogger("EchoOfChat/Message");

    private final String fullText;
    private final String speaker;

    // ==================== TYPEWRITER STATE ====================
    private int displayedCharacters = 0;        // How many characters have been shown
    private int ticksSinceLastChar = 0;         // Ticks since last character appeared
    private static final int TICKS_PER_CHAR = 2; // Character appears every 2 ticks (0.1 seconds at 20 TPS)

    // ==================== DISPLAY DURATION ====================
    private int ticksDisplayed = 0;                              // How long the message has been visible
    private static final int MIN_DISPLAY_TICKS = 20;             // Minimum 1 second before auto-advancing
    private int calculatedDisplayTime;                           // Based on text length

    // ==================== FADE-OUT PHASE ====================
    private boolean isFadingOut = false;                         // Is the message fading out?
    private int fadeOutTicks = 0;                                // Ticks spent fading out
    private static final int FADE_OUT_DURATION = 10;             // 0.5 seconds fade

    public DialogueMessage(String text, String speaker) {
        this.fullText = text;
        this.speaker = speaker;

        // Calculate display time: base time + 2 ticks per character
        // This ensures longer messages stay visible longer
        this.calculatedDisplayTime = MIN_DISPLAY_TICKS + (text.length() * 2);

        LOGGER.debug("Created DialogueMessage: {} (length: {}, display_time: {})",
                speaker, text.length(), calculatedDisplayTime);
    }

    /**
     * Update typewriter effect (called every client tick - 20 ticks per second)
     * 
     * ANIMATION PHASES:
     * Phase 1: Typewriter - Characters appear one-by-one (with sound)
     * Phase 2: Display - All characters shown, waiting for fade
     * Phase 3: Fade-out - Opacity decreases to 0
     */
    public void tick() {
        // ==================== PHASE 1: TYPEWRITER EFFECT ====================
        if (displayedCharacters < fullText.length()) {
            ticksSinceLastChar++;

            // Time to reveal next character?
            if (ticksSinceLastChar >= TICKS_PER_CHAR) {
                displayedCharacters++;
                ticksSinceLastChar = 0;

                // AUDIO FEEDBACK: Play typewriter sound for each character
                playTypewriterSound();

                LOGGER.debug("Typewriter: Revealed character {} of {}",
                        displayedCharacters, fullText.length());
            }
            // Reset display timer while typing
            ticksDisplayed = 0;
        } else {
            // ==================== PHASE 2: DISPLAY ====================
            // All characters displayed, wait before fade
            ticksDisplayed++;

            if (ticksDisplayed >= calculatedDisplayTime && !isFadingOut) {
                isFadingOut = true;
                LOGGER.debug("Starting fade-out for message from {}", speaker);
            }
        }

        // ==================== PHASE 3: FADE-OUT ====================
        if (isFadingOut) {
            fadeOutTicks++;
        }
    }

    /**
     * AUDIO FEEDBACK IMPLEMENTATION:
     * Plays SoundEvents.UI_BUTTON_CLICK at pitch 1.5f for each character
     * This creates the classic "typewriter" clicking sound effect
     */
    private void playTypewriterSound() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.player.getWorld() != null) {
            // SoundEvents.UI_BUTTON_CLICK is the base click sound
            // Pitch 1.5f makes it higher-pitched (more "clicky")
            client.player.playSound(SoundEvents.UI_BUTTON_CLICK, 1.0f, 1.5f);
            LOGGER.debug("Typewriter sound played (pitch: 1.5f)");
        }
    }

    /**
     * Get the currently visible text (up to displayedCharacters)
     * This is used by the renderer to display only the "typed" portion
     */
    public String getVisibleText() {
        return fullText.substring(0, Math.min(displayedCharacters, fullText.length()));
    }

    /**
     * Get the full text (for reference)
     */
    public String getFullText() {
        return fullText;
    }

    /**
     * Get the speaker name
     */
    public String getSpeaker() {
        return speaker;
    }

    /**
     * Get the fade opacity (0.0 = transparent, 1.0 = fully opaque)
     * Used by renderer to create fade-out effect
     */
    public float getFadeOpacity() {
        if (!isFadingOut) {
            return 1.0f; // Fully opaque during typewriter and display phases
        }
        // Linear interpolation from 1.0 to 0.0 during fade-out
        return 1.0f - (fadeOutTicks / (float) FADE_OUT_DURATION);
    }

    /**
     * Check if this message has completed (typed and faded out)
     * Returns true when the message is ready to be removed from the queue
     */
    public boolean isComplete() {
        return isFadingOut && fadeOutTicks >= FADE_OUT_DURATION;
    }

    /**
     * Check if all characters have been displayed (typing is done)
     */
    public boolean isTypingComplete() {
        return displayedCharacters >= fullText.length();
    }

    /**
     * Get typewriter progress as a percentage (0.0 to 1.0)
     * Useful for progress indicators or animations
     */
    public float getTypingProgress() {
        return Math.min(1.0f, displayedCharacters / (float) fullText.length());
    }
}