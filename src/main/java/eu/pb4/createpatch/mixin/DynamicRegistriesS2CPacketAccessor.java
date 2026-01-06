package eu.pb4.createpatch.mixin;

import net.minecraft.network.packet.s2c.config.DynamicRegistriesS2CPacket;
import net.minecraft.registry.SerializableRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(DynamicRegistriesS2CPacket.class)
public interface DynamicRegistriesS2CPacketAccessor {
    @Accessor("registries")
    List<SerializableRegistries.SerializableRegistry<?>> getRegistries();
    
    @Accessor("registries")
    void setRegistries(List<SerializableRegistries.SerializableRegistry<?>> registries);
}
