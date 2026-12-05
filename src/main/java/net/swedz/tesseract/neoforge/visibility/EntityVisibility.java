package net.swedz.tesseract.neoforge.visibility;

import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.swedz.tesseract.neoforge.TesseractAttachments;

import java.util.List;
import java.util.UUID;

public final class EntityVisibility
{
	public static boolean canBeSeenBy(
			Entity entity,
			Player player
	)
	{
		if(entity.hasData(TesseractAttachments.VISIBILITY))
		{
			var data = entity.getData(TesseractAttachments.VISIBILITY);
			return data.canBeSeenBy(player);
		}
		return true;
	}
	
	public static boolean isVisibleByDefault(Entity entity)
	{
		if(entity.hasData(TesseractAttachments.VISIBILITY))
		{
			var data = entity.getData(TesseractAttachments.VISIBILITY);
			return data.isVisibleByDefault();
		}
		return true;
	}
	
	private static void updateTrackerForAll(
			Entity entity,
			boolean visible
	)
	{
		var tracker = ((ServerChunkCache) entity.level().getChunkSource()).chunkMap.entityMap.get(entity.getId());
		if(tracker != null)
		{
			for(var player : ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayers())
			{
				if(visible)
				{
					tracker.updatePlayer(player);
				}
				else
				{
					tracker.removePlayer(player);
				}
			}
		}
	}
	
	public static void setVisibleByDefault(
			Entity entity,
			boolean visible
	)
	{
		var data = entity.getData(TesseractAttachments.VISIBILITY);
		if(data.setVisibleByDefault(visible))
		{
			updateTrackerForAll(entity, visible);
		}
	}
	
	private static void updateTrackerFor(
			Entity entity,
			Player player,
			boolean visible
	)
	{
		var tracker = ((ServerChunkCache) entity.level().getChunkSource()).chunkMap.entityMap.get(entity.getId());
		if(tracker != null)
		{
			if(visible)
			{
				tracker.updatePlayer((ServerPlayer) player);
			}
			else
			{
				tracker.removePlayer((ServerPlayer) player);
			}
		}
	}
	
	public static void setVisibilityFor(
			Entity entity,
			Player player,
			boolean visible
	)
	{
		var data = entity.getData(TesseractAttachments.VISIBILITY);
		if(data.setVisibilityFor(player, visible))
		{
			updateTrackerFor(entity, player, visible);
		}
	}
	
	public static void setVisibilityFor(
			Entity entity,
			UUID playerId,
			boolean visible
	)
	{
		var data = entity.getData(TesseractAttachments.VISIBILITY);
		var player = data.setVisibilityFor(playerId, visible);
		if(player != null)
		{
			updateTrackerFor(entity, player, visible);
		}
	}
	
	public static List<ServerPlayer> getPlayersWhoCanSee(
			Entity entity,
			double radius
	)
	{
		if(!(entity.level() instanceof ServerLevel level))
		{
			return List.of();
		}
		var data = entity.hasData(TesseractAttachments.VISIBILITY) ?
				entity.getData(TesseractAttachments.VISIBILITY) :
				null;
		double radiusSquare = Mth.square(radius);
		return level.getPlayers((player) ->
				entity.distanceToSqr(player) < radiusSquare &&
				(data == null ||
				 data.canBeSeenBy(player)));
	}
}
