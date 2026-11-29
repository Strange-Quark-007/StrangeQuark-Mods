package dev.strangequark.beaconinabox.beacon;

import dev.strangequark.beaconinabox.component.PackedBeaconData;
import dev.strangequark.beaconinabox.component.PackedBeaconHolder;
import dev.strangequark.beaconinabox.mixin.BeaconBlockEntityAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BeaconPacker {

    private BeaconPacker() {
    }

    public static void onAfterPlace(Level level, @Nullable Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity) {
        if (level.isClientSide() || player == null || !player.isShiftKeyDown() || !state.is(BlockTags.SHULKER_BOXES)) {
            return;
        }

        if (state.hasProperty(ShulkerBoxBlock.FACING) && state.getValue(ShulkerBoxBlock.FACING) != Direction.UP) {
            return;
        }

        BlockPos beaconPos = pos.below();

        if (!level.getBlockState(beaconPos).is(Blocks.BEACON)) {
            return;
        }

        if (!(blockEntity instanceof ShulkerBoxBlockEntity shulker)) {
            return;
        }

        PackedBeaconHolder holder = (PackedBeaconHolder) shulker;

        if (!shulker.isEmpty() || holder.beaconInABox$isPackedBeacon()) {
            return;
        }

        Holder<MobEffect> primaryPower = null;
        Holder<MobEffect> secondaryPower = null;

        if (level.getBlockEntity(beaconPos) instanceof BeaconBlockEntityAccessor beacon) {
            primaryPower = beacon.beaconInABox$getPrimaryPower();
            secondaryPower = beacon.beaconInABox$getSecondaryPower();
        }

        PackedBeaconData packed = scanValidPyramid(level, beaconPos, primaryPower, secondaryPower);

        if (packed == null) {
            return;
        }

        holder.beaconInABox$setPackedBeacon(packed);
        storeBlocksInShulker(shulker, packed);
        shulker.setChanged();

        clearPyramid(level, beaconPos, packed.level());
        level.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    @Nullable
    private static PackedBeaconData scanValidPyramid(Level level, BlockPos beaconPos, @Nullable Holder<MobEffect> primaryPower, @Nullable Holder<MobEffect> secondaryPower) {
        int validLevel = 0;
        List<Block> blocks = new ArrayList<>();

        outer:
        for (int l = 1; l <= 4; l++) {
            List<Block> layer = new ArrayList<>();
            for (int dx = -l; dx <= l; dx++) {
                for (int dz = -l; dz <= l; dz++) {
                    BlockState blockState = level.getBlockState(beaconPos.offset(dx, -l, dz));
                    if (!blockState.is(BlockTags.BEACON_BASE_BLOCKS)) {
                        break outer;
                    }
                    layer.add(blockState.getBlock());
                }
            }
            validLevel = l;
            blocks.addAll(layer);
        }

        if (validLevel == 0) {
            return null;
        }

        Block first = blocks.getFirst();
        boolean allSame = blocks.stream().allMatch(b -> b == first);
        return allSame
                ? PackedBeaconData.uniform(validLevel, first, primaryPower, secondaryPower)
                : PackedBeaconData.layered(validLevel, blocks, primaryPower, secondaryPower);
    }

    private static void storeBlocksInShulker(ShulkerBoxBlockEntity shulker, PackedBeaconData packed) {
        int slot = 0;
        shulker.setItem(slot++, new ItemStack(Items.BEACON));

        Map<Block, Integer> counts = new LinkedHashMap<>();
        if (packed.uniformBlock().isPresent()) {
            int total = 0;
            for (int l = 1; l <= packed.level(); l++) {
                int side = 2 * l + 1;
                total += side * side;
            }
            counts.put(packed.uniformBlock().get(), total);
        } else {
            for (Block block : packed.blocks()) {
                counts.merge(block, 1, Integer::sum);
            }
        }

        for (Map.Entry<Block, Integer> entry : counts.entrySet()) {
            Item item = entry.getKey().asItem();
            int remaining = entry.getValue();
            int maxStack = new ItemStack(item).getMaxStackSize();
            while (remaining > 0 && slot < shulker.getContainerSize()) {
                int count = Math.min(remaining, maxStack);
                shulker.setItem(slot++, new ItemStack(item, count));
                remaining -= count;
            }
        }
    }

    private static void clearPyramid(Level level, BlockPos beaconPos, int pyramidLevel) {
        level.removeBlock(beaconPos, false);
        for (int l = 1; l <= pyramidLevel; l++) {
            for (int dx = -l; dx <= l; dx++) {
                for (int dz = -l; dz <= l; dz++) {
                    level.removeBlock(beaconPos.offset(dx, -l, dz), false);
                }
            }
        }
    }
}
