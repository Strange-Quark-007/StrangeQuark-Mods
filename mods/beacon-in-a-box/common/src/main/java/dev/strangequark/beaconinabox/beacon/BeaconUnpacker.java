package dev.strangequark.beaconinabox.beacon;

import dev.strangequark.beaconinabox.component.PackedBeaconData;
import dev.strangequark.beaconinabox.component.PackedBeaconHolder;
import dev.strangequark.beaconinabox.mixin.BeaconBlockEntityAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class BeaconUnpacker {

    private BeaconUnpacker() {
    }

    public static InteractionResult onBeforePlace(Level level, @Nullable Player player, BlockPos pos, BlockState state, BlockPlaceContext context) {
        if (level.isClientSide() || player == null || !player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (!state.is(BlockTags.SHULKER_BOXES)) {
            return InteractionResult.PASS;
        }

        PackedBeaconData packed = PackedBeaconData.fromComponents(context.getItemInHand());
        if (packed == null) {
            return InteractionResult.PASS;
        }

        Direction facing = state.hasProperty(ShulkerBoxBlock.FACING)
                ? state.getValue(ShulkerBoxBlock.FACING)
                : Direction.UP;

        BlockPos beaconPos = facing == Direction.UP
                ? pos.above(packed.level())
                : pos.below();

        if (!canPlacePyramid(level, beaconPos, packed.level())) {
            player.sendOverlayMessage(Component.translatableWithFallback("message.beaconinabox.no_space", "Not enough clear space to unpack beacon."));
            syncInventory(player);
            return InteractionResult.FAIL;
        }

        boolean playerInside = isPlayerInsidePyramid(player.getBoundingBox(), beaconPos, packed.level());
        Vec3 safePos = playerInside ? findSafeTeleportPos(level, player, beaconPos, packed.level()) : null;
        if (playerInside && safePos == null) {
            player.sendOverlayMessage(Component.translatableWithFallback("message.beaconinabox.no_space", "Not enough clear space to unpack beacon."));
            syncInventory(player);
            return InteractionResult.FAIL;
        }

        placePyramid(level, beaconPos, state, context.getItemInHand(), packed);
        if (safePos != null) {
            player.teleportTo(safePos.x, safePos.y, safePos.z);
        }
        context.getItemInHand().consume(1, player);
        syncInventory(player);
        level.playSound(null, beaconPos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.0F);
        return InteractionResult.SUCCESS;
    }

    private static void syncInventory(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.containerMenu.sendAllDataToRemote();
        }
    }

    private static boolean canPlacePyramid(Level level, BlockPos beaconPos, int pyramidLevel) {
        if (!canReplace(level, beaconPos) || !canReplace(level, beaconPos.above())) {
            return false;
        }
        for (int l = 1; l <= pyramidLevel; l++) {
            for (int dx = -l; dx <= l; dx++) {
                for (int dz = -l; dz <= l; dz++) {
                    if (!canReplace(level, beaconPos.offset(dx, -l, dz))) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static boolean canReplace(Level level, BlockPos target) {
        return level.isInWorldBounds(target) && level.getBlockState(target).canBeReplaced();
    }

    private static boolean hasHeadroom(Level level, BlockPos feetPos) {
        return canReplace(level, feetPos) && canReplace(level, feetPos.above());
    }

    @Nullable
    private static Vec3 findSafeTeleportPos(Level level, Player player, BlockPos beaconPos, int pyramidLevel) {
        BlockPos shulkerTop = beaconPos.above(2);
        if (hasHeadroom(level, shulkerTop)) {
            return new Vec3(beaconPos.getX() + 0.5, shulkerTop.getY(), beaconPos.getZ() + 0.5);
        }

        Vec3 playerPos = player.position();
        Vec3 bestPos = null;
        double bestDistSq = Double.MAX_VALUE;

        for (int l = pyramidLevel; l >= 1; l--) {
            for (int dx = -l; dx <= l; dx++) {
                for (int dz = -l; dz <= l; dz++) {
                    if (Math.abs(dx) != l && Math.abs(dz) != l) {
                        continue;
                    }
                    BlockPos step = beaconPos.offset(dx, -l + 1, dz);
                    if (!hasHeadroom(level, step)) {
                        continue;
                    }
                    Vec3 candidate = new Vec3(step.getX() + 0.5, step.getY(), step.getZ() + 0.5);
                    double distSq = candidate.distanceToSqr(playerPos);
                    if (distSq < bestDistSq) {
                        bestDistSq = distSq;
                        bestPos = candidate;
                    }
                }
            }
            if (bestPos != null) {
                return bestPos;
            }
        }
        return null;
    }

    private static boolean isPlayerInsidePyramid(AABB playerBox, BlockPos beaconPos, int pyramidLevel) {
        if (playerBox.intersects(new AABB(beaconPos)) || playerBox.intersects(new AABB(beaconPos.above()))) {
            return true;
        }
        for (int l = 1; l <= pyramidLevel; l++) {
            for (int dx = -l; dx <= l; dx++) {
                for (int dz = -l; dz <= l; dz++) {
                    if (playerBox.intersects(new AABB(beaconPos.offset(dx, -l, dz)))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static void placePyramid(Level level, BlockPos beaconPos, BlockState shulkerState, ItemStack shulkerStack, PackedBeaconData packed) {
        int index = 0;
        for (int l = 1; l <= packed.level(); l++) {
            for (int dx = -l; dx <= l; dx++) {
                for (int dz = -l; dz <= l; dz++) {
                    Block block = packed.blockAt(index++);
                    level.setBlock(beaconPos.offset(dx, -l, dz), block.defaultBlockState(), Block.UPDATE_ALL);
                }
            }
        }
        level.setBlock(beaconPos, Blocks.BEACON.defaultBlockState(), Block.UPDATE_ALL);
        if (level.getBlockEntity(beaconPos) instanceof BeaconBlockEntityAccessor beacon) {
            beacon.beaconInABox$setPrimaryPower(packed.primaryPower().orElse(null));
            beacon.beaconInABox$setSecondaryPower(packed.secondaryPower().orElse(null));
            ((BlockEntity) beacon).setChanged();
        }

        BlockPos shulkerPos = beaconPos.above();
        level.setBlock(shulkerPos, shulkerState, Block.UPDATE_ALL);
        if (level.getBlockEntity(shulkerPos) instanceof ShulkerBoxBlockEntity shulker) {
            shulker.applyComponentsFromItemStack(shulkerStack);
            shulker.clearContent();
            ((PackedBeaconHolder) shulker).beaconInABox$setPackedBeacon(null);
            shulker.setChanged();
        }
    }
}
