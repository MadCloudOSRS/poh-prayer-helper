package com.cloudshift.pohprayer;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public final class PohPrayerLauncher {
    public static void main(String[] args) throws Exception {
        if (args.length==1 && args[0].equals("--verify-package")) {
            for (Class<?> c:new Class<?>[]{PohPrayerPlugin.class,PohPrayerConfig.class,PrayerOverlay.class,OfferOverlay.class,BoneSelector.class,PhialsKeys.class}) {
                c.getDeclaredConstructors(); c.getDeclaredMethods(); c.getDeclaredFields();
            }
            if (PohPrayerLauncher.class.getResource("/net/runelite/client/runelite.properties")==null)
                throw new IllegalStateException("RuneLite runtime missing");
            if (PohPrayerLauncher.class.getResource("/runelite-plugin.properties")==null)
                throw new IllegalStateException("Plugin metadata missing");
            System.out.println("PoH Prayer Helper package OK; Java "+System.getProperty("java.version")+"; "+System.getProperty("os.name")+" "+System.getProperty("os.arch"));
            return;
        }
        ExternalPluginManager.loadBuiltin(PohPrayerPlugin.class);
        RuneLite.main(args);
    }
}
