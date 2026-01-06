package eu.pb4.createpatch.mixin;

import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.ServerCommonNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerCommonNetworkHandler.class)
public class ServerGamePacketListenerImplMixin {

    @Inject(method = "send(Lnet/minecraft/network/packet/Packet;Lio/netty/channel/ChannelFutureListener;)V", at = @At("HEAD"), cancellable = true)
    private void createpatch$interceptPacket(Packet<?> packet, ChannelFutureListener listener, CallbackInfo ci) {
        // Check if this is a Create packet by checking the class package
        if (packet != null) {
            String className = packet.getClass().getName();
            // Block packets from Create mod (com.zurrtum.create package)
            if (className.startsWith("com.zurrtum.create.")) {
                ci.cancel();
            }
        }
    }
}
