package com.tom.cpm.mixin.server;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.server.entity.EntityTrackerEntry;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayNetworkHandler;

import com.tom.cpm.common.ServerHandler;
import com.tom.cpm.shared.network.NetH.ServerNetH;

@Mixin(EntityTrackerEntry.class)
public class EntityTrackerEntryMixin {
	public @Shadow Entity currentTrackedEntity;

	@Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;isSleeping()Z"), method = "updateListener(Lnet/minecraft/entity/player/ServerPlayerEntity;)V")
	public void onStartTracking(ServerPlayerEntity trackingPlayer, CallbackInfo cbi) {
		ServerPlayNetworkHandler handler = trackingPlayer.networkHandler;
		if (((ServerNetH) handler).cpm$hasMod()) {
			ServerHandler.netHandler.sendPlayerData((PlayerEntity) currentTrackedEntity, trackingPlayer);
		}
	}
}
