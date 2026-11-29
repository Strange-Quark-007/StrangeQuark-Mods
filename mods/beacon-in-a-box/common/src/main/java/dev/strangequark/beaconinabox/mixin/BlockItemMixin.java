package dev.strangequark.beaconinabox.mixin;

import dev.strangequark.beaconinabox.event.PlayerBlockPlaceEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin {

    @Shadow
    @Nullable
    protected abstract BlockState getPlacementState(BlockPlaceContext context);

    @Inject(method = "place", at = @At("HEAD"), cancellable = true)
    private void onBeforePlace(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (!context.canPlace()) {
            return;
        }
        BlockState state = this.getPlacementState(context);
        if (state == null) {
            return;
        }
        InteractionResult result = PlayerBlockPlaceEvents.BEFORE.invoker().beforeBlockPlace(
                context.getLevel(),
                context.getPlayer(),
                context.getClickedPos(),
                state,
                context);
        if (result != InteractionResult.PASS) {
            cir.setReturnValue(result);
        }
    }

    @Inject(method = "place", at = @At("RETURN"))
    private void onAfterPlaceBlock(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (cir.getReturnValue().consumesAction()) {
            Level level = context.getLevel();
            BlockPos pos = context.getClickedPos();
            PlayerBlockPlaceEvents.AFTER.invoker().afterBlockPlace(
                    level,
                    context.getPlayer(),
                    pos,
                    level.getBlockState(pos),
                    level.getBlockEntity(pos));
        }
    }
}
