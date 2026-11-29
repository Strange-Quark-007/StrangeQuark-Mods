package dev.strangequark.beaconinabox.mixin;

import dev.strangequark.beaconinabox.component.PackedBeaconData;
import dev.strangequark.beaconinabox.component.PackedBeaconHolder;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShulkerBoxBlockEntity.class)
public class ShulkerBoxBlockEntityMixin implements PackedBeaconHolder {

    @Unique
    @Nullable
    private PackedBeaconData beaconInABox$packedBeacon;

    @Override
    @Nullable
    public PackedBeaconData beaconInABox$getPackedBeacon() {
        return this.beaconInABox$packedBeacon;
    }

    @Override
    public void beaconInABox$setPackedBeacon(@Nullable PackedBeaconData data) {
        this.beaconInABox$packedBeacon = data;
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void onSaveAdditional(ValueOutput output, CallbackInfo ci) {
        output.storeNullable(PackedBeaconData.TAG_KEY, PackedBeaconData.CODEC, this.beaconInABox$packedBeacon);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void onLoadAdditional(ValueInput input, CallbackInfo ci) {
        this.beaconInABox$packedBeacon = input.read(PackedBeaconData.TAG_KEY, PackedBeaconData.CODEC).orElse(null);
    }

    @Inject(method = "canPlaceItemThroughFace", at = @At("HEAD"), cancellable = true)
    private void onCanPlaceItemThroughFace(int slot, ItemStack itemStack, @Nullable Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (this.beaconInABox$isPackedBeacon()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "canTakeItemThroughFace", at = @At("HEAD"), cancellable = true)
    private void onCanTakeItemThroughFace(int slot, ItemStack itemStack, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (this.beaconInABox$isPackedBeacon()) {
            cir.setReturnValue(false);
        }
    }
}
