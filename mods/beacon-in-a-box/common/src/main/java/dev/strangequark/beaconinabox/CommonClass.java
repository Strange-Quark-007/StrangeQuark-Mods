package dev.strangequark.beaconinabox;

import dev.strangequark.beaconinabox.beacon.BeaconPacker;
import dev.strangequark.beaconinabox.beacon.BeaconUnpacker;
import dev.strangequark.beaconinabox.event.PlayerBlockPlaceEvents;

public class CommonClass {

    public static void init() {
        PlayerBlockPlaceEvents.BEFORE.register(BeaconUnpacker::onBeforePlace);
        PlayerBlockPlaceEvents.AFTER.register(BeaconPacker::onAfterPlace);
    }
}
