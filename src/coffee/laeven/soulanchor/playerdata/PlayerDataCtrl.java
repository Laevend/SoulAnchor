package coffee.laeven.soulanchor.playerdata;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Player;
import org.bukkit.entity.Pose;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryCloseEvent.Reason;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.event.vehicle.VehicleMoveEvent;
import org.bukkit.inventory.EquipmentSlot;

import com.google.gson.JsonObject;

import coffee.laeven.soulanchor.SoulAnchor;
import coffee.laeven.soulanchor.config.Configurable;
import coffee.laeven.soulanchor.config.item.ConfigItem;
import coffee.laeven.soulanchor.death.DeathCtrl;
import coffee.laeven.soulanchor.death.EnvDeathRecord;
import coffee.laeven.soulanchor.playerdata.gui.OfflinePlayerInventory;
import coffee.laeven.soulanchor.utils.ChecksumUtils;
import coffee.laeven.soulanchor.utils.ColourUtils;
import coffee.laeven.soulanchor.utils.DelayUtils;
import coffee.laeven.soulanchor.utils.FUtils;
import coffee.laeven.soulanchor.utils.Logg;
import coffee.laeven.soulanchor.utils.Logg.VerbGroup;
import coffee.laeven.soulanchor.utils.PrintUtils;
import coffee.laeven.soulanchor.utils.SoundUtils;
import coffee.laeven.soulanchor.utils.data.DataUtils;
import coffee.laeven.soulanchor.utils.json.JUtils;
import io.papermc.paper.event.player.AsyncPlayerSpawnLocationEvent;

/**
 * I'm cannibalising my main open source plugin engine to fit this use case
 */
public class PlayerDataCtrl implements Listener
{
	private static ConcurrentHashMap<UUID,PlayerData> playerData = new ConcurrentHashMap<>();
	public static Map<UUID,OfflinePlayerInventory> views = new HashMap<>();
	
	/**
	 * Loads player data from file (or creates new player data if they're not online)
	 * @param p Player to load data for
	 */
	public static void loadPlayerData(Player p)
	{
		loadPlayerData(p.getUniqueId());
	}
	
	/**
	 * Loads player data from file (or creates new player data if they're not online)
	 * @param uuid UUID of a player to load data for
	 */
	public static void loadPlayerData(UUID uuid)
	{
		// Prevents reloading while already in memory
		if(playerData.containsKey(uuid)) { return; }
			
		// Player data path
		Path playerDataFile = SoulAnchor.internalFilePath("playerdata" + File.separator + uuid.toString() + File.separator + "playerdata.json");
		PlayerData data = null;
		
		// Check if an existing player data file exists
		if(!Files.exists(playerDataFile))
		{
			// No existing file exists so create a new one
			data = new PlayerData(uuid);
			playerData.put(uuid,data);
			return;
		}
		
		// Existing player data exists, attempt to load it
		JsonObject dataObj = JUtils.readToObject(playerDataFile);
		
		// If loading did not fail, attempt to deserialise
		if(dataObj != null)
		{
			data = new PlayerData(uuid);
			
			try
			{
				// Attempt to deserialise data. If successful save to map!
				data.deserialise(dataObj);
				playerData.put(uuid,data);
				return;
			}
			catch(IllegalStateException e)
			{
				// Could not deserialise data so treat as corrupted
				Logg.error("Could not deserialise PlayerData " + uuid.toString(),e);
			}
		}
		
		playerData.put(uuid,data);
	}
	
	/**
	 * Removes player data from the map
	 * 
	 * <p> @see #savePlayerData(Player) to save player data
	 * before removing it
	 * @param p Player who's data to remove
	 */
	public static void removePlayerData(Player p)
	{
		removePlayerData(p.getUniqueId());
	}
	
	/**
	 * Removes player data from the map
	 * 
	 * <p> @see #savePlayerData(Player) to save player data
	 * before removing it
	 * @param uuid Players UUID who's data to remove
	 */
	public static void removePlayerData(UUID uuid)
	{
		playerData.remove(uuid);
	}
	
	/**
	 * Saves player data
	 * @param p Player who's data to save
	 * @param removeFromMap If player data should be removed from the map after being saved
	 * @return True if data was saved successfully, false otherwise
	 */
	public static boolean savePlayerData(Player p,boolean removeFromMap)
	{
		return savePlayerData(p.getUniqueId(),removeFromMap);
	}
	
