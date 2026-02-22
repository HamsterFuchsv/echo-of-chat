package me.hamsterfuchs.echoofchat;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * ModConfig: Configuration system using Cloth Config API
 * Provides in-game settings for Echo of Chat
 */
public class ModConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger("EchoOfChat/Config");
    private static ModConfig instance;

    // Configuration options
    private boolean modEnabled = true;
    private float dialogueOpacity = 1.0f;
    private float textScale = 1.0f;
    private boolean enablePortrait = true;
    private boolean enableTypewriterSound = true;
    private float typewriterVolume = 1.0f;
    private int typewriterSpeed = 2; // Ticks per character
    private boolean autoStreamOnJoin = true;

    private ModConfig() {
        LOGGER.info("ModConfig initialized");
    }

    public static ModConfig getInstance() {
        if (instance == null) {
            instance = new ModConfig();
        }
        return instance;
    }

    /**
     * Build the Cloth Config screen for this mod
     */
    public static net.minecraft.client.gui.screen.Screen buildConfigScreen(net.minecraft.client.gui.screen.Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Text.literal("Echo of Chat - Settings"))
                .setSavingRunnable(ModConfig.getInstance()::save);

        ModConfig config = getInstance();
        ConfigEntryBuilder entryBuilder = builder.entryBuilder();

        // Create "General" category
        ConfigCategory general = builder.getOrCreateCategory(Text.literal("General"));
        general.addEntry(entryBuilder.startBooleanToggle(Text.literal("Mod Enabled"), config.modEnabled)
                .setDefaultValue(true)
                .setSaveConsumer(v -> config.modEnabled = v)
                .build());

        general.addEntry(entryBuilder.startFloatField(Text.literal("Dialogue Opacity"), config.dialogueOpacity)
                .setDefaultValue(1.0f)
                .setMin(0.0f)
                .setMax(1.0f)
                .setSaveConsumer(v -> config.dialogueOpacity = v)
                .build());

        general.addEntry(entryBuilder.startFloatField(Text.literal("Text Scale"), config.textScale)
                .setDefaultValue(1.0f)
                .setMin(0.5f)
                .setMax(2.0f)
                .setSaveConsumer(v -> config.textScale = v)
                .build());

        // Create "Rendering" category
        ConfigCategory rendering = builder.getOrCreateCategory(Text.literal("Rendering"));
        rendering.addEntry(entryBuilder.startBooleanToggle(Text.literal("Show Portrait"), config.enablePortrait)
                .setDefaultValue(true)
                .setSaveConsumer(v -> config.enablePortrait = v)
                .build());

        // Create "Sound" category
        ConfigCategory sound = builder.getOrCreateCategory(Text.literal("Sound"));
        sound.addEntry(entryBuilder.startBooleanToggle(Text.literal("Typewriter Sound"), config.enableTypewriterSound)
                .setDefaultValue(true)
                .setSaveConsumer(v -> config.enableTypewriterSound = v)
                .build());

        sound.addEntry(entryBuilder.startFloatField(Text.literal("Sound Volume"), config.typewriterVolume)
                .setDefaultValue(1.0f)
                .setMin(0.0f)
                .setMax(1.0f)
                .setSaveConsumer(v -> config.typewriterVolume = v)
                .build());

        sound.addEntry(entryBuilder.startIntField(Text.literal("Typewriter Speed (ticks/char)"), config.typewriterSpeed)
                .setDefaultValue(2)
                .setMin(1)
                .setMax(10)
                .setSaveConsumer(v -> config.typewriterSpeed = v)
                .build());

        // Create "Wynncraft" category
        ConfigCategory wynncraft = builder.getOrCreateCategory(Text.literal("Wynncraft"));
        wynncraft.addEntry(entryBuilder.startBooleanToggle(Text.literal("Auto /stream on Join"), config.autoStreamOnJoin)
                .setDefaultValue(true)
                .setSaveConsumer(v -> config.autoStreamOnJoin = v)
                .build());

        return builder.build();
    }

    // Getters
    public boolean isModEnabled() { return modEnabled; }
    public float getDialogueOpacity() { return dialogueOpacity; }
    public float getTextScale() { return textScale; }
    public boolean isPortraitEnabled() { return enablePortrait; }
    public boolean isTypewriterSoundEnabled() { return enableTypewriterSound; }
    public float getTypewriterVolume() { return typewriterVolume; }
    public int getTypewriterSpeed() { return typewriterSpeed; }
    public boolean isAutoStreamEnabled() { return autoStreamOnJoin; }

    // Setters
    public void setModEnabled(boolean value) { modEnabled = value; }
    public void setDialogueOpacity(float value) { dialogueOpacity = value; }
    public void setTextScale(float value) { textScale = value; }
    public void setPortraitEnabled(boolean value) { enablePortrait = value; }
    public void setTypewriterSoundEnabled(boolean value) { enableTypewriterSound = value; }
    public void setTypewriterVolume(float value) { typewriterVolume = value; }
    public void setTypewriterSpeed(int value) { typewriterSpeed = value; }
    public void setAutoStreamEnabled(boolean value) { autoStreamOnJoin = value; }

    /**
     * Save configuration to disk (TODO: Implement persistence with JSON/TOML)
     */
    public void save() {
        LOGGER.info("Saving configuration");
        // TODO: Serialize to JSON or TOML file in .minecraft/config/echo_of_chat/
    }
}