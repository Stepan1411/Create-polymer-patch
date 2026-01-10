package eu.pb4.createpatch.mixin;

import eu.pb4.createpatch.impl.CreatePolymerPatch;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.ServerCommonNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerCommonNetworkHandler.class)
public class ServerGamePacketListenerImplMixin {

    @Unique
    private static final String CREATE_PACKAGE = "com.zurrtum.create.";

    @Inject(method = "send(Lnet/minecraft/network/packet/Packet;Lio/netty/channel/ChannelFutureListener;)V", at = @At("HEAD"), cancellable = true)
    private void createpatch$blockCreatePackets(Packet<?> packet, ChannelFutureListener listener, CallbackInfo ci) {
        if (packet == null) return;
        
        String className = packet.getClass().getName();
        if (className.startsWith(CREATE_PACKAGE)) {
            CreatePolymerPatch.LOGGER.debug("Blocking Create packet: {}", className);
            ci.cancel();
        }
    }
}
