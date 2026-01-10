package eu.pb4.createpatch.mixin;

import eu.pb4.createpatch.impl.CreatePolymerPatch;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.List;

/**
 * Mixin to filter entity tracker update packets before they are written to the network.
 * This ensures mod-specific entity data serializers are not sent to vanilla clients.
 */
@Mixin(EntityTrackerUpdateS2CPacket.class)
public class EntityTrackerUpdateS2CPacketMixin {
    
    private static final int MAX_VANILLA_SERIALIZER_ID = 20;
    
    /**
     * Filter entries in the static write method before they are written to buffer.
     */
    @ModifyVariable(method = "write", at = @At("HEAD"), argsOnly = true)
    private static List<DataTracker.SerializedEntry<?>> filterEntriesOnWrite(List<DataTracker.SerializedEntry<?>> entries) {
        if (entries == null || entries.isEmpty()) return entries;
        
        List<DataTracker.SerializedEntry<?>> filtered = new ArrayList<>();
        int removed = 0;
        
        for (DataTracker.SerializedEntry<?> entry : entries) {
            int serializerId = TrackedDataHandlerRegistry.getId(entry.handler());
            
            if (serializerId >= 0 && serializerId < MAX_VANILLA_SERIALIZER_ID) {
                filtered.add(entry);
            } else {
                removed++;
            }
        }
        
        if (removed > 0) {
            CreatePolymerPatch.LOGGER.info("Packet write: Filtered {} mod entries (serializer ID >= {})", 
                removed, MAX_VANILLA_SERIALIZER_ID);
            return filtered;
        }
        
        return entries;
    }
}
