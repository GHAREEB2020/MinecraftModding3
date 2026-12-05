package com.example.examplemod.core.capability;

import com.example.examplemod.cultivation.data.CultivationData;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.util.NonNullSupplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CultivationDataProvider implements ICapabilitySerializable<CompoundTag> {
    private final CultivationData data = new CultivationData();
    private final LazyOptional<CultivationData> optional = LazyOptional.of(new NonNullSupplier<>() {
        @Override
        public CultivationData get() {
            return data;
        }
    });

    public static final Capability<CultivationData> CAP = CapabilityManager.get(new CapabilityToken<>() {});

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable net.minecraft.core.Direction side) {
        return CAP.orEmpty(cap, optional);
    }

    @Override
    public CompoundTag serializeNBT() {
        return data.serializeNBT();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        data.deserializeNBT(nbt);
    }

    public void invalidate() {
        optional.invalidate();
    }

    public CultivationData getData() {
        return data;
    }
}