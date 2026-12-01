package net.swedz.tesseract.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.swedz.tesseract.neoforge.cooldown.PlayerCooldowns;
import net.swedz.tesseract.neoforge.visibility.EntityVisibilityData;

import java.util.function.Supplier;

public final class TesseractAttachments
{
	private static final DeferredRegister<AttachmentType<?>> REGISTRY = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Tesseract.ID);
	
	public static final Supplier<AttachmentType<PlayerCooldowns>> COOLDOWNS = create(
			"cooldowns",
			() -> AttachmentType.builder(PlayerCooldowns::new)
					.sync(PlayerCooldowns.STREAM_CODEC)
					.build()
	);
	
	public static final Supplier<AttachmentType<EntityVisibilityData>> VISIBILITY = create(
			"visibility",
			() -> AttachmentType.builder(EntityVisibilityData::new)
					.build()
	);
	
	private static <T> Supplier<AttachmentType<T>> create(
			String name,
			Supplier<AttachmentType<T>> supplier
	)
	{
		return REGISTRY.register(name, supplier);
	}
	
	public static void init(IEventBus bus)
	{
		REGISTRY.register(bus);
		
		NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post event) ->
		{
			var player = event.getEntity();
			if(!player.level().isClientSide() &&
			   player.hasData(TesseractAttachments.COOLDOWNS))
			{
				var cooldowns = player.getData(TesseractAttachments.COOLDOWNS);
				if(cooldowns.tick(player))
				{
					if(cooldowns.isEmpty())
					{
						player.removeData(TesseractAttachments.COOLDOWNS);
					}
					else
					{
						player.syncData(TesseractAttachments.COOLDOWNS);
					}
				}
			}
		});
		
		NeoForge.EVENT_BUS.addListener((PlayerEvent.Clone event) ->
		{
			if(event.isWasDeath() && event.getOriginal().hasData(COOLDOWNS))
			{
				var cooldowns = event.getOriginal().getData(COOLDOWNS);
				event.getEntity().setData(
						COOLDOWNS,
						new PlayerCooldowns(event.getEntity(), cooldowns)
				);
			}
		});
	}
}
