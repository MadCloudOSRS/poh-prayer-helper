package com.pohprayer;

import java.lang.reflect.*;
import java.util.*;
import net.runelite.api.*;
import net.runelite.api.events.PostMenuSort;
import org.junit.Test;
import static org.junit.Assert.*;

public class AltarTargetFilterTest {
    private static MenuEntry entry(MenuAction type,String option,int id,int x,int y,int world) {
        Map<String,Object> fields=Map.of("getType",type,"getOption",option,"getIdentifier",id,
            "getParam0",x,"getParam1",y,"getWorldViewId",world);
        return (MenuEntry)Proxy.newProxyInstance(MenuEntry.class.getClassLoader(),new Class<?>[]{MenuEntry.class},
            (proxy,method,args)->fields.getOrDefault(method.getName(),null));
    }
    private final MenuEntry cancel=entry(MenuAction.CANCEL,"Cancel",0,0,0,-1);
    private final MenuEntry altar=entry(MenuAction.WIDGET_TARGET_ON_GAME_OBJECT,"Use",13197,35,38,-1);
    private OfferTargetTest.Fixture fixture() throws Exception {
        OfferTargetTest.Fixture f=new OfferTargetTest.Fixture(); config(f,new PohPrayerConfig(){}); return f;
    }
    private void config(OfferTargetTest.Fixture f,PohPrayerConfig c) throws Exception {
        Field field=PohPrayerPlugin.class.getDeclaredField("config");field.setAccessible(true);field.set(f.plugin,c);
    }
    private MenuEntry[] filter(OfferTargetTest.Fixture f,MenuEntry... menus) {
        f.cm.put("getMenuEntries",menus);f.plugin.onPostMenuSort(new PostMenuSort());return (MenuEntry[])f.cm.get("getMenuEntries");
    }
    @Test public void crowdedHouseRetainsOnlyAltarAndCancel() throws Exception {
        OfferTargetTest.Fixture f=fixture();List<MenuEntry> entries=new ArrayList<>();entries.add(cancel);entries.add(altar);
        for (int i=0;i<60;i++) entries.add(entry(MenuAction.WIDGET_TARGET_ON_PLAYER,"Use",i,0,0,-1));
        entries.add(entry(MenuAction.WIDGET_TARGET_ON_NPC,"Use",125,0,0,-1));
        entries.add(entry(MenuAction.WIDGET_TARGET_ON_GAME_OBJECT,"Use",9999,35,38,-1));
        entries.add(entry(MenuAction.WIDGET_TARGET_ON_WIDGET,"Use",536,0,0,-1));
        assertArrayEquals(new MenuEntry[]{cancel,altar},filter(f,entries.toArray(new MenuEntry[0])));
    }
    @Test public void sameIdAtAnotherLocationCannotBeUsed() throws Exception {
        assertArrayEquals(new MenuEntry[]{cancel,altar},filter(fixture(),cancel,altar,
            entry(MenuAction.WIDGET_TARGET_ON_GAME_OBJECT,"Use",13197,45,38,-1)));
    }
    @Test public void anotherWorldViewCannotBeTargeted() throws Exception {
        assertArrayEquals(new MenuEntry[]{cancel,altar},filter(fixture(),cancel,altar,
            entry(MenuAction.WIDGET_TARGET_ON_GAME_OBJECT,"Use",13197,35,38,5)));
    }
    @Test public void noAltarUnderMouseLeavesCancelOnly() throws Exception {
        MenuEntry player=entry(MenuAction.WIDGET_TARGET_ON_PLAYER,"Use",1,0,0,-1);
        assertArrayEquals(new MenuEntry[]{cancel},filter(fixture(),cancel,player));
    }
    @Test public void nativePlayerActionsAreRemovedByActiveAltarFilter() throws Exception {
        for (MenuAction action:MenuAction.values()) {
            if (!action.name().contains("PLAYER") || action==MenuAction.RUNELITE_PLAYER) continue;
            MenuEntry player=entry(action,"Player action",1,0,0,-1);
            assertArrayEquals(action.name(),new MenuEntry[]{cancel,altar},
                filter(fixture(),cancel,player,altar));
        }
    }
    @Test public void cancellingBoneSelectionRestoresPlayerOptions() throws Exception {
        OfferTargetTest.Fixture f=fixture();f.cm.put("isWidgetSelected",false);
        MenuEntry player=entry(MenuAction.WIDGET_TARGET_ON_PLAYER,"Use",1,0,0,-1);
        assertArrayEquals(new MenuEntry[]{cancel,player},filter(f,cancel,player));
    }
    @Test public void notedBonesDoNotActivateAltarFilter() throws Exception {
        OfferTargetTest.Fixture f=fixture();f.im.put("getNote",799);
        MenuEntry player=entry(MenuAction.WIDGET_TARGET_ON_PLAYER,"Use",1,0,0,-1);
        assertEquals(2,filter(f,cancel,player).length);
    }
    @Test public void settingCanDisableAltarFilter() throws Exception {
        OfferTargetTest.Fixture f=fixture();config(f,new PohPrayerConfig(){@Override public boolean altarOnly(){return false;}});
        assertEquals(2,filter(f,cancel,entry(MenuAction.WIDGET_TARGET_ON_PLAYER,"Use",1,0,0,-1)).length);
    }
    @Test public void interfaceControlsRemainAvailable() throws Exception {
        MenuEntry tab=entry(MenuAction.CC_OP,"",0,0,0,-1);
        assertArrayEquals(new MenuEntry[]{cancel,altar,tab},filter(fixture(),cancel,altar,tab));
    }
    @Test public void cachedAltarOutsideHouseDoesNotRestrictTargets() throws Exception {
        OfferTargetTest.Fixture f=fixture();f.wm.put("isInstance",false);
        MenuEntry player=entry(MenuAction.WIDGET_TARGET_ON_PLAYER,"Use",1,0,0,-1);
        assertArrayEquals(new MenuEntry[]{cancel,player,altar},filter(f,cancel,player,altar));
    }
    @Test public void missingWorldDoesNotActivateAltarTargetFilter() throws Exception {
        OfferTargetTest.Fixture f=fixture();f.cm.remove("getTopLevelWorldView");
        MenuEntry player=entry(MenuAction.WIDGET_TARGET_ON_PLAYER,"Use",1,0,0,-1);
        assertArrayEquals(new MenuEntry[]{cancel,player,altar},filter(f,cancel,player,altar));
    }
    @Test public void instanceWithoutPohAltarDoesNotRestrictTargets() throws Exception {
        OfferTargetTest.Fixture f=fixture();
        Field field=PohPrayerPlugin.class.getDeclaredField("altars");field.setAccessible(true);
        ((List<?>)field.get(f.plugin)).clear();
        MenuEntry player=entry(MenuAction.WIDGET_TARGET_ON_PLAYER,"Use",1,0,0,-1);
        assertArrayEquals(new MenuEntry[]{cancel,player},filter(f,cancel,player));
    }
    @Test public void buildingModeDoesNotActivateAltarTargetFilter() throws Exception {
        OfferTargetTest.Fixture f=fixture();f.cm.put("getVarbitValue",1);
        MenuEntry player=entry(MenuAction.WIDGET_TARGET_ON_PLAYER,"Use",1,0,0,-1);
        assertArrayEquals(new MenuEntry[]{cancel,player,altar},filter(f,cancel,player,altar));
    }
    @Test public void cachedAltarInAnotherWorldDoesNotRestrictTargets() throws Exception {
        OfferTargetTest.Fixture f=fixture();
        f.cm.put("getTopLevelWorldView",Proxy.newProxyInstance(WorldView.class.getClassLoader(),
            new Class<?>[]{WorldView.class},(p,m,a)->m.getName().equals("isInstance")?true:
                m.getName().equals("getId")?5:null));
        MenuEntry player=entry(MenuAction.WIDGET_TARGET_ON_PLAYER,"Use",1,0,0,-1);
        assertArrayEquals(new MenuEntry[]{cancel,player,altar},filter(f,cancel,player,altar));
    }
}
