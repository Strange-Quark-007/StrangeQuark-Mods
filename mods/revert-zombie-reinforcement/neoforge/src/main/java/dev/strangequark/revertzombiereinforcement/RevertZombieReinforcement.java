package dev.strangequark.revertzombiereinforcement;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(Constants.MOD_ID)
public class RevertZombieReinforcement {

    public RevertZombieReinforcement(IEventBus modEventBus) {
        modEventBus.addListener(this::onRegister);
    }

    private void onRegister(RegisterEvent event) {
        event.register(Registries.GAME_RULE, helper -> {
            CommonClass.RULE_REVERT_ZOMBIE_REINFORCEMENT = CommonClass.createGameRule();
            helper.register(
                    Identifier.fromNamespaceAndPath(Constants.MOD_ID, "revert_zombie_reinforcement"),
                    CommonClass.RULE_REVERT_ZOMBIE_REINFORCEMENT
            );
        });
    }
}

