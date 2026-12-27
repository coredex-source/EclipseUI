package dev.eclipseui.testmod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import dev.eclipseui.api.Theme;
import dev.eclipseui.api.hud.HudPlacement;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Example configuration class demonstrating all supported option types.
 */
public class TestModConfig {
    
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("eclipseui_testmod.json");
    
    private static TestModConfig INSTANCE = new TestModConfig();
    
    public static TestModConfig get() {
        return INSTANCE;
    }
    
    // General Settings
    public boolean enableMod = true;
    public boolean showNotifications = true;
    public boolean debugMode = false;
    public boolean experimentalFeatures = false;
    
    // Graphics Settings  
    public GraphicsQuality graphicsQuality = GraphicsQuality.MEDIUM;
    public int renderDistance = 12;
    public double brightness = 1.0;
    public boolean enableShaders = false;
    public boolean fancyParticles = true;
    public int maxFps = 60;
    
    // Audio Settings
    public int masterVolume = 100;
    public int musicVolume = 80;
    public int sfxVolume = 100;
    public boolean muteWhenUnfocused = false;
    public SoundMode soundMode = SoundMode.STEREO;
    
    // Appearance Settings
    public Theme theme = Theme.MODERN;
    public int primaryColor = 0xFF5555FF;
    public int secondaryColor = 0xFF55FF55;
    public int accentColor = 0xFFFF5555;
    public double uiScale = 1.0;
    public String customTitle = "TestMod";
    public HudPosition hudPosition = HudPosition.TOP_LEFT;
    
    // HUD Layout
    public HudPlacement coordinatesHud = TestHud.DEFAULT_COORDINATES;
    public HudPlacement armorHud = HudPlacement.auto();
    public HudPlacement durabilityHud = TestHud.DEFAULT_DURABILITY;
    
    // Gameplay Settings
    public GameDifficulty difficulty = GameDifficulty.NORMAL;
    public boolean autoSave = true;
    public int autoSaveInterval = 5;
    public boolean showTutorials = true;
    public double movementSpeed = 1.0;
    public boolean enablePvp = true;
    
    // Enums
    public enum GraphicsQuality {
        LOW("Low"), MEDIUM("Medium"), HIGH("High"), ULTRA("Ultra");
        private final String displayName;
        GraphicsQuality(String displayName) { this.displayName = displayName; }
        @Override public String toString() { return displayName; }
    }
    
    public enum SoundMode {
        MONO("Mono"), STEREO("Stereo"), SURROUND("Surround 5.1");
        private final String displayName;
        SoundMode(String displayName) { this.displayName = displayName; }
        @Override public String toString() { return displayName; }
    }
    
    public enum HudPosition {
        TOP_LEFT("Top Left"), TOP_RIGHT("Top Right"), BOTTOM_LEFT("Bottom Left"), 
        BOTTOM_RIGHT("Bottom Right"), CENTER("Center");
        private final String displayName;
        HudPosition(String displayName) { this.displayName = displayName; }
        @Override public String toString() { return displayName; }
    }
    
    public enum GameDifficulty {
        EASY("Easy"), NORMAL("Normal"), HARD("Hard"), NIGHTMARE("Nightmare");
        private final String displayName;
        GameDifficulty(String displayName) { this.displayName = displayName; }
        @Override public String toString() { return displayName; }
    }
    
    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
            System.out.println("[TestModConfig] Config saved!");
        } catch (IOException e) {
            System.err.println("[TestModConfig] Could not save " + FILE + ": " + e);
        }
    }
    
    public static void load() {
        if (!Files.exists(FILE)) {
            return;
        }
        try {
            TestModConfig loaded = GSON.fromJson(Files.readString(FILE), TestModConfig.class);
            if (loaded != null) {
                INSTANCE = loaded;
            }
            System.out.println("[TestModConfig] Config loaded!");
        } catch (IOException | JsonParseException e) {
            System.err.println("[TestModConfig] Could not load " + FILE + ": " + e);
        }
    }
}
