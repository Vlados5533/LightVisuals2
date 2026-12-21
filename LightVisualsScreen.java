package lightvisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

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

    public LightVisualsScreen() {
        super(Component.literal("Light Visuals"));
    }

    @Override
    protected void init() {
        w = Math.min(650, width - 24);
        h = Math.min(370, height - 24);
        x = (width - w) / 2;
        y = (height - h) / 2;
        clearWidgets();

        int navX = x + 18;
        int navY = y + 94;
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
        int left = x + 184;
        int top = y + 112;
        switch (tab) {
            case "HUD" -> {
                addToggle("FPS Counter", () -> LightVisualsConfig.showFps,
                        v -> LightVisualsConfig.showFps = v, left, top);
                addToggle("Coordinates", () -> LightVisualsConfig.showCoordinates,
                        v -> LightVisualsConfig.showCoordinates = v, left, top + 66);
                addToggle("Local Clock", () -> LightVisualsConfig.showClock,
                        v -> LightVisualsConfig.showClock = v, left + 205, top);
                addToggle("Compact HUD", () -> LightVisualsConfig.compactHud,
                        v -> LightVisualsConfig.compactHud = v, left + 205, top + 66);
            }
            case "Visuals" -> addToggle("Crosshair Dot", () -> LightVisualsConfig.crosshairDot,
                    v -> LightVisualsConfig.crosshairDot = v, left, top);
            case "Units" -> addToggle("Ping Display", () -> LightVisualsConfig.showPing,
                    v -> LightVisualsConfig.showPing = v, left, top);
            case "Markers" -> {
                addToggle("Show Saved Marker", () -> LightVisualsConfig.showWaypoint,
                        v -> LightVisualsConfig.showWaypoint = v, left, top);
                addRenderableWidget(Button.builder(Component.literal("Save Current Position"), b -> saveWaypoint())
                        .bounds(left, top + 68, 190, 30).build());
                addRenderableWidget(Button.builder(Component.literal("Clear Marker"), b -> clearWaypoint())
                        .bounds(left + 205, top + 68, 140, 30).build());
            }
            case "Friends" -> { }
            case "Configs" -> {
                addRenderableWidget(Button.builder(Component.literal("Save Config"), b -> LightVisualsConfig.save())
                        .bounds(left, top, 150, 30).build());
                addRenderableWidget(Button.builder(Component.literal("Reset Defaults"), b -> {
                    LightVisualsConfig.reset();
                    init();
                }).bounds(left + 164, top, 150, 30).build());
            }
        }
    }

    private void saveWaypoint() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        var pos = mc.player.blockPosition();
        LightVisualsConfig.waypointX = pos.getX();
        LightVisualsConfig.waypointY = pos.getY();
        LightVisualsConfig.waypointZ = pos.getZ();
        LightVisualsConfig.waypointSet = true;
        LightVisualsConfig.showWaypoint = true;
        LightVisualsConfig.save();
        init();
    }

    private void clearWaypoint() {
        LightVisualsConfig.waypointSet = false;
        LightVisualsConfig.save();
        init();
    }

    private void addToggle(String title, java.util.function.BooleanSupplier getter,
                           java.util.function.Consumer<Boolean> setter, int bx, int by) {
        addRenderableWidget(Button.builder(Component.literal(title + (getter.getAsBoolean() ? "  ON" : "  OFF")), b -> {
            setter.accept(!getter.getAsBoolean());
            LightVisualsConfig.save();
            init();
        }).bounds(bx, by, 174, 30).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        renderBackground(g, mouseX, mouseY, delta);
        g.fill(0, 0, width, height, 0x99040A13);
        drawSnow(g);
        g.fill(x, y, x + w, y + h, OUTER);
        g.fill(x, y, x + w, y + 3, CYAN);
        g.fill(x + 9, y + 9, x + w - 9, y + h - 9, PANEL);
        g.fill(x + 16, y + 77, x + 158, y + h - 50, 0xFF102238);
        g.fill(x + 170, y + 77, x + w - 17, y + h - 50, 0xFF102238);

        g.drawString(font, "LIGHT VISUALS", x + 20, y + 22, CYAN, false);
        g.drawString(font, "WINTER CLIENT  /  1.3.0", x + 21, y + 43, MUTED, false);
        g.drawString(font, "CLIENT MENU", x + 20, y + 65, 0xFF64839F, false);
        g.drawString(font, tab.toUpperCase(), x + 184, y + 88, WHITE, false);

        int nx = x + w - 222;
        int ny = y + 17;
        g.fill(nx, ny, x + w - 18, ny + 48, CARD);
        g.fill(nx, ny, nx + 3, ny + 48, CYAN);
        g.drawString(font, "NEWS", nx + 12, ny + 7, CYAN, false);
        g.drawString(font, "v1.3.0  •  Right Shift menu", nx + 12, ny + 21, WHITE, false);
        g.drawString(font, "HUD / Ping / Waypoint", nx + 12, ny + 34, MUTED, false);

        drawTabDescription(g);
        g.drawString(font, "RIGHT SHIFT  •  TOGGLE MENU", x + 20, y + h - 29, MUTED, false);
        super.render(g, mouseX, mouseY, delta);
    }

    private void drawTabDescription(GuiGraphics g) {
        int bx = x + 188;
        int by = y + 230;
        String heading;
        String detail;
        switch (tab) {
            case "Visuals" -> {
                heading = "VISUAL MODULES";
                detail = "A small cyan dot is drawn at the screen center.";
            }
            case "HUD" -> {
                heading = "HUD OVERLAY";
                detail = "Live information is drawn over the game without pausing it.";
            }
            case "Units" -> {
                heading = "UNIT INFORMATION";
                detail = "Ping is read from your current multiplayer connection.";
            }
            case "Markers" -> {
                heading = "WORLD MARKER";
                detail = LightVisualsConfig.waypointSet
                        ? "Saved: " + LightVisualsConfig.waypointX + "  " + LightVisualsConfig.waypointY + "  " + LightVisualsConfig.waypointZ
                        : "No marker saved. Save your current position to create one.";
            }
            case "Friends" -> {
                heading = "FRIEND LIST";
                detail = "Local friend profiles are planned for a future update.";
            }
            default -> {
                heading = "PROFILE SETTINGS";
                detail = "Settings are stored in config/lightvisuals.properties.";
            }
        }
        g.fill(bx, by, x + w - 36, by + 65, CARD);
        g.fill(bx, by, bx + 3, by + 65, CYAN);
        g.drawString(font, heading, bx + 12, by + 12, CYAN, false);
        g.drawString(font, detail, bx + 12, by + 34, WHITE, false);
    }

    private void drawSnow(GuiGraphics g) {
        for (int i = 0; i < 34; i++) {
            int sx = Math.floorMod(i * 83 + 29, Math.max(1, width));
            int sy = Math.floorMod(i * 47 + 13, Math.max(1, height));
            g.fill(sx, sy, sx + 2, sy + 2, 0x668FE8F8);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
