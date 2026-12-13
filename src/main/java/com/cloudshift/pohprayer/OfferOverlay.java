package com.cloudshift.pohprayer;

import java.awt.*;
import java.awt.geom.Area;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.widgets.Widget;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.client.ui.overlay.*;

final class OfferOverlay extends Overlay {
    private final Client client;
    private final PohPrayerPlugin plugin;
    private final PohPrayerConfig config;
    @Inject OfferOverlay(Client client,PohPrayerPlugin plugin,PohPrayerConfig config) {
        this.client=client; this.plugin=plugin; this.config=config;
        setPosition(OverlayPosition.DYNAMIC); setLayer(OverlayLayer.ABOVE_WIDGETS);
    }
    @Override public Dimension render(Graphics2D graphics) {
        if (!config.offerBox() || client.getLocalPlayer()==null || client.getTopLevelWorldView()==null) return null;
        GameObject altar=plugin.altar();
        Widget inv=client.getWidget(InterfaceID.Inventory.ITEMS);
        if (altar==null || inv==null || inv.isHidden()) return null;
        Rectangle b=PrayerRules.offerBox(inv.getBounds(),new Rectangle(client.getViewportXOffset(),client.getViewportYOffset(),
            client.getViewportWidth(),client.getViewportHeight()),client.getCanvasWidth(),client.getCanvasHeight(),
            config.boxSize(),config.offsetX(),config.offsetY());
        if (b.isEmpty()) return null;
        net.runelite.api.Point raw=client.getMouseCanvasPosition();
        Point mouse=raw==null?null:new Point(raw.getX(),raw.getY());
        Shape clickbox=altar.getClickbox();
        if (clickbox!=null) {
            Area visible=new Area(clickbox);
            visible.subtract(new Area(inv.getBounds()));
            Widget chat=client.getWidget(InterfaceID.Chatbox.CHATAREA);
            if (chat!=null && !chat.isHidden()) visible.subtract(new Area(chat.getBounds()));
            clickbox=visible;
        }
        boolean bones=plugin.selectedBones();
        PrayerRules.OfferState state=PrayerRules.offerState(clickbox,b,mouse,client.isMenuOpen(),bones,plugin.validOffer());
        Color color=state==PrayerRules.OfferState.GREEN?new Color(30,235,65):
            state==PrayerRules.OfferState.ALIGN?new Color(255,185,40):new Color(240,55,50);
        Graphics2D g=(Graphics2D)graphics.create();
        try {
            g.setColor(new Color(color.getRed(),color.getGreen(),color.getBlue(),65)); g.fill(b);
            if (state==PrayerRules.OfferState.ALIGN && clickbox!=null) {
                Area overlap=new Area(clickbox); overlap.intersect(new Area(b));
                g.setColor(new Color(255,185,40,120)); g.fill(overlap);
            }
            g.setColor(color); g.setStroke(new BasicStroke(2)); g.draw(b);
            String label=state==PrayerRules.OfferState.GREEN?(bones && mouse!=null && b.contains(mouse)?"Offer":"Altar aligned"):
                client.isMenuOpen()?"Close menu":state==PrayerRules.OfferState.ALIGN?
                "Partial altar":(bones?"Check target":"Align altar");
            int x=Math.max(1,Math.min(b.x,client.getCanvasWidth()-g.getFontMetrics().stringWidth(label)-2));
            int y=b.y>=18?b.y-5:b.y+16;
            g.setColor(Color.BLACK); g.drawString(label,x+1,y+1);
            g.setColor(Color.WHITE); g.drawString(label,x,y);
            if (config.highlightBone()) {
                Rectangle bone=BoneSelector.find(client,inv,b);
                if (bone!=null) {
                    g.clip(inv.getBounds());
                    g.setColor(new Color(255,215,30,45)); g.fillRoundRect(bone.x,bone.y,bone.width,bone.height,6,6);
                    g.setColor(new Color(255,215,30)); g.setStroke(new BasicStroke(2));
                    g.drawRoundRect(bone.x,bone.y,bone.width-1,bone.height-1,6,6);
                    g.fillOval(bone.x+bone.width-7,bone.y+2,5,5);
                }
            }
        } finally { g.dispose(); }
        // No overlay menu entries, mouse listener, click handling or redirecting.
        return null;
    }
}
