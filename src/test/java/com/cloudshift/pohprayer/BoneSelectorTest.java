package com.cloudshift.pohprayer;

import java.awt.Rectangle;
import java.lang.reflect.Proxy;
import java.util.*;
import net.runelite.api.*;
import net.runelite.api.widgets.Widget;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoneSelectorTest {
    private final Rectangle target=new Rectangle(50,280,64,64);
    private static <T> T stub(Class<T> type,Map<String,Object> values) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(),new Class<?>[]{type},(proxy,method,args)-> {
            if (method.getName().equals("getItemDefinition")) return ((Map<?,?>)values.get("items")).get(args[0]);
            if (values.containsKey(method.getName())) return values.get(method.getName());
            if (method.getReturnType()==boolean.class) return false;
            if (method.getReturnType()==int.class) return 0;
            return null;
        }));
    }
    @Test public void lowerRowHasPriority() {
        assertTrue(BoneSelector.prefer(new Rectangle(240,300,32,32),new Rectangle(140,264,32,32),target));
    }
    @Test public void nearestBoneWinsWithinBottomRow() {
        assertTrue(BoneSelector.prefer(new Rectangle(140,300,32,32),new Rectangle(240,300,32,32),target));
        assertFalse(BoneSelector.prefer(new Rectangle(240,300,32,32),new Rectangle(140,300,32,32),target));
    }
    @Test public void movedOfferBoxChangesRecommendedColumn() {
        assertTrue(BoneSelector.prefer(new Rectangle(240,300,32,32),new Rectangle(140,300,32,32),new Rectangle(300,280,64,64)));
    }
    private Widget child(int id,int x,int y) {
        return stub(Widget.class,Map.of("getItemId",id,"getItemQuantity",1,"getBounds",new Rectangle(x,y,32,32)));
    }
    @Test public void ignoresNotesCoinsAndEmptySlotsAndUpdatesAfterOffering() {
        Map<String,Object> inv=new HashMap<>();inv.put("getBounds",new Rectangle(140,100,180,250));
        inv.put("getChildren",new Widget[]{child(536,140,264),child(536,180,300),child(537,140,300),child(995,140,336)});
        Widget inventory=stub(Widget.class,inv);
        Client client=stub(Client.class,Map.of("items",Map.of(
            536,stub(ItemComposition.class,Map.of("getName","Dragon bones","getNote",-1)),
            537,stub(ItemComposition.class,Map.of("getName","Dragon bones","getNote",799)),
            995,stub(ItemComposition.class,Map.of("getName","Coins","getNote",-1)))));
        assertEquals(new Rectangle(180,300,32,32),BoneSelector.find(client,inventory,target));
        inv.put("getChildren",new Widget[]{child(536,140,264),child(537,140,300)});
        assertEquals(new Rectangle(140,264,32,32),BoneSelector.find(client,inventory,target));
        inv.put("getChildren",new Widget[]{child(537,140,300)});
        assertNull(BoneSelector.find(client,inventory,target));
    }
    @Test public void noInventoryItemsMeansNoMarker() {
        assertNull(BoneSelector.find(null,stub(Widget.class,Map.of()),target));
    }
    @Test public void newOffsetDefaultIs36() {
        assertEquals(36,new PohPrayerConfig(){}.offsetX());
    }
}
