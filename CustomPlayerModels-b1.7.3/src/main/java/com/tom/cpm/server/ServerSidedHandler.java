package com.tom.cpm.server;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.entity.EntityTrackerEntry;
import net.minecraft.server.command.CommandOutput;
import net.minecraft.server.entity.EntityTracker;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.world.ServerWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;

import com.tom.cpl.text.IText;
import com.tom.cpm.SidedHandler;
import com.tom.cpm.common.Command;
import com.tom.cpm.common.ServerNetworkImpl;
import com.tom.cpm.shared.util.Log;

public class ServerSidedHandler implements SidedHandler {

	@Override
	public void getTracking(PlayerEntity player, Consumer<PlayerEntity> f) {
		MinecraftServer server = (MinecraftServer) FabricLoader.getInstance().getGameInstance();
		ServerWorld ws = (ServerWorld) player.world;
		EntityTracker et = server.getEntityTracker(ws.dimension.id);
		for (EntityTrackerEntry tr : (Set<EntityTrackerEntry>) et.entries) {
			if (tr.currentTrackedEntity instanceof PlayerEntity && tr.listeners.contains(player)) {
				f.accept((PlayerEntity) tr.currentTrackedEntity);
			}
		}
	}

	@Override
	@SuppressWarnings("unchecked")
	public Set<PlayerEntity> getTrackingPlayers(Entity entity) {
		MinecraftServer server = (MinecraftServer) FabricLoader.getInstance().getGameInstance();
		ServerWorld ws = (ServerWorld) entity.world;
		EntityTracker et = server.getEntityTracker(ws.dimension.id);
		EntityTrackerEntry entry = (EntityTrackerEntry) et.entriesById.get(entity.id);
		if (entry == null)
			return Collections.emptySet();
		else
			return entry.listeners;
	}

	@SuppressWarnings({ "unchecked", "deprecation" })
	@Override
	public List<PlayerEntity> getPlayersOnline() {
		MinecraftServer server = (MinecraftServer) FabricLoader.getInstance().getGameInstance();
		return server.playerManager.players;
	}

	@Override
	public ServerNetworkImpl getServer(PlayerEntity pl) {
		return (ServerNetworkImpl) ((ServerPlayerEntity) pl).networkHandler;
	}

	public static final Command.CommandHandlerBase<CommandOutput> cpm = new Command.CommandHandlerBase<>() {

		@Override
		protected void sendMessage(CommandOutput sender, String string) {
			sender.sendMessage(string);
		}

		@SuppressWarnings("deprecation")
		@Override
		public void sendSuccess(CommandOutput sender, IText text) {
			String t = text.remap();
			sender.sendMessage(t);
			String r = sender.getName();
			t = "[" + r + ": " + t + "]";
			Log.info(t);
			MinecraftServer server = (MinecraftServer) FabricLoader.getInstance().getGameInstance();
			server.playerManager.broadcast("\u00A77\u00A7o" + t);
		}
	};
}
