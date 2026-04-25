package com.tom.cpm.mixin.server;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import net.minecraft.world.storage.WorldStorageSource;
import net.minecraft.world.storage.RegionWorldStorage;
import net.minecraft.server.MinecraftServer;

import com.tom.cpm.CustomPlayerModels;
import com.tom.cpm.MinecraftServerObject;
import com.tom.cpm.server.ServerSidedHandler;
import com.tom.cpm.shared.MinecraftObjectHolder;
import com.tom.cpm.shared.config.ModConfig;

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin {

	@Inject(at = @At("HEAD"), method = "shutdown()V")
	private void onStopServer(CallbackInfo cbi) {
		ModConfig.getWorldConfig().save();
		MinecraftObjectHolder.setServerObject(null);
	}

	@Inject(at = @At(value = "NEW", target = "net/minecraft/world/ServerWorld", shift = Shift.AFTER), method = "loadWorld(Lnet/minecraft/world/storage/WorldStorageSource;Ljava/lang/String;J)V", locals = LocalCapture.CAPTURE_FAILHARD)
	public void onStartWorld(WorldStorageSource arg, String string, long l, CallbackInfo cbi, RegionWorldStorage var5) {
		MinecraftObjectHolder.setServerObject(new MinecraftServerObject(var5));
	}

	static {
		CustomPlayerModels.proxy = new ServerSidedHandler();
	}
}
