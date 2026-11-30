package net.swedz.tesseract.neoforge.cooldown;

import com.google.common.collect.Maps;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.swedz.tesseract.neoforge.TesseractAttachments;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerCooldowns
{
	public static void add(Player player, ResourceLocation key, long duration)
	{
		var cooldowns = player.getData(TesseractAttachments.COOLDOWNS);
		cooldowns.add(key, duration);
		player.syncData(TesseractAttachments.COOLDOWNS);
	}
	
	public static boolean remove(Player player, ResourceLocation key)
	{
		if(player.hasData(TesseractAttachments.COOLDOWNS))
		{
			var cooldowns = player.getData(TesseractAttachments.COOLDOWNS);
			if(cooldowns.remove(key))
			{
				if(cooldowns.isEmpty())
				{
					player.removeData(TesseractAttachments.COOLDOWNS);
				}
				else
				{
					player.syncData(TesseractAttachments.COOLDOWNS);
				}
				return true;
			}
		}
		return false;
	}
	
	public static boolean isOnCooldown(Player player, ResourceLocation key)
	{
		if(player.hasData(TesseractAttachments.COOLDOWNS))
		{
			var cooldowns = player.getData(TesseractAttachments.COOLDOWNS);
			return cooldowns.isOnCooldown(key);
		}
		return false;
	}
	
	public static long getRemainingTicks(Player player, ResourceLocation key)
	{
		if(player.hasData(TesseractAttachments.COOLDOWNS))
		{
			var cooldowns = player.getData(TesseractAttachments.COOLDOWNS);
			return cooldowns.getRemainingTicks(key);
		}
		return 0;
	}
	
	public static float getPercent(Player player, ResourceLocation key, float partialTick)
	{
		if(player.hasData(TesseractAttachments.COOLDOWNS))
		{
			var cooldowns = player.getData(TesseractAttachments.COOLDOWNS);
			return cooldowns.getPercent(key, partialTick);
		}
		return 0;
	}
	
	private static final StreamCodec<ByteBuf, Map<ResourceLocation, CooldownInstance>> DIRECT_STREAM_CODEC = ByteBufCodecs.map(
			ConcurrentHashMap::new,
			ResourceLocation.STREAM_CODEC,
			CooldownInstance.STREAM_CODEC
	);
	
	public static final StreamCodec<ByteBuf, PlayerCooldowns> STREAM_CODEC = DIRECT_STREAM_CODEC.map(
			PlayerCooldowns::new,
			(cooldowns) -> cooldowns.cooldowns
	);
	
	private final Map<ResourceLocation, CooldownInstance> cooldowns;
	
	private long tick;
	
	private PlayerCooldowns(Map<ResourceLocation, CooldownInstance> cooldowns)
	{
		this.cooldowns = cooldowns;
	}
	
	public PlayerCooldowns(IAttachmentHolder holder)
	{
		this(Maps.newConcurrentMap());
		
		if(holder instanceof Entity entity)
		{
			this.tick = entity.tickCount;
		}
	}
	
	public PlayerCooldowns(Player player, PlayerCooldowns other)
	{
		this.cooldowns = new ConcurrentHashMap<>(other.cooldowns);
		this.tick = player.tickCount;
	}
	
	public boolean isEmpty()
	{
		return cooldowns.isEmpty();
	}
	
	public void add(
			ResourceLocation key,
			long duration
	)
	{
		cooldowns.put(key, new CooldownInstance(tick, tick + duration));
	}
	
	public boolean remove(ResourceLocation key)
	{
		return cooldowns.remove(key) != null;
	}
	
	public boolean isOnCooldown(ResourceLocation key)
	{
		return this.getRemainingTicks(key) > 0;
	}
	
	public long getRemainingTicks(ResourceLocation key)
	{
		var cooldown = cooldowns.get(key);
		if(cooldown == null)
		{
			return 0;
		}
		return cooldown.endTime() - cooldown.startTime();
	}
	
	public float getPercent(
			ResourceLocation key,
			float partialTick
	)
	{
		var cooldown = cooldowns.get(key);
		if(cooldown == null)
		{
			return 0;
		}
		float duration = cooldown.endTime() - cooldown.startTime();
		float passed = cooldown.endTime() - (tick + partialTick);
		return Mth.clamp(passed / duration, 0, 1);
	}
	
	public boolean tick(Player player)
	{
		tick = player.tickCount;
		if(this.isEmpty())
		{
			return false;
		}
		boolean changed = false;
		for(var iterator = cooldowns.entrySet().iterator(); iterator.hasNext(); )
		{
			var entry = iterator.next();
			if(entry.getValue().endTime() <= tick)
			{
				iterator.remove();
				changed = true;
			}
		}
		return changed;
	}
	
	private record CooldownInstance(
			long startTime,
			long endTime
	)
	{
		public static final StreamCodec<ByteBuf, CooldownInstance> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_LONG,
				CooldownInstance::startTime,
				ByteBufCodecs.VAR_LONG,
				CooldownInstance::endTime,
				CooldownInstance::new
		);
	}
}
