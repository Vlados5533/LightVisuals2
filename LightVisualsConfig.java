package lightvisuals;

import net.minecraft.client.Minecraft;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class LightVisualsConfig {
    public static boolean showFps = true;
    public static boolean showCoordinates = true;
    public static boolean showClock = false;
    public static boolean crosshairDot = false;
    public static boolean compactHud = true;

    private LightVisualsConfig() {}

    private static Path file() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config/lightvisuals.properties");
    }

    public static void load() {
        Properties p = new Properties();
        Path file = file();
        if (Files.exists(file)) {
            try (InputStream in = Files.newInputStream(file)) { p.load(in); }
            catch (IOException ignored) { }
        }
        showFps = Boolean.parseBoolean(p.getProperty("hud.fps", "true"));
        showCoordinates = Boolean.parseBoolean(p.getProperty("hud.coordinates", "true"));
        showClock = Boolean.parseBoolean(p.getProperty("hud.clock", "false"));
        crosshairDot = Boolean.parseBoolean(p.getProperty("visuals.crosshairDot", "false"));
        compactHud = Boolean.parseBoolean(p.getProperty("hud.compact", "true"));
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("hud.fps", Boolean.toString(showFps));
        p.setProperty("hud.coordinates", Boolean.toString(showCoordinates));
        p.setProperty("hud.clock", Boolean.toString(showClock));
        p.setProperty("visuals.crosshairDot", Boolean.toString(crosshairDot));
        p.setProperty("hud.compact", Boolean.toString(compactHud));
        try {
            Path file = file();
            Files.createDirectories(file.getParent());
            try (OutputStream out = Files.newOutputStream(file)) { p.store(out, "Light Visuals settings"); }
        } catch (IOException ignored) { }
    }

    public static void reset() {
        showFps = true;
        showCoordinates = true;
        showClock = false;
        crosshairDot = false;
        compactHud = true;
        save();
    }
}
