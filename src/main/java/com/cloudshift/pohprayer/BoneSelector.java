package com.cloudshift.pohprayer;

import java.awt.Rectangle;
import net.runelite.api.Client;
import net.runelite.api.ItemComposition;
import net.runelite.api.widgets.Widget;

final class BoneSelector {
    private BoneSelector() { }
    static Rectangle find(Client client,Widget inventory,Rectangle offer) {
        Widget[] children=inventory.getChildren();
        if (children==null) children=inventory.getDynamicChildren();
        if (children==null) return null;
        Rectangle best=null;
        for (Widget child:children) {
            if (child==null || child.isHidden() || child.getItemId()<0 || child.getItemQuantity()<=0) continue;
            ItemComposition item=client.getItemDefinition(child.getItemId());
            if (item==null || item.getNote()!=-1 || !PrayerRules.bones(item.getName())) continue;
            Rectangle bounds=child.getBounds();
            if (bounds==null || bounds.isEmpty() || !inventory.getBounds().contains(bounds)) continue;
            if (prefer(bounds,best,offer)) best=new Rectangle(bounds);
        }
        return best;
    }
    static boolean prefer(Rectangle candidate,Rectangle current,Rectangle offer) {
        if (current==null) return true;
        // Lowest occupied bone row first, then shortest journey back to the Offer area.
        if (candidate.y!=current.y) return candidate.y>current.y;
        return distance(candidate,offer)<distance(current,offer);
    }
    private static double distance(Rectangle item,Rectangle target) {
        double x=item.getCenterX(), y=item.getCenterY();
        double dx=x-Math.max(target.getMinX(),Math.min(x,target.getMaxX()));
        double dy=y-Math.max(target.getMinY(),Math.min(y,target.getMaxY()));
        return dx*dx+dy*dy;
    }
}
