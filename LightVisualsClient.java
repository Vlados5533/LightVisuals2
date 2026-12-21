package lightvisuals;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class LightVisualsClient implements ClientModInitializer {
    private static KeyMapping openMenu;

    @Override
    public void onInitializeClient() {
        LightVisualsConfig.load();

        KeyMapping.Category category = new KeyMapping.Category(
                Identifier.fromNamespaceAndPath("lightvisuals", "main"));
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.lightvisuals.open_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                if (client.screen instanceof LightVisualsScreen) {
                    client.setScreen(null);
                } else if (client.player != null) {
                    client.setScreen(new LightVisualsScreen());
                }
            }
        });

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("lightvisuals", "client_hud"),
                LightVisualsClient::renderHud);
    }

    private static void renderHud(GuiGraphics graphics, net.minecraft.client.DeltaTracker tickCounter) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        int y = 8;
        if (LightVisualsConfig.showFps) {
            y = drawHudLine(graphics, "FPS  " + mc.getFps(), y);
        }
        if (LightVisualsConfig.showCoordinates) {
            var pos = mc.player.blockPosition();
            y = drawHudLine(graphics, "XYZ  " + pos.getX() + "  " + pos.getY() + "  " + pos.getZ(), y);
        }
        if (LightVisualsConfig.showClock) {
            String time = java.time.LocalTime.now().withSecond(0).toString();
            y = drawHudLine(graphics, "TIME  " + time, y);
        }
        if (LightVisualsConfig.showPing && mc.getConnection() != null) {
            var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) y = drawHudLine(graphics, "PING  " + info.getLatency() + " ms", y);
        }
        if (LightVisualsConfig.showWaypoint && LightVisualsConfig.waypointSet) {
            y = drawHudLine(graphics, "MARKER  " + LightVisualsConfig.waypointX + "  "
                    + LightVisualsConfig.waypointY + "  " + LightVisualsConfig.waypointZ, y);
        }
        if (LightVisualsConfig.crosshairDot) {
            int cx = graphics.guiWidth() / 2;
            int cy = graphics.guiHeight() / 2;
            graphics.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFF75E8FF);
        }
    }

    private static int drawHudLine(GuiGraphics graphics, String text, int y) {
        Minecraft mc = Minecraft.getInstance();
        int width = mc.font.width(text);
        int bottom = LightVisualsConfig.compactHud ? y + 10 : y + 13;
        graphics.fill(7, y - 3, 17 + width, bottom, 0xA914263B);
        graphics.fill(7, y - 3, 9, bottom, 0xFF69DDF2);
        graphics.drawString(mc.font, Component.literal(text), 13, y, 0xFFF2FAFF, true);
        return y + (LightVisualsConfig.compactHud ? 15 : 19);
    }
}
