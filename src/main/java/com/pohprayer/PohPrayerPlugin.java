package com.pohprayer;

import com.google.inject.Provides;
import java.awt.Point;
import java.util.*;
import javax.inject.Inject;
import net.runelite.api.*;
import net.runelite.api.events.*;
import net.runelite.api.gameval.ObjectID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.input.KeyManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(name="PoH Prayer Helper", description="PoH prayer markers, live offer indicator and Phials All key", tags={"prayer","poh","altar","phials"})
public class PohPrayerPlugin extends Plugin {
    private static final int RIMMINGTON_PORTAL_REGION = 11826;
    private static final int PHIALS_TARGET_RANGE = 20;
    private static final Set<Integer> ALTARS = Set.of(
        ObjectID.POH_ALTAR_SARADOMIN_1,
        ObjectID.POH_ALTAR_ZAMORAK_1,
        ObjectID.POH_ALTAR_GUTHIX_1,
        ObjectID.POH_ALTAR_SARADOMIN_2,
        ObjectID.POH_ALTAR_ZAMORAK_2,
        ObjectID.POH_ALTAR_GUTHIX_2,
        ObjectID.POH_ALTAR_SARADOMIN_3,
        ObjectID.POH_ALTAR_ZAMORAK_3,
        ObjectID.POH_ALTAR_GUTHIX_3,
        ObjectID.POH_ALTAR_SARADOMIN_4,
        ObjectID.POH_ALTAR_ZAMORAK_4,
        ObjectID.POH_ALTAR_GUTHIX_4,
        ObjectID.POH_ALTAR_SARADOMIN_5,
        ObjectID.POH_ALTAR_ZAMORAK_5,
        ObjectID.POH_ALTAR_GUTHIX_5,
        ObjectID.POH_ALTAR_SARADOMIN_6,
        ObjectID.POH_ALTAR_ZAMORAK_6,
        ObjectID.POH_ALTAR_GUTHIX_6,
        ObjectID.POH_ALTAR_SARADOMIN_7,
        ObjectID.POH_ALTAR_ZAMORAK_7,
        ObjectID.POH_ALTAR_GUTHIX_7);
    @Inject private Client client;
    @Inject private ClientThread clientThread;
    @Inject private PohPrayerConfig config;
    @Inject private ConfigManager configManager;
    @Inject private OverlayManager overlayManager;
    @Inject private PrayerOverlay overlay;
    @Inject private OfferOverlay offerOverlay;
    @Inject private KeyManager keyManager;
    @Inject private PhialsKeys keys;
    private final List<GameObject> altars = new ArrayList<>();
    private final List<TileObject> advertisements = new ArrayList<>();
    private final Set<String> blocked = new HashSet<>();
    private int phialsUntil = -1;
    private int selectedItemId = -1;
    private boolean sawExchange;
    private volatile boolean exchangeReady;

