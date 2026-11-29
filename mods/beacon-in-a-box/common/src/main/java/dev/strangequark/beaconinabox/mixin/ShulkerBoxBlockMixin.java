package dev.strangequark.beaconinabox.mixin;

import dev.strangequark.beaconinabox.component.PackedBeaconHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ShulkerBoxBlock.class)
public class ShulkerBoxBlockMixin {

    @Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
    private void onUseWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        if (level.getBlockEntity(pos) instanceof PackedBeaconHolder holder && holder.beaconInABox$isPackedBeacon()) {
            if (!level.isClientSide()) {
                player.sendOverlayMessage(Component.translatableWithFallback("message.beaconinabox.locked", "This shulker box is sealed with a packed beacon."));
            }
            cir.setReturnValue(InteractionResult.CONSUME);
        }
    }

    @Inject(method = "getDrops", at = @At("RETURN"))
    private void onGetDrops(BlockState state, LootParams.Builder builder, CallbackInfoReturnable<List<ItemStack>> cir) {
        BlockEntity blockEntity = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (blockEntity instanceof ShulkerBoxBlockEntity shulker && ((PackedBeaconHolder) shulker).beaconInABox$isPackedBeacon()) {
            for (ItemStack drop : cir.getReturnValue()) {
                drop.applyComponents(shulker.collectComponents());
            }
        }
    }

    @Inject(method = "playerWillDestroy", at = @At("HEAD"))
    private void onPlayerWillDestroy(Level level, BlockPos pos, BlockState state, Player player, CallbackInfoReturnable<BlockState> cir) {
        if (!level.isClientSide() && player.preventsBlockDrops()
                && level.getBlockEntity(pos) instanceof ShulkerBoxBlockEntity shulker
                && shulker.isEmpty()
                && ((PackedBeaconHolder) shulker).beaconInABox$isPackedBeacon()) {
            ItemStack stack = new ItemStack(state.getBlock());
            stack.applyComponents(shulker.collectComponents());
            ItemEntity drop = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
            drop.setDefaultPickUpDelay();
            level.addFreshEntity(drop);
        }
    }
}
