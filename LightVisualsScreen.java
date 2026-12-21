package lightvisuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;

public final class LightVisualsScreen extends Screen {
    private static final int BG = 0xE9101728, PANEL = 0xF018263B, PANEL2 = 0xF0203048;
    private static final int CYAN = 0xFF61DDF2, WHITE = 0xFFF2F7FF, MUTED = 0xFF9BAEC5;
    private String tab = "Главная";
    private final List<Feature> features = new ArrayList<>();
    private int panelX, panelY, panelW = 430, panelH = 270;
    public LightVisualsScreen() {
        super(Component.literal("Light Visuals"));
        features.add(new Feature("Подсветка предметов", "Визуальная подсветка", false));
        features.add(new Feature("Уведомления", "События интерфейса", true));
        features.add(new Feature("Координаты", "Отображение координат", true));
        features.add(new Feature("FPS-счётчик", "Производительность", true));
        features.add(new Feature("Красивая погода", "Клиентский эффект", false));
        features.add(new Feature("Компактный HUD", "Настройка интерфейса", false));
    }
    @Override protected void init() {
        panelX = (width-panelW)/2; panelY=(height-panelH)/2;
        int sideX=panelX+14, sideY=panelY+58;
        String[] tabs={"Главная","PvP","Сервер","Выживание","Настройки"};
        for (int i=0;i<tabs.length;i++) {
            final String selected=tabs[i];
            addRenderableWidget(Button.builder(Component.literal(selected), b->{tab=selected; clearWidgets(); init();})
                .bounds(sideX,sideY+i*37,112,29).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), b->onClose())
            .bounds(panelX+panelW-92,panelY+panelH-38,78,25).build());
        int idx=0;
        for (Feature f:features) {
            if (!belongs(f,tab)) continue;
            int x=panelX+145+(idx%2)*126, y=panelY+75+(idx/2)*58;
            addRenderableWidget(Button.builder(Component.literal(f.name+ (f.enabled?"  ✓":"  ○")), b->{f.enabled=!f.enabled; clearWidgets(); init();})
                .bounds(x,y,116,31).build()); idx++;
        }
    }
    private boolean belongs(Feature f,String t) {
        return switch(t) {
            case "Главная" -> true;
            case "PvP" -> f.name.contains("Подсветка");
            case "Сервер" -> f.name.contains("Уведомления") || f.name.contains("Координаты");
            case "Выживание" -> f.name.contains("погода") || f.name.contains("HUD");
            case "Настройки" -> f.name.contains("FPS") || f.name.contains("HUD");
            default -> false;
        };
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float delta) {
        renderBackground(g,mouseX,mouseY,delta);
        g.fill(0,0,width,height,0x99050A12);
        g.fill(panelX,panelY,panelX+panelW,panelY+panelH,BG);
        g.fill(panelX,panelY,panelX+panelW,panelY+3,CYAN);
        g.fill(panelX+10,panelY+10,panelX+panelW-10,panelY+panelH-10,PANEL);
        g.fill(panelX+14,panelY+48,panelX+126,panelY+panelH-48,PANEL2);
        g.drawString(font,"LIGHT VISUALS",panelX+22,panelY+19,CYAN,false);
        g.drawString(font,"WINTER EDITION  •  1.21.11",panelX+160,panelY+20,MUTED,false);
        g.fill(panelX+138,panelY+48,panelX+panelW-14,panelY+49,0xFF344A63);
        g.drawString(font,tab,panelX+145,panelY+57,WHITE,false);
        g.drawString(font,"Правый Shift — открыть меню",panelX+22,panelY+panelH-27,MUTED,false);
        super.render(g,mouseX,mouseY,delta);
    }
    @Override public boolean isPauseScreen(){ return false; }
    private static final class Feature {
        final String name,description; boolean enabled;
        Feature(String n,String d,boolean e){name=n;description=d;enabled=e;}
    }
}
