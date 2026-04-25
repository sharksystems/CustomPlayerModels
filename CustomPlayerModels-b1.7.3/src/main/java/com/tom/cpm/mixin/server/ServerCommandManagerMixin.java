package com.tom.cpm.mixin.server;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.server.command.Command;
import net.minecraft.server.command.ServerCommandHandler;
import com.tom.cpm.server.ServerSidedHandler;

@Mixin(ServerCommandHandler.class)
public class ServerCommandManagerMixin {

	@Inject(at = @At(value = "INVOKE", target = "Ljava/util/logging/Logger;info(Ljava/lang/String;)V", ordinal = 3), method = "executeCommand(Lnet/minecraft/server/command/Command;)V", cancellable = true)
	public void onRunCommand(Command arg, CallbackInfo cbi) {
		if (ServerSidedHandler.cpm.onCommand(arg.output, arg.commandAndArgs)) {
			cbi.cancel();
		}
	}
}
