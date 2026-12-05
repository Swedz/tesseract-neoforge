package net.swedz.tesseract.neoforge.visibility;

import com.google.common.collect.Sets;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.Set;
import java.util.UUID;

public final class EntityVisibilityData
{
	private final Set<UUID> invertedVisibilityPlayers = Sets.newHashSet();
	
	private boolean visibleByDefault = true;
	
	public boolean isVisibleByDefault()
	{
		return visibleByDefault;
	}
	
	public boolean setVisibleByDefault(boolean visible)
	{
		boolean changed = visibleByDefault != visible;
		visibleByDefault = visible;
		invertedVisibilityPlayers.clear();
		return changed;
	}
	
	public boolean canBeSeenBy(Player player)
	{
		return visibleByDefault != invertedVisibilityPlayers.contains(player.getUUID());
	}
	
	public boolean setVisibilityFor(
			Player player,
			boolean visible
	)
	{
		return visible != visibleByDefault ?
				invertedVisibilityPlayers.add(player.getUUID()) :
				invertedVisibilityPlayers.remove(player.getUUID());
	}
	
	public ServerPlayer setVisibilityFor(
			UUID playerId,
			boolean visible
	)
	{
		var player = ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayer(playerId);
		if(player == null)
		{
			if(visible != visibleByDefault)
			{
				invertedVisibilityPlayers.add(playerId);
			}
			else
			{
				invertedVisibilityPlayers.remove(playerId);
			}
			return null;
		}
		if(this.setVisibilityFor(player, visible))
		{
			return player;
		}
		return null;
	}
}
