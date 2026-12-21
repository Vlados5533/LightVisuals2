package lightvisuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.LinkedHashMap;
import java.util.Map;

public final class LightVisualsScreen extends Screen {
    private static final int BG=0xF00A1424, PANEL=0xF014263B, PANEL2=0xF01B344D;
    private static final int CYAN=0xFF69DDF2, WHITE=0xFFF2F8FF, MUTED=0xFF9BB2C9;
    private static final String[] TABS={"Visuals","HUD","Units","Markers","Friends","Configs"};
    private static final Map<String,Boolean> OPTIONS=new LinkedHashMap<>();
    static {
        OPTIONS.put("Custom Crosshair", false);
        OPTIONS.put("FPS Counter", true);
        OPTIONS.put("Coordinates", true);
        OPTIONS.put("Clock", false);
        OPTIONS.put("Armor Status", false);
        OPTIONS.put("Show Unit Labels", true);
        OPTIONS.put("Waypoint Labels", true);
    }
    private String tab="Visuals";
    private int x,y,w=540,h=330;

    public LightVisualsScreen(){super(Component.literal("Light Visuals"));}

    @Override protected void init(){
        x=(width-w)/2; y=(height-h)/2;
        int sx=x+18, sy=y+78;
        for(int i=0;i<TABS.length;i++){
            String name=TABS[i];
            addRenderableWidget(Button.builder(Component.literal(name), b->{tab=name; clearWidgets(); init();})
                .bounds(sx,sy+i*38,132,30).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Close"), b->onClose()).bounds(x+w-100,y+h-42,82,27).build());
        if(tab.equals("Configs")){
            addRenderableWidget(Button.builder(Component.literal("Reset Defaults"), b->{
                OPTIONS.put("Custom Crosshair",false); OPTIONS.put("FPS Counter",true); OPTIONS.put("Coordinates",true);
                OPTIONS.put("Clock",false); OPTIONS.put("Armor Status",false); OPTIONS.put("Show Unit Labels",true); OPTIONS.put("Waypoint Labels",true);
                clearWidgets(); init();
            }).bounds(x+178,y+105,150,30).build());
        } else if(tab.equals("Friends")){
            // Friends UI placeholder is intentionally informational; no fake friend-management action.
        } else {
            int i=0;
            for(var entry:OPTIONS.entrySet()){
                String option=entry.getKey();
                boolean show = switch(tab){
                    case "Visuals" -> option.equals("Custom Crosshair");
                    case "HUD" -> option.equals("FPS Counter")||option.equals("Coordinates")||option.equals("Clock")||option.equals("Armor Status");
                    case "Units" -> option.equals("Show Unit Labels");
                    case "Markers" -> option.equals("Waypoint Labels");
                    default -> false;
                };
                if(!show) continue;
                int bx=x+176+(i%2)*166, by=y+105+(i/2)*58; i++;
                addRenderableWidget(Button.builder(Component.literal(option+ (entry.getValue()?"  ON":"  OFF")), b->{
                    OPTIONS.put(option,!OPTIONS.get(option)); clearWidgets(); init();
                }).bounds(bx,by,154,32).build());
            }
        }
    }

    @Override public void render(GuiGraphics g,int mx,int my,float delta){
        renderBackground(g,mx,my,delta);
        g.fill(0,0,width,height,0x99030A13);
        g.fill(x,y,x+w,y+h,BG); g.fill(x,y,x+w,y+4,CYAN);
        g.fill(x+10,y+10,x+w-10,y+h-10,PANEL);
        g.fill(x+17,y+65,x+158,y+h-55,PANEL2);
        g.drawString(font,"LIGHT VISUALS",x+24,y+22,CYAN,false);
        g.drawString(font,"WINTER CLIENT  /  1.21.11",x+24,y+43,MUTED,false);
        g.drawString(font,"NEWS",x+w-178,y+20,CYAN,false);
        g.drawString(font,"v1.2.0  •  Winter interface",x+w-178,y+34,WHITE,false);
        g.drawString(font,"Right Shift  •  Toggle menu",x+24,y+h-35,MUTED,false);
        g.drawString(font,tab,x+178,y+78,WHITE,false);
        if(tab.equals("Friends")){
            g.drawString(font,"Friend list is ready for the next update.",x+178,y+112,MUTED,false);
        } else if(tab.equals("Configs")){
            g.drawString(font,"Reset all client options to defaults.",x+178,y+88,MUTED,false);
        }
        super.render(g,mx,my,delta);
    }
    @Override public boolean isPauseScreen(){return false;}
}