    @Provides PohPrayerConfig provideConfig(ConfigManager m) { return m.getConfig(PohPrayerConfig.class); }
    @Override protected void startUp() {
        // Upgrade the previous default once, preserving custom offsets on future launches.
        if (!"true".equals(configManager.getConfiguration("pohPrayerHelper","offsetDefault36Migrated"))) {
            if ("-8".equals(configManager.getConfiguration("pohPrayerHelper","offsetX")))
                configManager.setConfiguration("pohPrayerHelper","offsetX",36);
            configManager.setConfiguration("pohPrayerHelper","offsetDefault36Migrated",true);
        }
        overlayManager.add(overlay);
        overlayManager.add(offerOverlay);
        keyManager.registerKeyListener(keys);
        clientThread.invoke(this::scan);
    }
    @Override protected void shutDown() {
        overlayManager.remove(overlay);
        overlayManager.remove(offerOverlay);
        keyManager.unregisterKeyListener(keys);
        reset(); keys.reset();
    }
    private void reset() {
        altars.clear(); advertisements.clear(); blocked.clear();
        phialsUntil=-1; sawExchange=false; exchangeReady=false; selectedItemId=-1;
    }
    @Subscribe public void onGameStateChanged(GameStateChanged e) {
        if (e.getGameState()!=GameState.LOGGED_IN) reset();
    }
    @Subscribe public void onFocusChanged(FocusChanged e) { if (!e.isFocused()) keys.reset(); }
    @Subscribe public void onGameTick(GameTick e) { scan(); }
    @Subscribe public void onClientTick(ClientTick e) {
        updateExchange();
        if (!client.isWidgetSelected()) selectedItemId=-1;
    }
    private void scan() {
        altars.clear(); advertisements.clear(); blocked.clear();
        WorldView w=client.getTopLevelWorldView();
        if (client.getGameState()!=GameState.LOGGED_IN || w==null) return;
        Tile[][] plane=w.getScene().getTiles()[w.getPlane()];
        Set<TileObject> objects=Collections.newSetFromMap(new IdentityHashMap<>());
        for (Tile[] row:plane) for (Tile tile:row) {
            if (tile==null) continue;
            Collections.addAll(objects,tile.getGameObjects());
            objects.add(tile.getWallObject()); objects.add(tile.getDecorativeObject()); objects.add(tile.getGroundObject());
        }
        objects.remove(null);
        Map<Integer,String> names=new HashMap<>();
        for (TileObject o:objects) {
            if (o instanceof GameObject && ALTARS.contains(o.getId())) altars.add((GameObject)o);
            String name=names.computeIfAbsent(o.getId(), id -> PrayerRules.clean(client.getObjectDefinition(id).getName()));
            if (name.equals("house advertisement")) advertisements.add(o);
        }
        GameObject a=altar();
        if (a==null) return;
        net.runelite.api.Point min=a.getSceneMinLocation(), max=a.getSceneMaxLocation();
        Point d=front(a);
        for (TileObject o:objects) {
            if (o==a || ALTARS.contains(o.getId())) continue;
            int x=o.getLocalLocation().getSceneX(),y=o.getLocalLocation().getSceneY();
            if (PrayerRules.behind(min.getX(),min.getY(),max.getX(),max.getY(),x,y,d)) {
                blocked.add(objectKey(o.getId(),x,y));
                // Multi-tile game objects can be targeted through any occupied scene tile.
                if (o instanceof GameObject) {
                    GameObject g=(GameObject)o;
                    for (int xx=g.getSceneMinLocation().getX();xx<=g.getSceneMaxLocation().getX();xx++)
                        for (int yy=g.getSceneMinLocation().getY();yy<=g.getSceneMaxLocation().getY();yy++)
                            blocked.add(objectKey(o.getId(),xx,yy));
                }
            }
        }
    }
    private static String objectKey(int id,int x,int y) { return id+":"+x+":"+y; }
    GameObject altar() {
        if (client.getLocalPlayer()==null || client.getVarbitValue(VarbitID.POH_BUILDING_MODE)!=0) return null;
        GameObject nearest=null; int distance=13;
        for (GameObject a:altars) {
            int d=a.getWorldLocation().distanceTo(client.getLocalPlayer().getWorldLocation());
            if (d<distance) { nearest=a; distance=d; }
        }
        return nearest;
    }
    List<TileObject> advertisements() { return advertisements; }
    Point front(GameObject a) {
        net.runelite.api.Point min=a.getSceneMinLocation(), max=a.getSceneMaxLocation();
        return PrayerRules.front(min.getX(),min.getY(),max.getX(),max.getY(),config.front());
    }
    @Subscribe(priority=-100) public void onPostMenuSort(PostMenuSort e) {
        if (client.isMenuOpen()) return;
        GameObject a=altar();
        WorldView world=client.getTopLevelWorldView();
        // A PoH chapel altar in an instanced house is required; a cached altar alone is insufficient.
        boolean altarOnly=world!=null && world.isInstance() && a!=null
            && a.getWorldView().getId()==world.getId() && config.altarOnly() && selectedBones();
        NPC phials=a==null && config.phialsOnly() && selectedNotedBones() ? nearbyPhials() : null;
        if (a==null && phials==null) return;
        MenuEntry[] old=client.getMenuEntries();
        MenuEntry[] kept=Arrays.stream(old).filter(m -> {
            if (altarOnly && PrayerRules.outsideWorldOrItemTarget(m.getType()) && !isAltarTarget(m,a)) return false;
            if (phials!=null && PrayerRules.removeForPhials(m.getType(),m.getOption(),m.getWorldViewId(),
                m.getIdentifier(),phials.getWorldView().getId(),phials.getIndex())) return false;
            return a==null || !remove(m,a);
        }).toArray(MenuEntry[]::new);
        if (kept.length!=old.length) client.setMenuEntries(kept);
    }
    boolean remove(MenuEntry m,GameObject a) {
        if (m.getWorldViewId()!=a.getWorldView().getId()) return false;
        if (config.hideWalk() && m.getType()==MenuAction.WALK) {
            Tile hovered=a.getWorldView().getSelectedSceneTile();
            boolean frontTile=false;
            if (hovered!=null) {
                net.runelite.api.coords.LocalPoint lp=hovered.getLocalLocation();
                net.runelite.api.Point min=a.getSceneMinLocation(), max=a.getSceneMaxLocation();
                frontTile=PrayerRules.isFrontTile(min.getX(),min.getY(),max.getX(),max.getY(),
                    front(a),lp.getSceneX(),lp.getSceneY());
            }
            net.runelite.api.Point mouse=client.getMouseCanvasPosition();
            java.awt.Shape clickbox=a.getClickbox();
            // WALK parameters are canvas coordinates, not destination scene tiles.
            // Keep normal floor movement; always retain the two front-tile destinations.
            return !frontTile && clickbox!=null && mouse!=null && clickbox.contains(mouse.getX(),mouse.getY());
        }
        if (!PrayerRules.objectAction(m.getType())) return false;
        String option=PrayerRules.clean(m.getOption());
        if (config.hidePray() && ALTARS.contains(m.getIdentifier())
            && (option.equals("pray") || option.equals("pray-at"))) return true;
        return config.blockBehind() && blocked.contains(objectKey(m.getIdentifier(),m.getParam0(),m.getParam1()));
    }
    boolean validOffer() {
        GameObject a=altar();
        if (a==null || client.isMenuOpen() || !selectedBones()) return false;
        MenuEntry[] entries=client.getMenuEntries();
        if (entries.length==0) return false;
        return isAltarTarget(entries[entries.length-1],a);
    }
    private boolean isAltarTarget(MenuEntry m,GameObject a) {
        if (m.getType()!=MenuAction.WIDGET_TARGET_ON_GAME_OBJECT && m.getType()!=MenuAction.ITEM_USE_ON_GAME_OBJECT) return false;
        if (!PrayerRules.clean(m.getOption()).equals("use") || m.getIdentifier()!=a.getId()
            || m.getWorldViewId()!=a.getWorldView().getId()) return false;
        net.runelite.api.Point min=a.getSceneMinLocation(), max=a.getSceneMaxLocation();
        return m.getParam0()>=min.getX() && m.getParam0()<=max.getX()
            && m.getParam1()>=min.getY() && m.getParam1()<=max.getY();
    }
    private ItemComposition selectedItem() {
        if (!client.isWidgetSelected()) return null;
        Widget selected=client.getSelectedWidget();
        int id=selected!=null && selected.getItemId()>=0 ? selected.getItemId() : selectedItemId;
        return id<0?null:client.getItemDefinition(id);
    }
    boolean selectedBones() {
        ItemComposition item=selectedItem();
        return item!=null && item.getNote()==-1 && PrayerRules.bones(item.getName());
    }
    boolean selectedNotedBones() {
        ItemComposition item=selectedItem();
        return item!=null && item.getNote()!=-1 && PrayerRules.bones(item.getName());
    }
    private NPC nearbyPhials() {
        WorldView world=client.getTopLevelWorldView();
        Player player=client.getLocalPlayer();
        if (world==null || world.isInstance() || player==null
            || player.getWorldLocation().getPlane()!=0
            || player.getWorldLocation().getRegionID()!=RIMMINGTON_PORTAL_REGION) return null;
        NPC nearest=null; int distance=PHIALS_TARGET_RANGE+1;
        for (NPC n:world.npcs()) {
            if (!PrayerRules.clean(n.getName()).equals("phials")
                || n.getWorldView().getId()!=world.getId()
                || n.getWorldLocation().getPlane()!=0
                || n.getWorldLocation().getRegionID()!=RIMMINGTON_PORTAL_REGION) continue;
            int d=n.getWorldLocation().distanceTo(player.getWorldLocation());
            if (d<distance) { nearest=n; distance=d; }
        }
        return nearest;
    }
    @Subscribe public void onMenuOptionClicked(MenuOptionClicked e) {
        if (e.getMenuAction()==MenuAction.WIDGET_TARGET
            && PrayerRules.clean(e.getMenuOption()).equals("use")
            && (e.getParam1() >>> 16)==(InterfaceID.Inventory.ITEMS >>> 16)) {
            selectedItemId=e.getItemId();
        }
        NPC npc=e.getMenuEntry().getNpc();
        if (npc!=null) {
            boolean exchange=PrayerRules.clean(npc.getName()).equals("phials")
                && (e.getMenuAction()==MenuAction.WIDGET_TARGET_ON_NPC || e.getMenuAction()==MenuAction.ITEM_USE_ON_NPC);
            phialsUntil=exchange?client.getTickCount()+30:-1;
            sawExchange=false; exchangeReady=false;
        }
        // A red indicator is informational; it does not dispatch, redirect or cancel clicks.
    }
    private void updateExchange() {
        exchangeReady=false;
        if (!config.remap() || client.getGameState()!=GameState.LOGGED_IN || client.getTickCount()>phialsUntil) return;
        Widget options=client.getWidget(InterfaceID.Chatmenu.OPTIONS);
        if (options==null || options.isHidden()) {
            if (sawExchange) { phialsUntil=-1; sawExchange=false; }
            return;
        }
        Widget[] children=options.getChildren();
        // Chatmenu has a heading at index 0 and numbered choices starting at index 1.
        if (children==null || children.length<4 || children[3]==null || !PrayerRules.all(children[3].getText())) return;
        if (client.getLocalPlayer()==null) return;
        for (NPC n:client.getTopLevelWorldView().npcs()) {
            if (PrayerRules.clean(n.getName()).equals("phials")
                && n.getWorldLocation().distanceTo(client.getLocalPlayer().getWorldLocation())<=4) {
                exchangeReady=true; sawExchange=true; return;
            }
        }
    }
    boolean exchangeReady() { return exchangeReady; }
}
