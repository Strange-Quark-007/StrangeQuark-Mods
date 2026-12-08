package dev.strangequark.revertzombiereinforcement;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class RevertZombieReinforcement implements ModInitializer {

    @Override
    public void onInitialize() {
        CommonClass.RULE_REVERT_ZOMBIE_REINFORCEMENT = Registry.register(
                BuiltInRegistries.GAME_RULE,
                Identifier.fromNamespaceAndPath(Constants.MOD_ID, "revert_zombie_reinforcement"),
                CommonClass.createGameRule()
        );
    }
}

