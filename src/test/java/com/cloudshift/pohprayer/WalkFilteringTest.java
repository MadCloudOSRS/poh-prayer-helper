package com.cloudshift.pohprayer;

import java.awt.Rectangle;
import java.lang.reflect.*;
import java.util.*;
import net.runelite.api.*;
import net.runelite.api.coords.LocalPoint;
import org.junit.Test;
import static org.junit.Assert.*;

public class WalkFilteringTest {
    private static <T> T stub(Class<T> type,Map<String,Object> values) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(),new Class<?>[]{type},(proxy,method,args)-> {
            if (values.containsKey(method.getName())) return values.get(method.getName());
            if (method.getReturnType()==boolean.class) return false;
            if (method.getReturnType()==int.class) return 0;
            return null;
        }));
    }
    private static final class Fixture {
        final Map<String,Object> cm=new HashMap<>(), wm=new HashMap<>(), am=new HashMap<>(), mm=new HashMap<>();
        final PohPrayerPlugin plugin=new PohPrayerPlugin();
        final GameObject altar;
        final MenuEntry entry;
        Fixture() throws Exception {
            wm.put("getId",-1);
            am.put("getWorldView",stub(WorldView.class,wm));
            am.put("getSceneMinLocation",new Point(35,38)); am.put("getSceneMaxLocation",new Point(36,38));
            am.put("getClickbox",new Rectangle(100,100,200,200));
            altar=stub(GameObject.class,am);
            mm.put("getType",MenuAction.WALK); mm.put("getWorldViewId",-1);
            // Deliberately use canvas params, not tile coords.
            mm.put("getParam0",150); mm.put("getParam1",150);
            entry=stub(MenuEntry.class,mm);
            cm.put("getMouseCanvasPosition",new Point(150,150));
            inject("client",stub(Client.class,cm)); inject("config",new PohPrayerConfig(){});
        }
        void inject(String name,Object value) throws Exception {
            Field f=PohPrayerPlugin.class.getDeclaredField(name);f.setAccessible(true);f.set(plugin,value);
        }
        void hover(int x,int y) { wm.put("getSelectedSceneTile",stub(Tile.class,Map.of("getLocalLocation",new LocalPoint(x*128+64,y*128+64)))); }
        boolean removed() { return plugin.remove(entry,altar); }
    }
    @Test public void firstHighlightedTileRemainsWalkableEvenThroughProjectedAltar() throws Exception {
        Fixture f=new Fixture();f.hover(35,37);assertFalse(f.removed());
    }
    @Test public void secondHighlightedTileRemainsWalkableEvenThroughProjectedAltar() throws Exception {
        Fixture f=new Fixture();f.hover(36,37);assertFalse(f.removed());
    }
    @Test public void normalFloorOutsideAltarRemainsWalkable() throws Exception {
        Fixture f=new Fixture();f.hover(34,35);f.cm.put("getMouseCanvasPosition",new Point(400,400));assertFalse(f.removed());
    }
    @Test public void walkIsHiddenOnlyWhenMouseIsOnAltarAndNotOnFrontTiles() throws Exception {
        Fixture f=new Fixture();f.hover(35,38);assertTrue(f.removed());
    }
    @Test public void unknownClickboxDoesNotDisableMovement() throws Exception {
        Fixture f=new Fixture();f.am.remove("getClickbox");assertFalse(f.removed());
    }
    @Test public void disablingWalkFilterRestoresAllWalking() throws Exception {
        Fixture f=new Fixture();f.inject("config",new PohPrayerConfig(){@Override public boolean hideWalk(){return false;}});assertFalse(f.removed());
    }
    @Test public void anotherWorldViewIsUnaffected() throws Exception {
        Fixture f=new Fixture();f.mm.put("getWorldViewId",5);assertFalse(f.removed());
    }
    @Test public void inventoryActionsAreNeverFiltered() throws Exception {
        Fixture f=new Fixture();f.mm.put("getType",MenuAction.WIDGET_TARGET);assertFalse(f.removed());
    }
}
