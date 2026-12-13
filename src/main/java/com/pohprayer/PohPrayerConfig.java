package com.pohprayer;

import java.awt.event.KeyEvent;
import net.runelite.client.config.*;

@ConfigGroup("pohPrayerHelper")
public interface PohPrayerConfig extends Config {
    enum Front { AUTO, NORTH, EAST, SOUTH, WEST }
    @ConfigItem(keyName="hidePray", name="Hide Pray", description="Remove Pray/Pray-at on chapel altars", position=0)
    default boolean hidePray() { return true; }
    @ConfigItem(keyName="hideWalk", name="Hide Walk on altar", description="Hide Walk here only over the altar; the two front tiles and normal floor remain walkable", position=1)
    default boolean hideWalk() { return true; }
    @ConfigItem(keyName="blockBehind", name="Block objects behind altar", description="Remove object actions behind the altar in its room; experimental", position=2)
    default boolean blockBehind() { return true; }
    @ConfigItem(keyName="remap", name="Remap Phials All", description="One physical keypress maps to option 3 in the verified Phials exchange dialogue", position=3)
    default boolean remap() { return true; }
    @ConfigItem(keyName="allKey", name="Phials All key", description="Default Space; only active after using an item on Phials", position=4)
    default Keybind allKey() { return new Keybind(KeyEvent.VK_SPACE, 0); }
    @ConfigItem(keyName="markers", name="Highlight targets", description="Phials, House advertisement and chapel altar highlights", position=5)
    default boolean markers() { return true; }
    @ConfigItem(keyName="tiles", name="Mark two front tiles", description="Mark the two tiles directly in front of the altar", position=6)
    default boolean tiles() { return true; }
    @ConfigItem(keyName="front", name="Altar front", description="AUTO faces the room centre; override if needed for your layout", position=7)
    default Front front() { return Front.AUTO; }
    @ConfigItem(keyName="offerBox", name="Offer indicator", description="Visual click-through square next to inventory; green when the entire box covers altar clickbox, or a live bone-to-altar target is verified; orange means partial overlap", position=8)
    default boolean offerBox() { return true; }
    @Range(min=20,max=120)
    @ConfigItem(keyName="boxSize", name="Indicator size", description="Square width and height in canvas pixels", position=9)
    default int boxSize() { return 64; }
    @Range(min=-250,max=250)
    @ConfigItem(keyName="offsetX", name="Indicator X offset", description="Horizontal offset with extra clearance for HP/prayer bars; clamped to the viewport", position=10)
    default int offsetX() { return 36; }
    @Range(min=-400,max=400)
    @ConfigItem(keyName="offsetY", name="Indicator Y offset", description="Vertical offset relative to the bottom of the inventory", position=11)
    default int offsetY() { return 0; }
    @ConfigItem(keyName="phialsOnly", name="Notes target Phials only", description="Only outside houses in the Rimmington portal area, within 20 tiles of Phials, while noted bones are selected; Cancel and interface controls remain", position=12)
    default boolean phialsOnly() { return true; }
    @ConfigItem(keyName="highlightBone", name="Highlight closest bottom bone", description="Mark the unnoted bone on the lowest occupied inventory row closest to the Offer indicator", position=13)
    default boolean highlightBone() { return true; }
    @ConfigItem(keyName="altarOnly", name="Bones target altar only", description="Only inside a PoH near a supported chapel altar, while unnoted bones are selected; Cancel and interface controls remain", position=14)
    default boolean altarOnly() { return true; }
}
