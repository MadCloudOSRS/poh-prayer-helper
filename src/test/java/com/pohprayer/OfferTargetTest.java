package com.pohprayer;

import java.lang.reflect.*;
import java.util.*;
import net.runelite.api.*;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.widgets.Widget;
import org.junit.Test;
import static org.junit.Assert.*;

public class OfferTargetTest {
    private static <T> T stub(Class<T> type,Map<String,Object> values) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(),new Class<?>[]{type},(proxy,method,args)-> {
            if (method.getName().equals("setMenuEntries")) {values.put("getMenuEntries",args[0]);return null;}
            if (values.containsKey(method.getName())) return values.get(method.getName());
            if (method.getReturnType()==boolean.class) return false;
            if (method.getReturnType()==int.class) return 0;
            return null;
        }));
    }
    static final class Fixture {
        final Map<String,Object> cm=new HashMap<>(), mm=new HashMap<>(), im=new HashMap<>(), wm=new HashMap<>();
        final PohPrayerPlugin plugin=new PohPrayerPlugin();
        Fixture() throws Exception {
            WorldPoint position=new WorldPoint(3200,3200,0);
            wm.put("getId",-1);wm.put("isInstance",true);
            WorldView world=stub(WorldView.class,wm);
            cm.put("getTopLevelWorldView",world);
            GameObject altar=stub(GameObject.class,Map.of("getId",13197,"getWorldLocation",position,"getWorldView",world,
                "getSceneMinLocation",new Point(35,38),"getSceneMaxLocation",new Point(36,38)));
            Player player=stub(Player.class,Map.of("getWorldLocation",position));
            mm.put("getType",MenuAction.WIDGET_TARGET_ON_GAME_OBJECT); mm.put("getOption","Use");
            mm.put("getIdentifier",13197); mm.put("getParam0",35); mm.put("getParam1",38); mm.put("getWorldViewId",-1);
            im.put("getNote",-1); im.put("getName","Dragon bones");
            cm.put("getLocalPlayer",player); cm.put("isWidgetSelected",true);
            cm.put("getSelectedWidget",stub(Widget.class,Map.of("getItemId",536)));
            cm.put("getItemDefinition",stub(ItemComposition.class,im));
            cm.put("getMenuEntries",new MenuEntry[]{stub(MenuEntry.class,mm)});
            Field f=PohPrayerPlugin.class.getDeclaredField("client"); f.setAccessible(true); f.set(plugin,stub(Client.class,cm));
            f=PohPrayerPlugin.class.getDeclaredField("altars"); f.setAccessible(true);
            ((List<GameObject>)f.get(plugin)).add(altar);
        }
    }
    @Test public void actualBoneToAltarEntryIsGreen() throws Exception { assertTrue(new Fixture().plugin.validOffer()); }
    @Test public void notedBonesCannotBeGreen() throws Exception { Fixture f=new Fixture(); f.im.put("getNote",799); assertFalse(f.plugin.validOffer()); }
    @Test public void anotherItemCannotBeGreen() throws Exception { Fixture f=new Fixture(); f.im.put("getName","Coins"); assertFalse(f.plugin.validOffer()); }
    @Test public void prayingCannotBeGreen() throws Exception { Fixture f=new Fixture(); f.mm.put("getType",MenuAction.GAME_OBJECT_FIRST_OPTION); assertFalse(f.plugin.validOffer()); }
    @Test public void npcOnTopOfAltarCannotBeGreen() throws Exception { Fixture f=new Fixture(); f.mm.put("getType",MenuAction.WIDGET_TARGET_ON_NPC); assertFalse(f.plugin.validOffer()); }
    @Test public void sameIdElsewhereCannotBeGreen() throws Exception { Fixture f=new Fixture(); f.mm.put("getParam0",40); assertFalse(f.plugin.validOffer()); }
    @Test public void differentWorldViewCannotBeGreen() throws Exception { Fixture f=new Fixture(); f.mm.put("getWorldViewId",1); assertFalse(f.plugin.validOffer()); }
    @Test public void openMenuCannotBeGreen() throws Exception { Fixture f=new Fixture(); f.cm.put("isMenuOpen",true); assertFalse(f.plugin.validOffer()); }
    @Test public void unselectedBonesCannotBeGreen() throws Exception { Fixture f=new Fixture(); f.cm.put("isWidgetSelected",false); assertFalse(f.plugin.validOffer()); }
    @Test public void rememberedSelectionWorksWhenSelectedWidgetHasNoItem() throws Exception {
        Fixture f=new Fixture(); f.cm.put("getSelectedWidget",stub(Widget.class,Map.of("getItemId",-1)));
        Field id=PohPrayerPlugin.class.getDeclaredField("selectedItemId"); id.setAccessible(true); id.set(f.plugin,536);
        assertTrue(f.plugin.validOffer());
    }
    @Test public void rememberedNotedSelectionIsStillRejected() throws Exception {
        Fixture f=new Fixture(); f.cm.remove("getSelectedWidget"); f.im.put("getNote",799);
        Field id=PohPrayerPlugin.class.getDeclaredField("selectedItemId"); id.setAccessible(true); id.set(f.plugin,537);
        assertFalse(f.plugin.validOffer());
    }
    @Test public void onlyNotedBonesActivateOutdoorRestriction() throws Exception {
        Fixture f=new Fixture(); assertFalse(f.plugin.selectedNotedBones());
        f.im.put("getNote",799); assertTrue(f.plugin.selectedNotedBones());
        f.im.put("getName","Oak plank"); assertFalse(f.plugin.selectedNotedBones());
        f.im.put("getName","Dragon bones"); f.cm.put("isWidgetSelected",false); assertFalse(f.plugin.selectedNotedBones());
    }
}
