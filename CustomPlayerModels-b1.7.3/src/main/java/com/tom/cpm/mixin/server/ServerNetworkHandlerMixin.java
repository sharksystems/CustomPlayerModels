package com.tom.cpm.mixin.server;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.network.packet.play.ChatMessagePacket;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.modificationstation.stationapi.api.network.packet.MessagePacket;
import net.modificationstation.stationapi.api.util.Identifier;

import com.tom.cpm.common.ServerNetworkImpl;
import com.tom.cpm.shared.config.PlayerData;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class ServerNetworkHandlerMixin implements ServerNetworkImpl {

	private @Shadow ServerPlayerEntity player;
	public @Shadow abstract void sendPacket(Packet arg);
	public @Shadow abstract void disconnect(String string);

	private boolean cpm$hasMod;
	private PlayerData cpm$data;

	@Override
	public boolean cpm$hasMod() {
		return cpm$hasMod;
	}

	@Override
	public void cpm$setHasMod(boolean v) {
		this.cpm$hasMod = v;
	}

	@Override
	public PlayerData cpm$getEncodedModelData() {
		return cpm$data;
	}

	@Override
	public void cpm$setEncodedModelData(PlayerData data) {
		cpm$data = data;
	}

	@Override
	public void cpm$sendChat(String msg) {
		sendPacket(new ChatMessagePacket(msg));
	}

	@Override
	public PlayerEntity cpm$getPlayer() {
		return player;
	}

	@Override
	public void cpm$kickPlayer(String msg) {
		disconnect(msg);
	}

	@Override
	public void cpm$sendPacket(Identifier id, byte[] data) {
		MessagePacket p = new MessagePacket(id);
		p.bytes = data;
		sendPacket(p);
	}
}
