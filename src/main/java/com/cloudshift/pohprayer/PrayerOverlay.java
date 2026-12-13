package com.cloudshift.pohprayer;

import java.awt.*;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.NPC;
import net.runelite.api.Perspective;
import net.runelite.api.TileObject;
import net.runelite.api.coords.LocalPoint;
import net.runelite.client.ui.overlay.*;

final class PrayerOverlay extends Overlay {
    private static final Color CYAN=new Color(0,220,240);
    private final Client client;
    private final PohPrayerPlugin plugin;
    private final PohPrayerConfig config;
    @Inject PrayerOverlay(Client client,PohPrayerPlugin plugin,PohPrayerConfig config) {
        this.client=client; this.plugin=plugin; this.config=config;
        setPosition(OverlayPosition.DYNAMIC); setLayer(OverlayLayer.ABOVE_SCENE);
    }
    @Override public Dimension render(Graphics2D graphics) {
        if (client.getTopLevelWorldView()==null || client.getLocalPlayer()==null) return null;
        Graphics2D g=(Graphics2D)graphics.create();
        try {
            g.clipRect(client.getViewportXOffset(),client.getViewportYOffset(),client.getViewportWidth(),client.getViewportHeight());
            if (config.markers()) {
                for (NPC n:client.getTopLevelWorldView().npcs()) {
                    if (PrayerRules.clean(n.getName()).equals("phials")) draw(g,n.getConvexHull(),CYAN);
                }
                for (TileObject o:plugin.advertisements()) draw(g,o.getClickbox(),CYAN);
            }
            GameObject a=plugin.altar();
            if (a==null) return null;
            if (config.markers()) draw(g,a.getClickbox(),CYAN);
            if (config.tiles()) {
                net.runelite.api.Point min=a.getSceneMinLocation(),max=a.getSceneMaxLocation();
                for (Point t:PrayerRules.frontTiles(min.getX(),min.getY(),max.getX(),max.getY(),plugin.front(a))) {
                    if (t.x<0 || t.y<0 || t.x>=a.getWorldView().getSizeX() || t.y>=a.getWorldView().getSizeY()) continue;
                    LocalPoint lp=LocalPoint.fromScene(t.x,t.y,a.getWorldView());
                    draw(g,Perspective.getCanvasTilePoly(client,lp),CYAN);
                }
            }

        } finally { g.dispose(); }
        return null;
    }
    private static void draw(Graphics2D g,Shape s,Color c) {
        if (s==null) return;
        // Scene markers stay subtle and render below chat, inventory and status widgets.
        g.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),12)); g.fill(s);
        g.setColor(c); g.setStroke(new BasicStroke(2)); g.draw(s);
    }
}
