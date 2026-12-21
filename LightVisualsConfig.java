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
    public static boolean showPing = true;
    public static boolean showWaypoint = true;
    public static boolean waypointSet = false;
    public static int waypointX;
    public static int waypointY;
    public static int waypointZ;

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
        showPing = Boolean.parseBoolean(p.getProperty("units.ping", "true"));
        showWaypoint = Boolean.parseBoolean(p.getProperty("markers.showWaypoint", "true"));
        waypointSet = Boolean.parseBoolean(p.getProperty("markers.waypointSet", "false"));
        waypointX = Integer.parseInt(p.getProperty("markers.x", "0"));
        waypointY = Integer.parseInt(p.getProperty("markers.y", "0"));
        waypointZ = Integer.parseInt(p.getProperty("markers.z", "0"));
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("hud.fps", Boolean.toString(showFps));
        p.setProperty("hud.coordinates", Boolean.toString(showCoordinates));
        p.setProperty("hud.clock", Boolean.toString(showClock));
        p.setProperty("visuals.crosshairDot", Boolean.toString(crosshairDot));
        p.setProperty("hud.compact", Boolean.toString(compactHud));
        p.setProperty("units.ping", Boolean.toString(showPing));
        p.setProperty("markers.showWaypoint", Boolean.toString(showWaypoint));
        p.setProperty("markers.waypointSet", Boolean.toString(waypointSet));
        p.setProperty("markers.x", Integer.toString(waypointX));
        p.setProperty("markers.y", Integer.toString(waypointY));
        p.setProperty("markers.z", Integer.toString(waypointZ));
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
        showPing = true;
        showWaypoint = true;
        waypointSet = false;
        waypointX = waypointY = waypointZ = 0;
        save();
    }
}
