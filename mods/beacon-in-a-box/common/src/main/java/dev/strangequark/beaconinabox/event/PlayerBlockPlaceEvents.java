package dev.strangequark.beaconinabox.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;


public final class PlayerBlockPlaceEvents {

    private PlayerBlockPlaceEvents() {
    }

    public static final Event<Before> BEFORE = Event.create(listeners -> (level, player, pos, state, context) -> {
        for (Before listener : listeners) {
            InteractionResult result = listener.beforeBlockPlace(level, player, pos, state, context);
            if (result != InteractionResult.PASS) {
                return result;
            }
        }
        return InteractionResult.PASS;
    });

    public static final Event<After> AFTER = Event.create(listeners -> (level, player, pos, state, blockEntity) -> {
        for (After listener : listeners) {
            listener.afterBlockPlace(level, player, pos, state, blockEntity);
        }
    });

    @FunctionalInterface
    public interface Before {
        InteractionResult beforeBlockPlace(Level level, @Nullable Player player, BlockPos pos, BlockState state, BlockPlaceContext context);
    }

    @FunctionalInterface
    public interface After {
        void afterBlockPlace(Level level, @Nullable Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity);
    }
}
