package com.cloudshift.pohprayer;

import java.awt.event.KeyEvent;
import javax.inject.Inject;
import net.runelite.client.input.KeyListener;

final class PhialsKeys implements KeyListener {
    @Inject private PohPrayerPlugin plugin;
    @Inject private PohPrayerConfig config;
    private int held=-1;
    private boolean typed;
    private char original=KeyEvent.CHAR_UNDEFINED;
    synchronized void reset() { held=-1; typed=false; original=KeyEvent.CHAR_UNDEFINED; }
    @Override public synchronized void keyPressed(KeyEvent e) {
        if (held==e.getKeyCode()) { e.consume(); return; }
        if (held!=-1 || e.isConsumed() || !plugin.exchangeReady() || !config.allKey().matches(e)) return;
        held=e.getKeyCode(); typed=false; original=e.getKeyChar();
        e.setKeyCode(KeyEvent.VK_3); e.setKeyChar('3');
    }
    @Override public synchronized void keyTyped(KeyEvent e) {
        if (held==-1 || original==KeyEvent.CHAR_UNDEFINED || e.getKeyChar()!=original) return;
        if (typed) { e.consume(); return; }
        typed=true; e.setKeyChar('3');
    }
    @Override public synchronized void keyReleased(KeyEvent e) {
        if (held!=e.getKeyCode()) return;
        e.setKeyCode(KeyEvent.VK_3); e.setKeyChar('3'); reset();
    }
}
