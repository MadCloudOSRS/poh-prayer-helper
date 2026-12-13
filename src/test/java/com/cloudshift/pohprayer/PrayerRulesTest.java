package com.cloudshift.pohprayer;

import java.awt.Point;
import net.runelite.api.MenuAction;
import org.junit.Test;
import static org.junit.Assert.*;

public class PrayerRulesTest {
    @Test public void feeInExchangeAllIsAccepted() {
        assertTrue(PrayerRules.all("<col=ffffff>Exchange All: 130 coins.</col>"));
        assertTrue(PrayerRules.all("Exchange All: 1,000 coins"));
        assertTrue(PrayerRules.all("All"));
    }
    @Test public void unrelatedDialoguesAreRejected() {
        assertFalse(PrayerRules.all("All right, let's go."));
        assertFalse(PrayerRules.all("Exchange 5: 25 coins."));
        assertFalse(PrayerRules.all("Small"));
    }
    @Test public void bonesNeedAWholeWord() {
        assertTrue(PrayerRules.bones("Superior dragon bones"));
        assertTrue(PrayerRules.bones("Bones"));
        assertFalse(PrayerRules.bones("Bonecrusher"));
        assertFalse(PrayerRules.bones("Bonemeal"));
    }
    @Test public void northWallAltarFacesIntoRoom() {
        assertEquals(new Point(0,-1), PrayerRules.front(35,38,36,38,PohPrayerConfig.Front.AUTO));
    }
    @Test public void eastWallAltarFacesIntoRoom() {
        assertEquals(new Point(-1,0), PrayerRules.front(38,35,38,36,PohPrayerConfig.Front.AUTO));
    }
    @Test public void frontTilesDoNotFallUnderAltar() {
        assertArrayEquals(new Point[]{new Point(35,37),new Point(36,37)},
            PrayerRules.frontTiles(35,38,36,38,new Point(0,-1)));
    }
    @Test public void rotatedFrontTiles() {
        assertArrayEquals(new Point[]{new Point(37,35),new Point(37,36)},
            PrayerRules.frontTiles(38,35,38,36,new Point(-1,0)));
    }
    @Test public void behindFilterKeepsAdjacentRoomsAndFrontObjects() {
        assertTrue(PrayerRules.behind(35,38,36,38,35,39,new Point(0,-1)));
        assertFalse(PrayerRules.behind(35,38,36,38,35,40,new Point(0,-1)));
        assertFalse(PrayerRules.behind(35,38,36,38,35,37,new Point(0,-1)));
        assertFalse(PrayerRules.behind(35,38,36,38,35,38,new Point(0,-1)));
    }
    @Test public void objectFilterNeverTreatsPlayerOrNpcAsObject() {
        assertTrue(PrayerRules.objectAction(MenuAction.WIDGET_TARGET_ON_GAME_OBJECT));
        assertFalse(PrayerRules.objectAction(MenuAction.WIDGET_TARGET_ON_PLAYER));
        assertFalse(PrayerRules.objectAction(MenuAction.NPC_FIRST_OPTION));
        assertFalse(PrayerRules.objectAction(MenuAction.WIDGET_TARGET_ON_WIDGET));
    }
}
