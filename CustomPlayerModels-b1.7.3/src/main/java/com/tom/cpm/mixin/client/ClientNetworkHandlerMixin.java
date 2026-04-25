package com.tom.cpm.mixin.client;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.lang.reflect.Method;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.world.ClientWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.ClientNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.Connection;
import net.minecraft.network.packet.Packet;
import net.modificationstation.stationapi.api.network.packet.MessagePacket;
import net.modificationstation.stationapi.api.util.Identifier;

import com.tom.cpm.client.ClientNetworkImpl;

@Mixin(ClientNetworkHandler.class)
public abstract class ClientNetworkHandlerMixin implements ClientNetworkImpl {
	private static volatile Method cpm$connectionAddressGetter;
	private static volatile boolean cpm$addressLookupDone;
	private @Shadow @Final Minecraft minecraft;
	private @Shadow Connection connection;
	private @Shadow ClientWorld world;
	private boolean cpm$hasMod;

	public @Shadow abstract void sendPacket(Packet packet);

	@Override
	public boolean cpm$hasMod() {
		return cpm$hasMod;
	}

	@Override
	public void cpm$setHasMod(boolean v) {
		cpm$hasMod = v;
	}

	@Override
	public void cpm$sendPacket(Identifier id, byte[] data) {
		MessagePacket p = new MessagePacket(id);
		p.bytes = data;
		sendPacket(p);
	}

	@Override
	public Entity cpm$getEntityByID(int id) {
		if (minecraft.player.id == id)return minecraft.player;
		return world.getEntity(id);
	}

	@Override
	public String cpm$getConnectedServer() {
		SocketAddress sa = null;
		try {
			sa = connection.getAddress();
		} catch (NoSuchMethodError e) {
			// Runtime intermediary can differ from the compile-time symbol.
			// Resolve a compatible getter once and reuse it.
			Method getter = cpm$getAddressGetter(connection);
			if (getter != null) {
				try {
					sa = (SocketAddress) getter.invoke(connection);
				} catch (ReflectiveOperationException ignored) {
					return null;
				}
			}
		}
		if (sa instanceof InetSocketAddress) {
			return ((InetSocketAddress) sa).getHostString();
		}
		return null;
	}

	private static Method cpm$getAddressGetter(Connection connection) {
		if (cpm$addressLookupDone) return cpm$connectionAddressGetter;
		synchronized (ClientNetworkHandlerMixin.class) {
			if (cpm$addressLookupDone) return cpm$connectionAddressGetter;
			try {
				for (Method m : connection.getClass().getMethods()) {
					if (m.getParameterCount() == 0 && SocketAddress.class.isAssignableFrom(m.getReturnType())) {
						m.setAccessible(true);
						cpm$connectionAddressGetter = m;
						break;
					}
				}
			} finally {
				cpm$addressLookupDone = true;
			}
		}
		return cpm$connectionAddressGetter;
	}
}
