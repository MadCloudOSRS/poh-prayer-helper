package com.cloudshift.pohprayer;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.Locale;
import net.runelite.api.MenuAction;
import net.runelite.client.util.Text;

final class PrayerRules {
    private PrayerRules() { }
    static String clean(String s) { return s == null ? "" : Text.removeTags(s).replace('\u00a0',' ').trim().toLowerCase(Locale.ROOT); }
    static boolean bones(String name) { return clean(name).matches(".*\\bbones?\\b.*"); }
    static boolean all(String text) { return clean(text).matches("(?:3[.:)]?\\s*)?(?:exchange )?all(?:\\s*:\\s*[0-9,]+ coins?)?[.!]?"); }
    static boolean objectAction(MenuAction a) {
        return a == MenuAction.GAME_OBJECT_FIRST_OPTION || a == MenuAction.GAME_OBJECT_SECOND_OPTION
            || a == MenuAction.GAME_OBJECT_THIRD_OPTION || a == MenuAction.GAME_OBJECT_FOURTH_OPTION
            || a == MenuAction.GAME_OBJECT_FIFTH_OPTION || a == MenuAction.EXAMINE_OBJECT
            || a == MenuAction.WIDGET_TARGET_ON_GAME_OBJECT || a == MenuAction.ITEM_USE_ON_GAME_OBJECT;
    }
    static boolean outsideWorldOrItemTarget(MenuAction a) {
        // Bone selection must never hide player interactions, including Use/Cast.
        switch (a) {
            case ITEM_USE_ON_PLAYER:
            case WIDGET_TARGET_ON_PLAYER:
            case PLAYER_FIRST_OPTION:
            case PLAYER_SECOND_OPTION:
            case PLAYER_THIRD_OPTION:
            case PLAYER_FOURTH_OPTION:
            case PLAYER_FIFTH_OPTION:
            case PLAYER_SIXTH_OPTION:
            case PLAYER_SEVENTH_OPTION:
            case PLAYER_EIGHTH_OPTION:
            case RUNELITE_PLAYER:
                return false;
            default:
                break;
        }
        int id=a.getId();
        return (id>=1 && id<=23) || (id>=44 && id<=53) || (id>=63 && id<=67)
            || id==58 || id==60 || (id>=1001 && id<=1004) || id==1013;
    }
    static boolean removeForPhials(MenuAction action,String option,int world,int identifier,int phialsWorld,int phialsIndex) {
        if (!outsideWorldOrItemTarget(action)) return false;
        return !((action==MenuAction.WIDGET_TARGET_ON_NPC || action==MenuAction.ITEM_USE_ON_NPC)
            && clean(option).equals("use") && world==phialsWorld && identifier==phialsIndex);
    }
    static Point front(int minX, int minY, int maxX, int maxY, PohPrayerConfig.Front setting) {
        switch (setting) {
            case NORTH: return new Point(0,1);
            case EAST: return new Point(1,0);
            case SOUTH: return new Point(0,-1);
            case WEST: return new Point(-1,0);
            default:
                double x=(minX+maxX)/2.0, y=(minY+maxY)/2.0;
                double dx=(minX/8)*8+3.5-x, dy=(minY/8)*8+3.5-y;
                return Math.abs(dx)>Math.abs(dy) ? new Point(dx>=0?1:-1,0) : new Point(0,dy>=0?1:-1);
        }
    }
    static Point[] frontTiles(int minX,int minY,int maxX,int maxY,Point d) {
        if (d.x==0) {
            int x=(minX+maxX)/2;
            int y=d.y>0?maxY+1:minY-1;
            return new Point[]{new Point(x,y),new Point(x+1,y)};
        }
        int y=(minY+maxY)/2;
        int x=d.x>0?maxX+1:minX-1;
        return new Point[]{new Point(x,y),new Point(x,y+1)};
    }
    static boolean isFrontTile(int minX,int minY,int maxX,int maxY,Point d,int x,int y) {
        for (Point t:frontTiles(minX,minY,maxX,maxY,d)) if (t.x==x && t.y==y) return true;
        return false;
    }
    enum OfferState { RED, ALIGN, GREEN }
    static OfferState offerState(Shape altar,Rectangle box,Point mouse,boolean menuOpen,
                                boolean selectedBones,boolean validOffer) {
        if (menuOpen) return OfferState.RED;
        boolean hover=mouse!=null && box.contains(mouse);
        if (hover && selectedBones && validOffer) return OfferState.GREEN;
        if (hover && selectedBones) return OfferState.RED;
        if (altar==null) return OfferState.RED;
        if (altar.contains(box)) return OfferState.GREEN;
        return altar.intersects(box) ? OfferState.ALIGN : OfferState.RED;
    }
    static Rectangle offerBox(Rectangle inv,Rectangle viewport,int canvasWidth,int canvasHeight,
                              int requestedSize,int offsetX,int offsetY) {
        Rectangle available=viewport.intersection(new Rectangle(0,0,canvasWidth,canvasHeight));
        if (available.isEmpty()) return new Rectangle();
        int size=Math.min(requestedSize,Math.min(available.width,available.height));
        // Reserve space for the common hitpoints/prayer bars left of the inventory.
        int x=inv.x-size-48+offsetX;
        int y=inv.y+inv.height-size+offsetY;
        x=Math.max(available.x,Math.min(x,available.x+available.width-size));
        y=Math.max(available.y,Math.min(y,available.y+available.height-size));
        return new Rectangle(x,y,size,size);
    }
    static boolean behind(int minX,int minY,int maxX,int maxY,int x,int y,Point d) {
        if (x/8!=minX/8 || y/8!=minY/8) return false;
        return (x-(minX+maxX)/2.0)*d.x+(y-(minY+maxY)/2.0)*d.y < -0.5;
    }
}
