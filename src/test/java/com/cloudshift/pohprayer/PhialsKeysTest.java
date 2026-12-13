package com.cloudshift.pohprayer;

import java.awt.Canvas;
import java.awt.event.KeyEvent;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class PhialsKeysTest {
    private final Canvas source=new Canvas();
    private KeyEvent event(int type,int code,char ch) {
        return new KeyEvent(source,type,1L,0,code,ch) {
            @Override public int getExtendedKeyCode() { return getKeyCode(); }
        };
    }
    private PhialsKeys listener(boolean ready) throws Exception {
        PhialsKeys k=new PhialsKeys();
        PohPrayerPlugin plugin=new PohPrayerPlugin() { @Override boolean exchangeReady() { return ready; } };
        Field f=PhialsKeys.class.getDeclaredField("plugin"); f.setAccessible(true); f.set(k,plugin);
        f=PhialsKeys.class.getDeclaredField("config"); f.setAccessible(true); f.set(k,new PohPrayerConfig(){});
        return k;
    }
    @Test public void spaceOutsideExchangePassesUnmodified() throws Exception {
        PhialsKeys k=listener(false); KeyEvent e=event(KeyEvent.KEY_PRESSED,KeyEvent.VK_SPACE,' ');
        k.keyPressed(e); assertEquals(KeyEvent.VK_SPACE,e.getKeyCode()); assertFalse(e.isConsumed());
    }
    @Test public void mapsPressTypedReleaseAndSuppressesRepeat() throws Exception {
        PhialsKeys k=listener(true);
        KeyEvent p=event(KeyEvent.KEY_PRESSED,KeyEvent.VK_SPACE,' '); k.keyPressed(p);
        assertEquals(KeyEvent.VK_3,p.getKeyCode());
        KeyEvent t=event(KeyEvent.KEY_TYPED,KeyEvent.VK_UNDEFINED,' '); k.keyTyped(t); assertEquals('3',t.getKeyChar());
        KeyEvent repeat=event(KeyEvent.KEY_PRESSED,KeyEvent.VK_SPACE,' '); k.keyPressed(repeat); assertTrue(repeat.isConsumed());
        KeyEvent repeatTyped=event(KeyEvent.KEY_TYPED,KeyEvent.VK_UNDEFINED,' '); k.keyTyped(repeatTyped); assertTrue(repeatTyped.isConsumed());
        KeyEvent r=event(KeyEvent.KEY_RELEASED,KeyEvent.VK_SPACE,' '); k.keyReleased(r); assertEquals(KeyEvent.VK_3,r.getKeyCode());
        KeyEvent after=event(KeyEvent.KEY_TYPED,KeyEvent.VK_UNDEFINED,' '); k.keyTyped(after); assertEquals(' ',after.getKeyChar());
    }
    @Test public void otherTypedKeyIsNotChangedWhileSpaceHeld() throws Exception {
        PhialsKeys k=listener(true); k.keyPressed(event(KeyEvent.KEY_PRESSED,KeyEvent.VK_SPACE,' '));
        KeyEvent e=event(KeyEvent.KEY_TYPED,KeyEvent.VK_UNDEFINED,'x'); k.keyTyped(e);
        assertEquals('x',e.getKeyChar()); assertFalse(e.isConsumed());
    }
    @Test public void focusResetReleasesRemapState() throws Exception {
        PhialsKeys k=listener(true); k.keyPressed(event(KeyEvent.KEY_PRESSED,KeyEvent.VK_SPACE,' ')); k.reset();
        KeyEvent e=event(KeyEvent.KEY_TYPED,KeyEvent.VK_UNDEFINED,' '); k.keyTyped(e); assertEquals(' ',e.getKeyChar());
    }
}
