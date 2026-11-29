package dev.strangequark.beaconinabox.mixin;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BeaconBlockEntity.class)
public interface BeaconBlockEntityAccessor {

    @Accessor("primaryPower")
    @Nullable
    Holder<MobEffect> beaconInABox$getPrimaryPower();

    @Accessor("primaryPower")
    void beaconInABox$setPrimaryPower(@Nullable Holder<MobEffect> primaryPower);

    @Accessor("secondaryPower")
    @Nullable
    Holder<MobEffect> beaconInABox$getSecondaryPower();

    @Accessor("secondaryPower")
    void beaconInABox$setSecondaryPower(@Nullable Holder<MobEffect> secondaryPower);
}