	/**
	 * Saves player data
	 * @param uuid Players UUID who's data to save
	 * @param removeFromMap If player data should be removed from the map after being saved
	 * @return True if data was saved successfully, false otherwise
	 */
	public static boolean savePlayerData(UUID uuid,boolean removeFromMap)
	{
		boolean saveSuccessful = false;
		
		if(!playerData.containsKey(uuid))
		{
			Logg.error("Player " + uuid + " does not exist in the playerdata map!");
			return saveSuccessful;
		}
		
		try
		{
			JsonObject data = playerData.get(uuid).serialise();
			String json = JUtils.toJsonString(data,true);
			
			JUtils.write(playerData.get(uuid).getPlayerDataPath(),data,true);
			
			long checksumOfMemory = ChecksumUtils.getChecksum(json.getBytes());
			long checksumOfFile = FUtils.checksumFile(playerData.get(uuid).getPlayerDataPath());
			
			if(checksumOfMemory == checksumOfFile)
			{
				saveSuccessful = true;
			}
			else
			{
				Logg.error("PlayerData " + uuid + " data on disk does not match data in memory! " + checksumOfFile + " != " + checksumOfMemory);
				return false;
			}
		}
		catch(IllegalStateException e)
		{
			Logg.error("Could not serialise PlayerData " + uuid.toString() + " (" + uuid + ")",e);
			return false;
		}
		
		if(!removeFromMap) { return saveSuccessful; }
		//removePlayerData(uuid);
		return saveSuccessful;
	}
	
	/**
	 * Checks if PlayerData for this player is loaded in the map
	 * @param p Player
	 * @return True if their PlayerData is loaded in the map, false otherwise
	 */
	public static boolean playerDataExistsInMap(Player p)
	{
		return playerDataExistsInMap(p.getUniqueId());
	}
	
	/**
	 * Checks if PlayerData for this player is loaded in the map
	 * @param uuid Players UUID
	 * @return True if their PlayerData is loaded in the map, false otherwise
	 */
	public static boolean playerDataExistsInMap(UUID uuid)
	{
		return playerData.containsKey(uuid);
	}
	
	/**
	 * Retrieves a players data.
	 * @param p Player who's data to retrieve
	 * @return PlayerData when retrieved successfully, otherwise null
	 */
	public static PlayerData getPlayerData(Player p)
	{
		return getPlayerData(p.getUniqueId());
	}
	
	/**
	 * Retrieves a players data.
	 * @param uuid Players UUID who's data to retrieve
	 * @return PlayerData when retrieved successfully, otherwise null
	 */
	public static PlayerData getPlayerData(UUID uuid)
	{
		if(!playerData.containsKey(uuid))
		{			
			loadPlayerData(uuid);
			
			if(!playerData.containsKey(uuid))
			{
				Logg.error("An autoload was performed as " + uuid + "'s data did not exist. This autoload failed!");
				return null;
			}
		}
		
		return playerData.get(uuid);
	}	
	
	@EventHandler
	public void onInteractWithMannequinWhen(PlayerInteractEntityEvent e)
	{
		// Only fire once
		if(e.getHand() != EquipmentSlot.HAND) { return; }
		if(e.getRightClicked() == null) { return; }
		if(!(e.getRightClicked() instanceof Mannequin npc)) { return; }
		if(!DataUtils.has("owner",npc)) { return; }
		
		// If player is sneaking, we gonna steal!
		if(e.getPlayer().isSneaking())
		{
			UUID uuid = UUID.fromString(DataUtils.get("owner",npc).asString());
			
			if(views.containsKey(uuid))
			{
				SoundUtils.playErrorSound(e.getPlayer());
				PrintUtils.error(e.getPlayer(),"Someone else is currently looting this body...");
				return;
			}
			
			OfflinePlayerInventory invView = new OfflinePlayerInventory(uuid);
			invView.open(e.getPlayer());
			views.put(uuid,invView);
			return;
		}
				
		if(npc.getVehicle() != null) { return; }
		
		// Flip the body over
		npc.setPose((npc.getPose() == Pose.SLEEPING ? Pose.SWIMMING : Pose.SLEEPING),true);
	}
	
	@EventHandler
	public void onMannequinExitVehicle(VehicleExitEvent e)
	{
		if(!(e.getExited() instanceof Mannequin npc)) { return; }
		if(!DataUtils.has("owner",npc)) { return; }
		
		UUID uuid = UUID.fromString(DataUtils.get("owner",npc).asString());
		PlayerData pData = getPlayerData(uuid);
		
		// Need to set to different pose before setting back to sleeping otherwise server ignores it
		npc.setPose(Pose.STANDING,true);
		
		// Need to wait a tick for them to leave before setting pose?
		DelayUtils.executeDelayedBukkitTask(() ->
		{
			npc.setPose(Pose.SLEEPING,true);
		},1);
		
		pData.getMannequin().setInVehicle(false);
		pData.getMannequin().setVehicleUUID(null);
	}
	
