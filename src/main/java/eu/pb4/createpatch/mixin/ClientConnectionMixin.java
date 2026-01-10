package eu.pb4.createpatch.mixin;

import eu.pb4.createpatch.impl.CreatePolymerPatch;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.List;

/**
 * Mixin to intercept packets being sent and filter entity data.
 */
@Mixin(ClientConnection.class)
public class ClientConnectionMixin {
    
    private static final int MAX_VANILLA_SERIALIZER_ID = 20;
    
    /**
     * Intercept packets in send method.
     */
    @ModifyVariable(method = "send(Lnet/minecraft/network/packet/Packet;)V", at = @At("HEAD"), argsOnly = true)
    private Packet<?> filterEntityTrackerPacketSend(Packet<?> packet) {
        return filterPacket(packet, "send");
    }
    
    /**
     * Intercept packets in sendImmediately method.
     */
    @ModifyVariable(method = "sendImmediately", at = @At("HEAD"), argsOnly = true)
    private Packet<?> filterEntityTrackerPacketSendImmediately(Packet<?> packet) {
        return filterPacket(packet, "sendImmediately");
    }
    
    private Packet<?> filterPacket(Packet<?> packet, String method) {
        if (packet instanceof EntityTrackerUpdateS2CPacket entityPacket) {
            List<DataTracker.SerializedEntry<?>> entries = entityPacket.trackedValues();
            if (entries == null || entries.isEmpty()) {
                return packet;
            }
            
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
                CreatePolymerPatch.LOGGER.info("ClientConnection.{}: Filtered {} mod entries for entity {} (serializer ID >= {})", 
                    method, removed, entityPacket.id(), MAX_VANILLA_SERIALIZER_ID);
                
                if (filtered.isEmpty()) {
                    return new EntityTrackerUpdateS2CPacket(entityPacket.id(), filtered);
                }
                
                return new EntityTrackerUpdateS2CPacket(entityPacket.id(), filtered);
            }
        }
        return packet;
    }
}
