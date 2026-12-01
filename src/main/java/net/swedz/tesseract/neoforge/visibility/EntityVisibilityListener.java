package net.swedz.tesseract.neoforge.visibility;

import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.swedz.tesseract.neoforge.Tesseract;
import net.swedz.tesseract.neoforge.TesseractAttachments;
import net.swedz.tesseract.neoforge.proxy.Proxies;
import net.swedz.tesseract.neoforge.proxy.builtin.TesseractProxy;

@EventBusSubscriber(modid = Tesseract.ID)
public final class EntityVisibilityListener
{
	@SuppressWarnings("deprecation")
	@SubscribeEvent(priority = EventPriority.LOWEST)
	private static void onEntitySound(PlayLevelSoundEvent.AtEntity event)
	{
		var entity = event.getEntity();
		var level = entity.level();
		if(entity.hasData(TesseractAttachments.VISIBILITY))
		{
			var data = entity.getData(TesseractAttachments.VISIBILITY);
			
			if(level.isClientSide())
			{
				var player = Proxies.get(TesseractProxy.class).getClientPlayer();
				if(player != null &&
				   !data.canBeSeenBy(player))
				{
					event.setCanceled(true);
				}
			}
			else if(level instanceof ServerLevel serverLevel)
			{
				event.setCanceled(true);
				
				if(event.getSound() == null)
				{
					return;
				}
				
				double distance = event.getSound().value().getRange(event.getNewVolume());
				long seed = level.threadSafeRandom.nextLong();
				for(var player : EntityVisibility.getPlayersWhoCanSee(entity, distance))
				{
					player.connection.send(new ClientboundSoundEntityPacket(
							event.getSound(),
							event.getSource(),
							entity,
							event.getNewVolume(),
							event.getNewPitch(),
							seed
					));
				}
			}
		}
	}
}
