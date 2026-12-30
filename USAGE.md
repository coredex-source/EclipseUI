# Using EclipseUI in Your Mod

This guide covers EclipseUI for Minecraft 1.21.1 on Fabric and NeoForge. Both require Java 21. The Java examples use official Mojang mappings; Fabric projects using Yarn should adapt the Minecraft class names to their mappings.

## Table of Contents
- [Adding the Dependency](#adding-the-dependency)
- [Basic Usage](#basic-usage)
- [Advanced Examples](#advanced-examples)
- [Available Widgets](#available-widgets)
- [HUD Editor](#hud-editor)

## Adding the Dependency

EclipseUI is distributed as one library JAR per loader. Each JAR contains the UI, core utilities, and platform support. Choose the 1.21.1 release for your loader.

#### Step 1: Add the repository

In your `build.gradle` or `build.gradle.kts`, add the Modrinth Maven repository:

```groovy
repositories {
    maven { url = "https://api.modrinth.com/maven" }
}
```

#### Step 2: Add the dependency

```groovy
dependencies {
    // Fabric, using Loom
    modImplementation "maven.modrinth:eclipseui:${project.eclipseUiVersion}"

    // Optional: bundle the library with your Fabric mod
    include "maven.modrinth:eclipseui:${project.eclipseUiVersion}"
}
```

For NeoForge with ModDevGradle, use:

```groovy
dependencies {
    implementation "maven.modrinth:eclipseui:${project.eclipseUiVersion}"
}
```

Set `eclipseUiVersion` in `gradle.properties` to the exact Modrinth version ID or version number for the chosen 1.21.1 loader release. Local builds use the mod versions `1.0.5+mc1.21.1-fabric` and `1.0.5+mc1.21.1-neoforge`; publishing a release to Modrinth is a separate step. For local Maven development, run `./gradlew publishToMavenLocal`, add `mavenLocal()` to your repositories, and use:

```groovy
// Fabric
modImplementation "com.github.coredex-source:EclipseUI-fabric:1.0.5+mc1.21.1-fabric"
// NeoForge
implementation "com.github.coredex-source:EclipseUI-neoforge:1.0.5+mc1.21.1-neoforge"
```

### Manual Installation

You can also download the JAR directly from [GitHub Releases](https://github.com/coredex-source/EclipseUI/releases) or the workflow artifacts:

| Loader | File |
|--------|------|
| Fabric | `EclipseUI-fabric-1.0.5-fabric-1.21.1.jar` |
| NeoForge | `EclipseUI-neoforge-1.0.5-neoforge-1.21.1.jar` |

## Basic Usage

### Creating a Simple Config Screen

```java
import dev.eclipseui.EclipseUI;
import dev.eclipseui.api.Theme;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MyModConfig {
    public static boolean enableFeature = true;
    public static int damageMultiplier = 10;
    public static String playerName = "Steve";
    
    public static Screen createConfigScreen(Screen parent) {
        return EclipseUI.configScreen()
            .title(Component.literal("My Mod Configuration"))
            .parent(parent)
            .theme(Theme.MODERN)  // or Theme.FAITHFUL
            .category(cat -> cat
                .name(Component.literal("General Settings"))
                .toggle(toggle -> toggle
                    .name(Component.literal("Enable Feature"))
                    .description(Component.literal("Enables the main feature"))
                    .binding(() -> enableFeature, v -> enableFeature = v)
                    .defaultValue(true)
                )
                .slider(slider -> slider
                    .name(Component.literal("Damage Multiplier"))
                    .range(1, 100, 1)
                    .bindingInt(() -> damageMultiplier, v -> damageMultiplier = v)
                    .defaultValue(10)
                )
                .textInput(field -> field
                    .name(Component.literal("Player Name"))
                    .binding(() -> playerName, v -> playerName = v)
                    .defaultValue("Steve")
                )
            )
            .build();
    }
}
```

### ModMenu Integration (Fabric only)

For Fabric mods, you can integrate with ModMenu:

```java
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class MyModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return MyModConfig::createConfigScreen;
    }
}
```

Don't forget to register it in your `fabric.mod.json`:

```json
{
  "entrypoints": {
    "modmenu": [
      "com.example.mymod.MyModMenuIntegration"
    ]
  }
}
```

### Config Screen Registration (NeoForge)

Register your config screen from your client mod entry point:

```java
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = "mymod", dist = Dist.CLIENT)
public class MyModClient {
    public MyModClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class,
            (modContainer, parent) -> MyModConfig.createConfigScreen(parent));
    }
}
```

## Advanced Examples

### Multiple Categories with Different Widgets

```java
public static Screen createAdvancedConfigScreen(Screen parent) {
    return EclipseUI.configScreen()
        .title(Component.literal("Advanced Configuration"))
        .parent(parent)
        .theme(Theme.MODERN)
        
        // Gameplay Category
        .category(cat -> cat
            .name(Component.literal("Gameplay"))
            .description(Component.literal("Game mechanics settings"))
            
            .toggle(t -> t
                .name(Component.literal("PvP Enabled"))
                .binding(() -> Config.pvpEnabled, v -> Config.pvpEnabled = v)
                .defaultValue(false)
            )
            .slider(s -> s
                .name(Component.literal("Difficulty Scale"))
                .range(0.5, 2.0, 0.1)
                .bindingDouble(() -> Config.difficultyScale, v -> Config.difficultyScale = v)
                .defaultValue(1.0)
            )
        )
        
        // Visual Category
        .category(cat -> cat
            .name(Component.literal("Visual"))
            .description(Component.literal("Visual appearance settings"))
            
            .separator()
            .label(Component.literal("§lColors"))
            
            .colorPicker(c -> c
                .name(Component.literal("Primary Color"))
                .binding(() -> Config.primaryColor, v -> Config.primaryColor = v)
                .defaultValue(0xFF5555FF)
                .allowAlpha(false)
            )
            .colorPicker(c -> c
                .name(Component.literal("Accent Color"))
                .binding(() -> Config.accentColor, v -> Config.accentColor = v)
                .defaultValue(0x80FF5555)
                .allowAlpha(true)
                .presets(0xFFFF0000, 0xFF00FF00, 0xFF0000FF)
            )
        )
        
        // Audio Category
        .category(cat -> cat
            .name(Component.literal("Audio"))
            .description(Component.literal("Sound settings"))
            
            .slider(s -> s
                .name(Component.literal("Master Volume"))
                .range(0, 100, 1)
                .bindingInt(() -> Config.masterVolume, v -> Config.masterVolume = v)
                .defaultValue(80)
                .suffix("%")
            )
            
            .<SoundMode>dropdown(d -> d
                .name(Component.literal("Sound Mode"))
                .enumClass(SoundMode.class)
                .binding(() -> Config.soundMode, v -> Config.soundMode = v)
                .defaultValue(SoundMode.STEREO)
            )
        )
        
        .build();
}
```

### Using with a Config File

Here's an example integrating with a simple JSON config:

```java
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = Path.of("config/mymod.json");
    
    public static Config config = new Config();
    
    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                config = GSON.fromJson(reader, Config.class);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    
    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static Screen createConfigScreen(Screen parent) {
        return EclipseUI.configScreen()
            .title(Component.literal("My Mod Config"))
            .parent(parent)
            .theme(Theme.FAITHFUL)
            .onSave(() -> save())  // Save config when user clicks save
            .category(cat -> cat
                .name(Component.literal("Settings"))
                .toggle(t -> t
                    .name(Component.literal("Feature Enabled"))
                    .binding(() -> config.featureEnabled, v -> config.featureEnabled = v)
                    .defaultValue(true)
                )
                .slider(s -> s
                    .name(Component.literal("Speed"))
                    .range(1, 10, 1)
                    .bindingInt(() -> config.speed, v -> config.speed = v)
                    .defaultValue(5)
                )
            )
            .build();
    }
    
    public static class Config {
        public boolean featureEnabled = true;
        public int speed = 5;
    }
}
```

## Available Widgets

### Toggle
Boolean on/off switch
```java
.toggle(t -> t
    .name(Component.literal("Enable Feature"))
    .description(Component.literal("Description shown on hover"))
    .binding(() -> value, v -> value = v)
    .defaultValue(true)
    .onText(Component.literal("ON"))    // Custom on text
    .offText(Component.literal("OFF"))  // Custom off text
    .requiresRestart(true)              // Show restart warning
)
```

### Slider
Numeric value selector with range
```java
// Integer slider
.slider(s -> s
    .name(Component.literal("Count"))
    .range(0, 100, 1)
    .bindingInt(() -> count, v -> count = v)
    .defaultValue(50)
    .suffix("%")  // Add suffix to displayed value
)

// Double slider
.slider(s -> s
    .name(Component.literal("Multiplier"))
    .range(0.0, 5.0, 0.1)
    .bindingDouble(() -> multiplier, v -> multiplier = v)
    .defaultValue(1.0)
    .percentageFormat()  // Display as percentage (1.0 = 100%)
)
```

### Text Input
String input field
```java
.textInput(f -> f
    .name(Component.literal("Server Name"))
    .binding(() -> serverName, v -> serverName = v)
    .defaultValue("My Server")
    .maxLength(64)
    .placeholder(Component.literal("Enter name..."))
)
```

### Dropdown
Selection from enum options
```java
.<MyEnum>dropdown(d -> d
    .name(Component.literal("Difficulty"))
    .enumClass(MyEnum.class)
    .binding(() -> difficulty, v -> difficulty = v)
    .defaultValue(MyEnum.NORMAL)
    .formatter(val -> Component.literal(val.getDisplayName()))  // Custom formatting
)
```

### Color Picker
Color selection widget (ARGB format)
```java
.colorPicker(c -> c
    .name(Component.literal("Theme Color"))
    .binding(() -> color, v -> color = v)
    .defaultValue(0xFFFFFFFF)  // White
    .allowAlpha(true)          // Enable transparency
    .presets(                  // Preset color buttons
        0xFFFF0000, 0xFF00FF00, 0xFF0000FF,
        0xFFFFFF00, 0xFFFF00FF, 0xFF00FFFF
    )
)
```

### Button
Runs an action or opens another screen
```java
.button(b -> b
    .name(Component.literal("HUD Layout"))
    .text(Component.literal("Edit"))
    .opensScreen(parent -> createHudEditor(parent)) // or .onClick(screen -> ...)
)
```

### Separator
Visual divider between options
```java
.separator()
```

### Label
Section header or text label
```java
.label(Component.literal("§lSection Title"))
.label(Component.literal("§7Muted description text"))
```

## HUD Editor

A screen where players drag your HUD elements to where they want them. Elements snap to the screen and to each other, and can be resized by scrolling.

Store a `HudPlacement` for each element in your config. It holds an anchor, an offset and a scale, so elements stay in place when the window or GUI scale changes. Gson can read and write it as is.

```java
public HudPlacement clock = HudPlacement.of(HudAnchor.TOP_RIGHT, -4, 4);
```

Create the editor, for example from a [button](#button) in your config screen:

```java
public static Screen createHudEditor(Screen parent) {
    return EclipseUI.hudEditor()
        .parent(parent)
        .onSave(config::save)
        .element(e -> e
            .name(Component.literal("Clock"))
            .size(40, 8)
            .preview(graphics -> renderClock(graphics, "12:00"))
            .binding(() -> config.clock, v -> config.clock = v)
            .defaultValue(HudPlacement.of(HudAnchor.TOP_RIGHT, -4, 4))
            .scaleRange(0.5f, 2f, 0.25f) // optional, the size is fixed without it
        )
        .build();
}
```

Draw the element in game with the same placement. Your renderer always draws at (0, 0), the position and scale are already applied:

```java
if (!EclipseUI.isHudEditorOpen()) { // the editor draws its own previews
    config.clock.render(graphics, 40, 8, g -> renderClock(g, currentTime()));
}
```

The editor can be opened from the main menu, where there is no player, so use example data for the preview. To show an item, create it with `PreviewItems`. This keeps your code working on newer Minecraft versions, where a plain `new ItemStack(...)` crashes on the main menu:

```java
ItemStack helmet = PreviewItems.of(Items.DIAMOND_HELMET);
helmet.set(DataComponents.MAX_DAMAGE, 100); // properties you need have to be set
helmet.set(DataComponents.DAMAGE, 25);
graphics.renderFakeItem(helmet, 0, 0);
graphics.renderItemDecorations(font, helmet, 0, 0);
```

### Following the vanilla HUD

For an element that belongs to something else on the screen, like a bar above the hearts, use `HudPlacement.auto()` as the default and tell the editor where that is:

```java
HudAutoPosition aboveHearts = (screenWidth, screenHeight, width, height) ->
    Dim2i.ofPosition(screenWidth / 2 - 91, screenHeight - 40 - height);

.autoPosition(aboveHearts)                                                 // in the editor
config.armor.render(graphics, 81, 9, aboveHearts, g -> renderArmor(g));    // in game
```

The element follows this position until the player drags it away. Dropping it back near the position attaches it again.

## Themes

EclipseUI comes with two built-in themes:

- **Theme.FAITHFUL** - Vanilla Minecraft style with classic widgets
- **Theme.MODERN** - Flat, modern design with smooth animations

Select a theme when building your config screen:
```java
.theme(Theme.MODERN)
```

## Building from Source

Clone the legacy branch and build both loader JARs using JDK 25 for Gradle. The library is compiled for Java 21, and Gradle resolves that toolchain automatically:

```bash
git clone --branch legacy-1.21.1 https://github.com/coredex-source/EclipseUI.git
cd EclipseUI
./gradlew buildAll
```

The library and source JARs are output to `bin/`:

- `bin/EclipseUI-fabric-1.0.5-fabric-1.21.1.jar`
- `bin/EclipseUI-neoforge-1.0.5-neoforge-1.21.1.jar`

Build one loader with `:1.21.1-fabric:buildAll` or `:1.21.1-neoforge:buildAll`.

The standalone test mods consume these local JARs. After building the library, run `cd testmod` and `./gradlew build`, then `./gradlew :fabric:runClient` or `./gradlew :neoforge:runClient`. Both expose the same sample configuration through their loader's mod list. If you change `mod_version`, update `testmod/gradle.properties` to match.

## Tips

1. **Keep categories focused** - Group related settings together
2. **Add descriptions** - Help users understand what each option does
3. **Use appropriate ranges** - For sliders, choose sensible min/max values
4. **Save the config** - Use `.onSave()` to write it to a file. Options change their value right away, and get the last saved value back if the player discards the changes
5. **Default values** - Always provide sensible defaults
6. **Use separators and labels** - Organize options visually

## Support

For issues, questions, or feature requests, visit the [GitHub repository](https://github.com/coredex-source/EclipseUI/issues).

## License

EclipseUI is licensed under the MIT License.
