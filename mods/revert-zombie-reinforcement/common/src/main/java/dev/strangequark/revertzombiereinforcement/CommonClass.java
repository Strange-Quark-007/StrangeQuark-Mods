package dev.strangequark.revertzombiereinforcement;

import com.mojang.serialization.Codec;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRuleType;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;

public class CommonClass {

    public static GameRule<Boolean> RULE_REVERT_ZOMBIE_REINFORCEMENT;

    public static GameRule<Boolean> createGameRule() {
        return new GameRule<>(
                GameRuleCategory.MOBS,
                GameRuleType.BOOL,
                BooleanArgument.INSTANCE,
                GameRuleTypeVisitor::visitBoolean,
                Codec.BOOL,
                value -> value ? 1 : 0,
                true,
                FeatureFlagSet.of()
        );
    }
}
