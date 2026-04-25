package com.tom.cpm.mixin.server;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.server.PlayerManager;
import net.minecraft.entity.player.ServerPlayerEntity;
import com.tom.cpm.common.ServerHandler;

@Mixin(PlayerManager.class)
public class PlayerManagerMixin {

	@Inject(at = @At("RETURN"), method = "addPlayer(Lnet/minecraft/entity/player/ServerPlayerEntity;)V")
	public void onLogin(ServerPlayerEntity arg, CallbackInfo cbi) {
		ServerHandler.netHandler.onJoin(arg);
	}
}
