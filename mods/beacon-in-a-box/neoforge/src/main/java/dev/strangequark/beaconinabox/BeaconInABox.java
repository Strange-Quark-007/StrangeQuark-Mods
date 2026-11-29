package dev.strangequark.beaconinabox;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class BeaconInABox {

    public BeaconInABox(IEventBus eventBus) {
        CommonClass.init();
    }
}

