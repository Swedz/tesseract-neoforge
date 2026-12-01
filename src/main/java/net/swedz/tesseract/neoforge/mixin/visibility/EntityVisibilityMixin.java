package net.swedz.tesseract.neoforge.mixin.visibility;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.swedz.tesseract.neoforge.visibility.EntityVisibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityVisibilityMixin
{
	@Inject(
			method = "broadcastToPlayer",
			at = @At("HEAD"),
			cancellable = true
	)
	private void broadcastToPlayer(
			ServerPlayer player,
			CallbackInfoReturnable<Boolean> callback
	)
	{
		if(!EntityVisibility.canBeSeenBy((Entity) (Object) this, player))
		{
			callback.setReturnValue(false);
		}
	}
}
