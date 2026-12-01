package net.swedz.tesseract.neoforge.mixin.visibility;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.EventHooks;
import net.swedz.tesseract.neoforge.TesseractAttachments;
import net.swedz.tesseract.neoforge.proxy.Proxies;
import net.swedz.tesseract.neoforge.proxy.builtin.TesseractProxy;
import net.swedz.tesseract.neoforge.visibility.EntityVisibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public class EntityVisibilitySoundsMixin
{
	@SuppressWarnings("deprecation")
	@WrapOperation(
			method = "playSound(Lnet/minecraft/sounds/SoundEvent;FF)V",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"
			)
	)
	private void playSound(
			Level level,
			Player except,
			double x,
			double y,
			double z,
			SoundEvent sound,
			SoundSource category,
			float volume,
			float pitch,
			Operation<Void> original
	)
	{
		if((Entity) (Object) this instanceof LivingEntity entity &&
		   entity.hasData(TesseractAttachments.VISIBILITY))
		{
			var data = entity.getData(TesseractAttachments.VISIBILITY);
			if(level.isClientSide())
			{
				var player = Proxies.get(TesseractProxy.class).getClientPlayer();
				if(player == null ||
				   data.canBeSeenBy(player))
				{
					original.call(level, except, x, y, z, sound, category, volume, pitch);
				}
			}
			else if(level instanceof ServerLevel serverLevel)
			{
				var soundHolder = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound);
				var event = EventHooks.onPlaySoundAtPosition(level, x, y, z, soundHolder, category, volume, pitch);
				if(event.isCanceled() || event.getSound() == null)
				{
					return;
				}
				soundHolder = event.getSound();
				category = event.getSource();
				volume = event.getNewVolume();
				pitch = event.getNewPitch();
				
				double distance = event.getSound().value().getRange(event.getNewVolume());
				long seed = level.threadSafeRandom.nextLong();
				for(var player : EntityVisibility.getPlayersWhoCanSee(entity, distance))
				{
					if(player != except)
					{
						player.connection.send(new ClientboundSoundPacket(
								soundHolder,
								category,
								x,
								y,
								z,
								volume,
								pitch,
								seed
						));
					}
				}
			}
		}
		else
		{
			original.call(level, except, x, y, z, sound, category, volume, pitch);
		}
	}
}