	@EventHandler
	public void onMannequinEnterVehicle(VehicleEnterEvent e)
	{
		if(!(e.getEntered() instanceof Mannequin npc)) { return; }
		if(!DataUtils.has("owner",npc)) { return; }
		
		UUID uuid = UUID.fromString(DataUtils.get("owner",npc).asString());
		PlayerData pData = getPlayerData(uuid);
		
		pData.getMannequin().setInVehicle(true);
		pData.getMannequin().setVehicleUUID(e.getVehicle().getUniqueId());
	}
	
	@EventHandler
	public void onMannequinVehicleMove(VehicleMoveEvent e)
	{
		for(Entity passenger : e.getVehicle().getPassengers())
		{
			if(passenger.getType() != EntityType.MANNEQUIN) { continue; }
			if(!DataUtils.has("owner",passenger)) { return; }
			
			UUID uuid = UUID.fromString(DataUtils.get("owner",passenger).asString());
			PlayerData pData = getPlayerData(uuid);
			
			pData.getEntityData().setLocation(passenger.getLocation());
		}
	}
	
	@EventHandler(priority = EventPriority.LOWEST,ignoreCancelled = true)
	public void onMannequinDeath(EntityDeathEvent e)
	{
		if(e.getEntityType() != EntityType.MANNEQUIN) { return; }
		if(!DataUtils.has("owner",e.getEntity())) { return; }
		Logg.debug("Cause of death? " + e.getDamageSource().getDamageType().getKey().getKey() + " " + e.getEntity().getLocation());
		
		UUID uuid = UUID.fromString(DataUtils.get("owner",e.getEntity()).asString());
		PlayerData pData = getPlayerData(uuid);
		
		// If there is a player killer for this mannequin death
		if(e.getEntity().getKiller() != null)
		{
			if(e.getDamageSource().isIndirect())
			{
				DeathCtrl.getDeathRecord(e.getEntity().getKiller()).getAsPlayerDeathRecord().setSecondaryCause(e.getDamageSource().getDirectEntity());
			}
			
			pData.setLastDeathRecord(DeathCtrl.getDeathRecord(e.getEntity().getKiller()));
			PrintUtils.rawAll(ColourUtils.translate("&c" + pData.getName() + "&r was slain by " + e.getEntity().getKiller().getName()));
		}
		else
		{
			pData.setLastDeathRecord(new EnvDeathRecord(e.getDamageSource().getDamageType()));
			PrintUtils.rawAll(ColourUtils.translate("&c" + pData.getName() + "&r died"));
		}
		
		pData.getMannequin().onDeath();
		savePlayerData(uuid,false);
	}
	
	@EventHandler(priority = EventPriority.LOWEST,ignoreCancelled = true)
	public void onPlayerDeath(PlayerDeathEvent e)
	{
		if(e.getDamageSource().getDamageType().getKey().getKey().equals("generic"))
		{
			e.setShowDeathMessages(false);
			return;
		}
		
		if(e.getEntityType() != EntityType.PLAYER) { return; }
		
		PlayerData pData = getPlayerData(e.getPlayer().getUniqueId());
		
		if(e.getEntity().getKiller() != null)
		{
			pData.setLastDeathRecord(DeathCtrl.getDeathRecord(e.getEntity().getKiller()));
		}
		else
		{
			pData.setLastDeathRecord(null);
		}
		
		savePlayerData(e.getPlayer().getUniqueId(),false);
	}
	
	@EventHandler(priority = EventPriority.LOWEST,ignoreCancelled = true)
	public void onJustBeforePlayerJoin(AsyncPlayerSpawnLocationEvent e)
	{
		UUID uuid = e.getConnection().getProfile().getId();
		PlayerData pData = getPlayerData(uuid);
		
		Logg.debug("AsyncSpawn");
		
		if(pData.getEntityData().getGamemode() != GameMode.SURVIVAL) { return; }
		
		// Is their mannequin dead?
		if(pData.getMannequin().isDead())
		{
			// Mannequin is dead, respawn the player and mark mannequin as no longer dead
			e.setSpawnLocation(pData.getEntityData().getLocation());
		}
	}
	
