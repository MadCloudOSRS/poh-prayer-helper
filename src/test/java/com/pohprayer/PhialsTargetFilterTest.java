package com.pohprayer;

import net.runelite.api.MenuAction;
import org.junit.Test;
import static org.junit.Assert.*;

public class PhialsTargetFilterTest {
    private boolean removed(MenuAction type,String option,int world,int npc) {
        return PrayerRules.removeForPhials(type,option,world,npc,-1,125);
    }
    @Test public void actualUseOnPhialsRemains() {
        assertFalse(removed(MenuAction.WIDGET_TARGET_ON_NPC,"Use",-1,125));
        assertFalse(removed(MenuAction.ITEM_USE_ON_NPC,"Use",-1,125));
    }
    @Test public void anotherNpcCannotBeTargeted() {
        assertTrue(removed(MenuAction.WIDGET_TARGET_ON_NPC,"Use",-1,126));
    }
    @Test public void sameIndexInAnotherWorldCannotBeTargeted() {
        assertTrue(removed(MenuAction.WIDGET_TARGET_ON_NPC,"Use",1,125));
    }
    @Test public void objectCannotBeTargetedEvenWithSameNumericId() {
        assertTrue(removed(MenuAction.WIDGET_TARGET_ON_GAME_OBJECT,"Use",-1,125));
    }
    @Test public void groundItemsCannotBeTargeted() {
        assertTrue(removed(MenuAction.WIDGET_TARGET_ON_GROUND_ITEM,"Use",-1,125));
    }
    @Test public void nativePlayerActionsAreRemoved() {
        for (MenuAction action:MenuAction.values()) {
            if (action.name().contains("PLAYER") && action!=MenuAction.RUNELITE_PLAYER) {
                assertTrue(action.name(),removed(action,"Player action",-1,125));
            }
        }
    }
    @Test public void inventoryItemTargetsAreRemoved() {
        assertTrue(removed(MenuAction.WIDGET_TARGET_ON_WIDGET,"Use",-1,125));
    }
    @Test public void phialsNativeOptionsAreNotConfusedWithUse() {
        assertTrue(removed(MenuAction.NPC_FIRST_OPTION,"Talk-to",-1,125));
        assertTrue(removed(MenuAction.EXAMINE_NPC,"Examine",-1,125));
    }
    @Test public void spellCastDoesNotPassTheFilter() {
        assertTrue(removed(MenuAction.WIDGET_TARGET_ON_NPC,"Cast",-1,125));
    }
    @Test public void cancelAndInterfaceControlsStayAvailable() {
        assertFalse(removed(MenuAction.CANCEL,"Cancel",-1,0));
        assertFalse(removed(MenuAction.CC_OP,"",-1,0));
        assertFalse(removed(MenuAction.RUNELITE_OVERLAY,"Configure",-1,0));
    }
}
