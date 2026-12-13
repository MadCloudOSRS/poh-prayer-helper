package com.cloudshift.pohprayer;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.Area;
import org.junit.Test;
import static org.junit.Assert.*;
import net.runelite.client.ui.overlay.OverlayLayer;

public class OverlayPlacementTest {
    private final Rectangle box=new Rectangle(50,50,40,40);
    @Test public void alignedCameraIsGreenWithoutSelectionOrHover() {
        assertEquals(PrayerRules.OfferState.GREEN, PrayerRules.offerState(new Rectangle(0,0,200,200),box,
            new Point(220,100),false,false,false));
    }
    @Test public void alignedCameraStaysGreenWhileSelectingBonesInInventory() {
        assertEquals(PrayerRules.OfferState.GREEN, PrayerRules.offerState(new Rectangle(0,0,200,200),box,
            new Point(220,100),false,true,false));
    }
    @Test public void partialCoverageIsAmber() {
        assertEquals(PrayerRules.OfferState.ALIGN, PrayerRules.offerState(new Rectangle(0,0,70,200),box,
            new Point(220,100),false,false,false));
    }
    @Test public void missingAltarIsRed() {
        assertEquals(PrayerRules.OfferState.RED, PrayerRules.offerState(null,box,null,false,false,false));
    }
    @Test public void actualBadTargetOverridesAlignedCamera() {
        assertEquals(PrayerRules.OfferState.RED, PrayerRules.offerState(new Rectangle(0,0,200,200),box,
            new Point(60,60),false,true,false));
    }
    @Test public void actualGoodTargetIsGreen() {
        assertEquals(PrayerRules.OfferState.GREEN, PrayerRules.offerState(new Rectangle(0,0,70,200),box,
            new Point(60,60),false,true,true));
    }
    @Test public void openMenuNeverShowsGreen() {
        assertEquals(PrayerRules.OfferState.RED, PrayerRules.offerState(new Rectangle(0,0,200,200),box,
            new Point(60,60),true,true,true));
    }
    @Test public void holesInClickboxCannotGiveFullCoverage() {
        Area a=new Area(new Rectangle(0,0,200,200)); a.subtract(new Area(new Rectangle(60,60,10,10)));
        assertEquals(PrayerRules.OfferState.ALIGN, PrayerRules.offerState(a,box,null,false,false,false));
    }
    @Test public void fixedModeBoxIsWithinActualGameViewport() {
        Rectangle viewport=new Rectangle(4,4,512,334);
        Rectangle actual=PrayerRules.offerBox(new Rectangle(550,205,190,260),viewport,765,503,64,-8,0);
        assertTrue(viewport.contains(actual)); assertEquals(274,actual.y);
    }
    @Test public void statusBarClearanceIsReservedOnResizableLayout() {
        Rectangle inv=new Rectangle(650,400,190,260);
        Rectangle actual=PrayerRules.offerBox(inv,new Rectangle(0,0,900,700),900,700,64,-8,0);
        assertEquals(530,actual.x); assertEquals(596,actual.y);
        assertTrue(inv.x-(actual.x+actual.width)>=48);
    }
    @Test public void extremeSavedOffsetsCannotMoveBoxOffViewport() {
        Rectangle viewport=new Rectangle(4,4,512,334);
        Rectangle actual=PrayerRules.offerBox(new Rectangle(550,205,190,260),viewport,765,503,64,250,400);
        assertTrue(viewport.contains(actual));
    }
    @Test public void worldMarkersAndOfferIndicatorUseSeparateLayers() {
        PrayerOverlay scene=new PrayerOverlay(null,null,null);
        OfferOverlay offer=new OfferOverlay(null,null,null);
        assertEquals(OverlayLayer.ABOVE_SCENE,scene.getLayer());
        assertEquals(OverlayLayer.ABOVE_WIDGETS,offer.getLayer());
        assertTrue(scene.getMenuEntries().isEmpty()); assertTrue(offer.getMenuEntries().isEmpty());
    }
}
