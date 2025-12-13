package coffee.laeven.soulanchor.death;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.entity.Arrow;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.entity.ThrowableProjectile;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.server.ServerLoadEvent;

import coffee.laeven.soulanchor.playerdata.PlayerDataCtrl.Config;
import coffee.laeven.soulanchor.utils.data.DataUtils;

public class DeathCtrl implements Listener
{
	// < Attacker , DamageInfo >
	private static ConcurrentHashMap<UUID,DeathRecord> playerCaused = new ConcurrentHashMap<>();
	private static long serverLoadTime = 0;
	
	@EventHandler
	public void onProjectileLaunch(ProjectileLaunchEvent e)
	{
		if(!(e.getEntity().getShooter() instanceof Player p)) { return; }
		if(!playerCaused.containsKey(p.getUniqueId())) { playerCaused.put(p.getUniqueId(),new PlayerDeathRecord(p.getUniqueId())); }
		
		playerCaused.get(p.getUniqueId()).clear();
		
		if(e.getEntity() instanceof Trident trident)
		{
			playerCaused.get(p.getUniqueId()).getAsPlayerDeathRecord().setWeapon(((ThrowableProjectile) trident).getItem());
		}
		else
		{
			playerCaused.get(p.getUniqueId()).getAsPlayerDeathRecord().setWeapon(p.getInventory().getItemInMainHand());
		}
		
		if(e.getEntity() instanceof Arrow arrow)
		{
			playerCaused.get(p.getUniqueId()).getAsPlayerDeathRecord().setSecondaryWeapon(arrow.getItemStack());
		}
		else if(e.getEntity() instanceof Firework  firework)
		{
			playerCaused.get(p.getUniqueId()).getAsPlayerDeathRecord().setSecondaryWeapon(firework.getItem());
		}
	}
	
	@EventHandler
	public void onDamage(EntityDamageByEntityEvent e)
	{
		if(!(e.getDamager() instanceof Player p)) { return; }
		if(!playerCaused.containsKey(p.getUniqueId())) { playerCaused.put(p.getUniqueId(),new PlayerDeathRecord(p.getUniqueId())); }
		
		playerCaused.get(p.getUniqueId()).clear();
		playerCaused.get(p.getUniqueId()).getAsPlayerDeathRecord().setWeapon(p.getInventory().getItemInMainHand());
	}
	
	public static DeathRecord getDeathRecord(Player killer)
	{
		if(!playerCaused.containsKey(killer.getUniqueId())) { playerCaused.put(killer.getUniqueId(),new PlayerDeathRecord(killer.getUniqueId())); }
		return playerCaused.get(killer.getUniqueId());
	}
	
	@EventHandler(priority = EventPriority.HIGHEST)
	public void onDamageMannequinGrace(EntityDamageEvent e)
	{
		if(e.getEntityType() == EntityType.MANNEQUIN) { return; }
		if(!DataUtils.has("owner",e.getEntity())) { return; }
		
		// Check if grace period is enabled
		if(Config.GRACE_PERIOD.get())
		{
			// Check if enough time has passed to start killing mannequins
			if(System.currentTimeMillis() < (serverLoadTime + (Config.GRACE_PERIOD_DURATION.get() * 1000)))
			{
				e.setCancelled(true);
				return;
			}
		}
	}
	
	@EventHandler(priority = EventPriority.HIGHEST)
	public void onDamageMannequinGrace(EntityDamageByEntityEvent e)
	{
		if(e.getEntityType() == EntityType.MANNEQUIN) { return; }
		if(!DataUtils.has("owner",e.getEntity())) { return; }
		
		// Check if grace period is enabled
		if(Config.GRACE_PERIOD.get())
		{
			// Check if enough time has passed to start killing mannequins
			if(System.currentTimeMillis() < (serverLoadTime + (Config.GRACE_PERIOD_DURATION.get() * 1000)))
			{
				e.setCancelled(true);
				return;
			}
		}
	}
	
	@EventHandler
	public void onServerLoad(ServerLoadEvent e)
	{
		serverLoadTime = System.currentTimeMillis();
	}
}
