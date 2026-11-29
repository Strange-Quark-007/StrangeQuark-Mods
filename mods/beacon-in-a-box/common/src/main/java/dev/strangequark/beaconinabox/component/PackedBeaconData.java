package dev.strangequark.beaconinabox.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.strangequark.beaconinabox.Constants;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record PackedBeaconData(
        int level,
        Optional<Block> uniformBlock,
        List<Block> blocks,
        Optional<Holder<MobEffect>> primaryPower,
        Optional<Holder<MobEffect>> secondaryPower
) {

    public static final String TAG_KEY = Constants.MOD_ID + ":packed_beacon";

    public static final Codec<PackedBeaconData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("level").forGetter(PackedBeaconData::level),
            BuiltInRegistries.BLOCK.byNameCodec().optionalFieldOf("uniform_block").forGetter(PackedBeaconData::uniformBlock),
            BuiltInRegistries.BLOCK.byNameCodec().listOf().optionalFieldOf("blocks", List.of()).forGetter(PackedBeaconData::blocks),
            MobEffect.CODEC.optionalFieldOf("primary_power").forGetter(PackedBeaconData::primaryPower),
            MobEffect.CODEC.optionalFieldOf("secondary_power").forGetter(PackedBeaconData::secondaryPower)
    ).apply(instance, PackedBeaconData::new));

    public static PackedBeaconData uniform(int level, Block block, @Nullable Holder<MobEffect> primaryPower, @Nullable Holder<MobEffect> secondaryPower) {
        return new PackedBeaconData(level, Optional.of(block), List.of(), Optional.ofNullable(primaryPower), Optional.ofNullable(secondaryPower));
    }

    public static PackedBeaconData layered(int level, List<Block> blocks, @Nullable Holder<MobEffect> primaryPower, @Nullable Holder<MobEffect> secondaryPower) {
        return new PackedBeaconData(level, Optional.empty(), List.copyOf(blocks), Optional.ofNullable(primaryPower), Optional.ofNullable(secondaryPower));
    }

    public Block blockAt(int index) {
        return this.uniformBlock.orElseGet(() -> this.blocks.get(index));
    }

    public ItemLore toLore() {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatableWithFallback("tooltip.beaconinabox.packed_level", "Packed Beacon (Level %s)", this.level)
                .setStyle(Style.EMPTY.withItalic(false).withColor(ChatFormatting.AQUA)));

        if (this.primaryPower.isPresent()) {
            Holder<MobEffect> primary = this.primaryPower.get();
            MutableComponent effectText = primary.value().getDisplayName().copy();
            if (this.secondaryPower.isPresent()) {
                Holder<MobEffect> secondary = this.secondaryPower.get();
                if (secondary.equals(primary)) {
                    effectText.append(" II");
                } else {
                    effectText.append(" + ").append(secondary.value().getDisplayName());
                }
            }
            lines.add(effectText.setStyle(Style.EMPTY.withItalic(false).withColor(ChatFormatting.BLUE)));
        }

        lines.add(Component.translatableWithFallback("tooltip.beaconinabox.unpack_hint", "Place with Shift + Right-Click to unpack")
                .setStyle(Style.EMPTY.withItalic(false).withColor(ChatFormatting.GRAY)));
        return new ItemLore(lines);
    }

    @Nullable
    public static PackedBeaconData fromComponents(DataComponentGetter getter) {
        CustomData customData = getter.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return null;
        }
        CompoundTag tag = customData.copyTag();
        Tag packedTag = tag.get(TAG_KEY);
        if (packedTag == null) {
            return null;
        }
        return CODEC.parse(NbtOps.INSTANCE, packedTag).result().orElse(null);
    }
}
