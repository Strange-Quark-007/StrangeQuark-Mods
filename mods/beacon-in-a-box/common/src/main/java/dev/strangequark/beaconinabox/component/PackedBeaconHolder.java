package dev.strangequark.beaconinabox.component;

import org.jetbrains.annotations.Nullable;

public interface PackedBeaconHolder {

    @Nullable
    PackedBeaconData beaconInABox$getPackedBeacon();

    void beaconInABox$setPackedBeacon(@Nullable PackedBeaconData data);

    default boolean beaconInABox$isPackedBeacon() {
        return beaconInABox$getPackedBeacon() != null;
    }
}
