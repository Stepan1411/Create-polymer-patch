package eu.pb4.createpatch.mixin;

import eu.pb4.createpatch.impl.CreatePolymerPatch;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.server.network.EntityTrackerEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Mixin to filter entity data before sending to clients.
 */
@Mixin(EntityTrackerEntry.class)
public class ServerEntityMixin {
    
    private static final int MAX_VANILLA_SERIALIZER_ID = 20;
    
    /**
     * Filter the list of entries when creating EntityTrackerUpdateS2CPacket.
     */
    @ModifyArg(
        method = "sendPackets",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/network/packet/s2c/play/EntityTrackerUpdateS2CPacket;<init>(ILjava/util/List;)V"),
        index = 1
    )
    private List<DataTracker.SerializedEntry<?>> filterInitialEntries(List<DataTracker.SerializedEntry<?>> entries) {
        return filterEntries(entries, "initial");
    }
    
    /**
     * Filter entries when syncing changes.
     */
    @ModifyArg(
        method = "syncEntityData",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/network/packet/s2c/play/EntityTrackerUpdateS2CPacket;<init>(ILjava/util/List;)V"),
        index = 1
    )
    private List<DataTracker.SerializedEntry<?>> filterSyncEntries(List<DataTracker.SerializedEntry<?>> entries) {
        return filterEntries(entries, "sync");
    }
    
    private List<DataTracker.SerializedEntry<?>> filterEntries(List<DataTracker.SerializedEntry<?>> entries, String type) {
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
            CreatePolymerPatch.LOGGER.info("ServerEntity: Filtered {} mod {} entries (serializer ID >= {})", 
                removed, type, MAX_VANILLA_SERIALIZER_ID);
        }
        
        return filtered.isEmpty() ? null : filtered;
    }
}
