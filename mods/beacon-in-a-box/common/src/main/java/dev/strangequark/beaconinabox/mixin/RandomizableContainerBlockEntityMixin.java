package dev.strangequark.beaconinabox.mixin;

import dev.strangequark.beaconinabox.component.PackedBeaconData;
import dev.strangequark.beaconinabox.component.PackedBeaconHolder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RandomizableContainerBlockEntity.class)
public class RandomizableContainerBlockEntityMixin {

    @Inject(method = "collectImplicitComponents", at = @At("TAIL"))
    private void onCollectImplicitComponents(DataComponentMap.Builder components, CallbackInfo ci) {
        if ((Object) this instanceof PackedBeaconHolder holder) {
            PackedBeaconData data = holder.beaconInABox$getPackedBeacon();
            if (data != null) {
                PackedBeaconData.CODEC.encodeStart(NbtOps.INSTANCE, data)
                        .result()
                        .ifPresent(encoded -> {
                            CompoundTag tag = new CompoundTag();
                            tag.put(PackedBeaconData.TAG_KEY, encoded);
                            components.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                            components.set(DataComponents.LORE, data.toLore());
                        });
            }
        }
    }

    @Inject(method = "applyImplicitComponents", at = @At("TAIL"))
    private void onApplyImplicitComponents(DataComponentGetter components, CallbackInfo ci) {
        if ((Object) this instanceof PackedBeaconHolder holder) {
            PackedBeaconData data = PackedBeaconData.fromComponents(components);
            if (data != null) {
                holder.beaconInABox$setPackedBeacon(data);
            }
        }
    }
}
