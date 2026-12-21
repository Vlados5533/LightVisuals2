package lightvisuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;

public final class LightVisualsScreen extends Screen {
    private static final int OUTER = 0xF00B1424;
    private static final int PANEL = 0xF0142438;
    private static final int CARD = 0xE91D3048;
    private static final int CYAN = 0xFF72E4F7;
    private static final int WHITE = 0xFFF2F8FF;
    private static final int MUTED = 0xFF9FB5CA;
    private static final String[] TABS = {"Visuals", "HUD", "Units", "Markers", "Friends", "Configs"};
    private String tab = "HUD";
    private int x, y, w, h;
    private final List<Button> dynamicButtons = new ArrayList<>();

    public LightVisualsScreen() { super(Component.literal("Light Visuals")); }

    @Override protected void init() {
        x = Math.max(12, (width - 620) / 2);
        y = Math.max(12, (height - 360) / 2);
        w = Math.min(620, width - 24);
        h = Math.min(360, height - 24);
        clearWidgets();
        dynamicButtons.clear();

        int navX = x + 18;
        int navY = y + 91;
        for (int i = 0; i < TABS.length; i++) {
            String name = TABS[i];
            addRenderableWidget(Button.builder(Component.literal(name), b -> {
                tab = name;
                init();
            }).bounds(navX, navY + i * 38, 132, 29).build());
        }

        addRenderableWidget(Button.builder(Component.literal("Close  ×"), b -> onClose())
                .bounds(x + w - 105, y + h - 39, 87, 25).build());
        buildTabContent();
    }

    private void buildTabContent() {
        int left = x + 174;
        int top = y + 101;
        switch (tab) {
            case "HUD" -> {
                addToggle("FPS Counter", "Live frames-per-second display", () -> LightVisualsConfig.showFps,
                        v -> LightVisualsConfig.showFps = v, left, top);
                addToggle("Coordinates", "Your current XYZ position", () -> LightVisualsConfig.showCoordinates,
                        v -> LightVisualsConfig.showCoordinates = v, left, top + 66);
                addToggle("Clock", "Local real-world time", () -> LightVisualsConfig.showClock,
                        v -> LightVisualsConfig.showClock = v, left + 205, top);
                addToggle("Compact HUD", "Smaller translucent HUD panels", () -> LightVisualsConfig.compactHud,
                        v -> LightVisualsConfig.compactHud = v, left + 205, top + 66);
            }
            case "Visuals" -> addToggle("Crosshair Dot", "Small cyan center indicator", () -> LightVisualsConfig.crosshairDot,
                    v -> LightVisualsConfig.crosshairDot = v, left, top);
            case "Units" -> addInfoCard("UTILITY MODULES", "More client-side counters and indicators are planned for a future update.", left, top);
            case "Markers" -> addInfoCard("WORLD MARKERS", "Marker creation and waypoint management are coming soon.", left, top);
            case "Friends" -> addInfoCard("FRIEND LIST", "A local friend list is planned for a future update.", left, top);
            case "Configs" -> {
                addInfoCard("PROFILE SETTINGS", "Your toggles are saved in config/lightvisuals.properties.", left, top);
                addRenderableWidget(Button.builder(Component.literal("Save Config"), b -> LightVisualsConfig.save())
                        .bounds(left, top + 104, 150, 30).build());
                addRenderableWidget(Button.builder(Component.literal("Reset Defaults"), b -> { LightVisualsConfig.reset(); init(); })
                        .bounds(left + 164, top + 104, 150, 30).build());
            }
        }
    }

    private void addToggle(String title, String description, java.util.function.BooleanSupplier getter,
                           java.util.function.Consumer<Boolean> setter, int bx, int by) {
        addRenderableWidget(Button.builder(Component.literal(title + (getter.getAsBoolean() ? "  ON" : "  OFF")), b -> {
            setter.accept(!getter.getAsBoolean());
            LightVisualsConfig.save();
            init();
        }).bounds(bx, by, 174, 30).build());
    }

    private void addInfoCard(String title, String description, int bx, int by) {
        // The card itself is drawn in render(); this method intentionally adds no inert controls.
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        renderBackground(g, mouseX, mouseY, delta);
        g.fill(0, 0, width, height, 0x99040A13);
        drawSnow(g);
        g.fill(x, y, x + w, y + h, OUTER);
        g.fill(x, y, x + w, y + 3, CYAN);
        g.fill(x + 9, y + 9, x + w - 9, y + h - 9, PANEL);
        g.fill(x + 16, y + 77, x + 158, y + h - 50, 0xFF102238);
        g.fill(x + 170, y + 77, x + w - 17, y + h - 50, 0xFF102238);
        g.drawString(font, "LIGHT VISUALS", x + 20, y + 22, CYAN, false);
        g.drawString(font, "WINTER CLIENT  /  1.2.0", x + 21, y + 43, MUTED, false);
        g.drawString(font, "CLIENT MENU", x + 20, y + 65, 0xFF64839F, false);
        g.drawString(font, tab.toUpperCase(), x + 184, y + 84, WHITE, false);

        // News panel in the top-right corner.
        int nx = x + w - 222;
        int ny = y + 17;
        g.fill(nx, ny, x + w - 18, ny + 48, CARD);
        g.fill(nx, ny, nx + 3, ny + 48, CYAN);
        g.drawString(font, "NEWS", nx + 12, ny + 7, CYAN, false);
        g.drawString(font, "v1.2.0  •  Right Shift menu", nx + 12, ny + 21, WHITE, false);
        g.drawString(font, "FPS / XYZ / Clock HUD", nx + 12, ny + 34, MUTED, false);

        if (tab.equals("Units") || tab.equals("Markers") || tab.equals("Friends")) {
            int bx = x + 188;
            int by = y + 123;
            g.fill(bx, by, x + w - 36, by + 96, CARD);
            g.drawString(font, tab.equals("Units") ? "UTILITY MODULES" : tab.equals("Markers") ? "WORLD MARKERS" : "FRIEND LIST",
                    bx + 14, by + 14, CYAN, false);
            String message = tab.equals("Units")
                    ? "More client-side counters and indicators are planned."
                    : tab.equals("Markers") ? "Waypoint tools are planned for a future update."
                    : "Local friend profiles are planned for a future update.";
            g.drawString(font, message, bx + 14, by + 39, WHITE, false);
        }
        if (tab.equals("HUD") || tab.equals("Visuals")) {
            g.drawString(font, "Toggle a module to enable or disable it.", x + 184, y + h - 66, MUTED, false);
        }
        g.drawString(font, "RIGHT SHIFT  •  TOGGLE MENU", x + 20, y + h - 29, MUTED, false);
        super.render(g, mouseX, mouseY, delta);
    }

    private void drawSnow(GuiGraphics g) {
        for (int i = 0; i < 34; i++) {
            int sx = Math.floorMod(i * 83 + 29, Math.max(1, width));
            int sy = Math.floorMod(i * 47 + 13, Math.max(1, height));
            g.fill(sx, sy, sx + 2, sy + 2, 0x668FE8F8);
        }
    }

    @Override public boolean isPauseScreen() { return false; }
}
