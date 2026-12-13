package com.pohprayer;

import java.lang.reflect.*;
import java.util.*;
import net.runelite.api.*;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.PostMenuSort;
import net.runelite.api.widgets.Widget;
import org.junit.Test;
import static org.junit.Assert.*;

public class PhialsOutdoorContextTest {
    private static <T> T stub(Class<T> type,Map<String,Object> values) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(),new Class<?>[]{type},(proxy,method,args)-> {
            if (method.getName().equals("setMenuEntries")) {values.put("getMenuEntries",args[0]);return null;}
            if (method.getName().equals("iterator")) return ((List<?>)values.get("items")).iterator();
            if (values.containsKey(method.getName())) return values.get(method.getName());
            if (method.getReturnType()==boolean.class) return false;
            if (method.getReturnType()==int.class) return 0;
            return null;
        }));
    }
    private static final class Fixture {
        final Map<String,Object> cm=new HashMap<>(), im=new HashMap<>(), nm=new HashMap<>(),
            wm=new HashMap<>(), pm=new HashMap<>();
        final PohPrayerPlugin plugin=new PohPrayerPlugin();
        final MenuEntry cancel=stub(MenuEntry.class,Map.of("getType",MenuAction.CANCEL));
        final MenuEntry phials=stub(MenuEntry.class,Map.of("getType",MenuAction.WIDGET_TARGET_ON_NPC,"getOption","Use","getWorldViewId",-1,"getIdentifier",125));
        final MenuEntry other=stub(MenuEntry.class,Map.of("getType",MenuAction.WIDGET_TARGET_ON_GAME_OBJECT,"getOption","Use","getWorldViewId",-1,"getIdentifier",300));
        Fixture() throws Exception {
            wm.put("getId",-1); WorldView world=stub(WorldView.class,wm);
            nm.put("getName","Phials");nm.put("getWorldLocation",new WorldPoint(2950,3215,0));nm.put("getIndex",125);nm.put("getWorldView",world);
            wm.put("npcs",stub(IndexedObjectSet.class,Map.of("items",List.of(stub(NPC.class,nm)))));
            pm.put("getWorldLocation",new WorldPoint(2950,3220,0));
            cm.put("getTopLevelWorldView",world);cm.put("getLocalPlayer",stub(Player.class,pm));
            cm.put("isWidgetSelected",true);cm.put("getSelectedWidget",stub(Widget.class,Map.of("getItemId",537)));
            im.put("getNote",799);im.put("getName","Dragon bones");cm.put("getItemDefinition",stub(ItemComposition.class,im));
            cm.put("getMenuEntries",new MenuEntry[]{cancel,other,phials});
            inject("client",stub(Client.class,cm));inject("config",new PohPrayerConfig(){});
        }
        void inject(String name,Object value) throws Exception {Field f=PohPrayerPlugin.class.getDeclaredField(name);f.setAccessible(true);f.set(plugin,value);}
        MenuEntry[] run() {plugin.onPostMenuSort(new PostMenuSort());return (MenuEntry[])cm.get("getMenuEntries");}
    }
    @Test public void outsideHouseFiltersToPhialsAndCancel() throws Exception {
        Fixture f=new Fixture();assertArrayEquals(new MenuEntry[]{f.cancel,f.phials},f.run());
    }
    @Test public void activeOutdoorFilterRemovesNativePlayerTargets() throws Exception {
        Fixture f=new Fixture();
        List<MenuEntry> entries=new ArrayList<>();entries.add(f.cancel);
        for (MenuAction action:MenuAction.values()) {
            if (action.name().contains("PLAYER") && action!=MenuAction.RUNELITE_PLAYER)
                entries.add(stub(MenuEntry.class,Map.of("getType",action)));
        }
        entries.add(f.phials);
        entries.add(f.other);
        f.cm.put("getMenuEntries",entries.toArray(new MenuEntry[0]));
        assertArrayEquals(new MenuEntry[]{f.cancel,f.phials},f.run());
    }
    @Test public void unnotedBonesDoNotActivateOutdoorFilter() throws Exception {
        Fixture f=new Fixture();f.im.put("getNote",-1);assertEquals(3,f.run().length);
    }
    @Test public void selectionCancelledRestoresNormalMenus() throws Exception {
        Fixture f=new Fixture();f.cm.put("isWidgetSelected",false);assertEquals(3,f.run().length);
    }
    @Test public void phialsElsewhereInSceneDoesNotRestrictMovement() throws Exception {
        Fixture f=new Fixture();f.nm.put("getWorldLocation",new WorldPoint(2990,3215,0));assertEquals(3,f.run().length);
    }
    @Test public void settingCanDisableOutdoorFilter() throws Exception {
        Fixture f=new Fixture();f.inject("config",new PohPrayerConfig(){@Override public boolean phialsOnly(){return false;}});assertEquals(3,f.run().length);
    }
    @Test public void exactlyTwentyTilesFromPhialsActivatesFilter() throws Exception {
        Fixture f=new Fixture();f.pm.put("getWorldLocation",new WorldPoint(2970,3215,0));
        assertArrayEquals(new MenuEntry[]{f.cancel,f.phials},f.run());
    }
    @Test public void twentyOneTilesFromPhialsDoesNotRestrictTargets() throws Exception {
        Fixture f=new Fixture();f.pm.put("getWorldLocation",new WorldPoint(2971,3215,0));
        assertEquals(3,f.run().length);
    }
    @Test public void instancedRimmingtonCopyDoesNotRestrictTargets() throws Exception {
        Fixture f=new Fixture();f.wm.put("isInstance",true);assertEquals(3,f.run().length);
    }
    @Test public void nearbyPhialsOutsideRimmingtonDoesNotRestrictTargets() throws Exception {
        Fixture f=new Fixture();f.pm.put("getWorldLocation",new WorldPoint(3200,3200,0));
        f.nm.put("getWorldLocation",new WorldPoint(3201,3200,0));assertEquals(3,f.run().length);
    }
    @Test public void playerOutsidePortalRegionDoesNotRestrictTargets() throws Exception {
        Fixture f=new Fixture();f.pm.put("getWorldLocation",new WorldPoint(2943,3215,0));
        assertEquals(3,f.run().length);
    }
    @Test public void phialsOutsidePortalRegionDoesNotRestrictTargets() throws Exception {
        Fixture f=new Fixture();f.nm.put("getWorldLocation",new WorldPoint(2943,3215,0));
        assertEquals(3,f.run().length);
    }
    @Test public void upstairsDoesNotActivateOutdoorFilter() throws Exception {
        Fixture f=new Fixture();f.pm.put("getWorldLocation",new WorldPoint(2950,3220,1));
        f.nm.put("getWorldLocation",new WorldPoint(2950,3215,1));assertEquals(3,f.run().length);
    }
    @Test public void nonBoneSelectionDoesNotRestrictTargets() throws Exception {
        Fixture f=new Fixture();f.im.put("getName","Oak plank");assertEquals(3,f.run().length);
    }
    @Test public void phialsInAnotherWorldDoesNotRestrictTargets() throws Exception {
        Fixture f=new Fixture();f.nm.put("getWorldView",stub(WorldView.class,Map.of("getId",5)));
        assertEquals(3,f.run().length);
    }
}
