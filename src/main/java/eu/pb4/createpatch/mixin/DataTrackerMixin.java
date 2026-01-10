package eu.pb4.createpatch.mixin;

import eu.pb4.createpatch.impl.CreatePolymerPatch;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/**
 * Mixin to filter out mod entity data entries before they are sent to clients.
 * Filters entries with serializer ID >= 20 (vanilla has IDs 0-19).
 */
@Mixin(DataTracker.class)
public class DataTrackerMixin {
    
    private static final int MAX_VANILLA_SERIALIZER_ID = 20;
    
    /**
     * Filter dirty entries to remove mod serializers.
     */
    @Inject(method = "getDirtyEntries", at = @At("RETURN"), cancellable = true)
    private void filterDirtyEntries(CallbackInfoReturnable<List<DataTracker.SerializedEntry<?>>> cir) {
        List<DataTracker.SerializedEntry<?>> original = cir.getReturnValue();
        if (original == null || original.isEmpty()) return;
        
        List<DataTracker.SerializedEntry<?>> filtered = filterEntries(original, "dirty");
        if (filtered.size() != original.size()) {
            cir.setReturnValue(filtered.isEmpty() ? null : filtered);
        }
    }
    
    /**
     * Filter changed entries to remove mod serializers.
     */
    @Inject(method = "getChangedEntries", at = @At("RETURN"), cancellable = true)
    private void filterChangedEntries(CallbackInfoReturnable<List<DataTracker.SerializedEntry<?>>> cir) {
        List<DataTracker.SerializedEntry<?>> original = cir.getReturnValue();
        if (original == null || original.isEmpty()) return;
        
        List<DataTracker.SerializedEntry<?>> filtered = filterEntries(original, "changed");
        if (filtered.size() != original.size()) {
            cir.setReturnValue(filtered.isEmpty() ? null : filtered);
        }
    }
    
    private List<DataTracker.SerializedEntry<?>> filterEntries(List<DataTracker.SerializedEntry<?>> entries, String type) {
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
            CreatePolymerPatch.LOGGER.info("DataTracker: Filtered {} mod {} entries (serializer ID >= {})", 
                removed, type, MAX_VANILLA_SERIALIZER_ID);
        }
        
        return filtered;
    }
}