	@EventHandler(priority = EventPriority.LOWEST,ignoreCancelled = true)
	public void onPlayerJoin(PlayerJoinEvent e)
	{
		Player p = e.getPlayer();
		
		Logg.verb("Loading account for " + p.getName(),Logg.VerbGroup.PLAYER_DATA);
		PlayerData pData = getPlayerData(p);
		
		if(views.containsKey(e.getPlayer().getUniqueId()))
		{
			PrintUtils.error(p,views.get(e.getPlayer().getUniqueId()).getView().getPlayer().getName() + " is peeking in your inventory!");
			views.get(e.getPlayer().getUniqueId()).getView().close();
		}
		
		// Only players in survival can have their data loaded by a mannequin
		if(p.getGameMode() == GameMode.SURVIVAL)
		{
			// Is their mannequin dead?
			if(pData.getMannequin().isDead())
			{
				// Mannequin is dead, respawn the player and mark mannequin as no longer dead
				e.getPlayer().getInventory().clear();
				pData.getMannequin().onRespawn(e.getPlayer());
			}
			else
			{
				boolean inVehicle = pData.getMannequin().isInVehicle();
				
				pData.getMannequin().bindEntity();
				pData.getMannequin().updateFromMannequin();
				pData.getMannequin().despawn();
				pData.getMannequin().cleanup();
				
				if(inVehicle) { pData.getMannequin().getInVehicle(p); }
			}
		}
		
		// Load data to player
		pData.getInventory().loadToPlayer();
		pData.getEnderchest().loadToPlayer();
		pData.getEntityData().loadToPlayer();
		pData.getInventory().setMainHandSlot(p.getInventory().getHeldItemSlot());
		
		savePlayerData(p,false);
	}
	
	/**
	 * Saves player data when they quit the server or
	 * when the server is shutdown.
	 * @param p Player
	 */
	@EventHandler(priority = EventPriority.HIGHEST,ignoreCancelled = true)
	public void onPlayerQuit(PlayerQuitEvent e)
	{
		if(!playerData.containsKey(e.getPlayer().getUniqueId())) { return; }
		
		Logg.verb("Saving account for " + e.getPlayer().getName(),VerbGroup.PLAYER_DATA);
		
		PlayerData pData = playerData.get(e.getPlayer().getUniqueId());
		
		// Record the players current state of entity data, inventory, and enderchest contents
		pData.getEntityData().updateFromPlayer();
		pData.getInventory().updateInventory();
		pData.getEnderchest().updateEnderchest();
		pData.getInventory().setMainHandSlot(e.getPlayer().getInventory().getHeldItemSlot());
		
		if(e.getPlayer().isInsideVehicle())
		{
			pData.getMannequin().setInVehicle(true);
			pData.getMannequin().setVehicleUUID(e.getPlayer().getVehicle().getUniqueId());
			e.getPlayer().getVehicle().removePassenger(e.getPlayer());
		}
		else
		{
			pData.getMannequin().setInVehicle(false);
			pData.getMannequin().setVehicleUUID(null);
		}
		
		// If player is in survival then spawn a mannequin of them
		if(e.getPlayer().getGameMode() == GameMode.SURVIVAL)
		{
			pData.getMannequin().spawn();
		}
		
		savePlayerData(e.getPlayer(),false);
	}
	
	public static void saveAllPlayerData()
	{
		for(OfflinePlayerInventory openInv : views.values())
		{
			// Telling the view to close does not fire the Close event so I fire it manually
			OfflinePlayerInventory.onClose(new InventoryCloseEvent(openInv.getView(),Reason.PLUGIN));
		}
		
		for(UUID uuid : playerData.keySet())
		{
			Player onlineP = Bukkit.getPlayer(uuid);
			PlayerData pData = getPlayerData(uuid);
			
			// If player is online, update their data before kicking them
			if(onlineP != null)
			{				
				pData.getEntityData().updateFromPlayer();
				pData.getInventory().updateInventory();
				pData.getEnderchest().updateEnderchest();
				pData.getInventory().setMainHandSlot(onlineP.getInventory().getHeldItemSlot());
			}
			// Player is offline, despawn their mannequin
			else
			{
				pData.getMannequin().updateFromMannequin();
			}
			
			savePlayerData(uuid,true);
		}
	}
	
	public static void loadAllPlayerData()
	{
		if(!Files.exists(SoulAnchor.internalFilePath("playerdata"))) { return; }
		
		for(Path playerDataFolder : FUtils.getPathsInDirectory(SoulAnchor.internalFilePath("playerdata")))
		{
			PlayerData pData = getPlayerData(UUID.fromString(playerDataFolder.getFileName().toString()));
			
			// Spawn mannequins... but only if they're not dead
			if(pData.getEntityData().getGamemode() != GameMode.SURVIVAL) { continue; }
			pData.getMannequin().spawn();
			savePlayerData(pData.getOwner(),false);
		}
	}
	
	public static class Config implements Configurable
	{
		public static final ConfigItem<Boolean> DROP_ENDER_CHEST_ON_DEATH = new ConfigItem<>("soul_anchor.drop_ender_chest_on_death",true,"If a players enderchest contents should also be dropped when their offline counterpart is killed.");
		public static final ConfigItem<Boolean> GRACE_PERIOD = new ConfigItem<>("soul_anchor.grace_period",true,"If a grace period should be enforced after a server restart or start to prevent unfair killing of mannequins.");
		public static final ConfigItem<Integer> GRACE_PERIOD_DURATION = new ConfigItem<>("soul_anchor.grace_period_duration",60,"The duration of the grace period (in whole seconds)");
	}
}
