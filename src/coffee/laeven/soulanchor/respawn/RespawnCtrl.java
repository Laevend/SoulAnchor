package coffee.laeven.soulanchor.respawn;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.EquipmentSlot;

import com.destroystokyo.paper.event.player.PlayerPostRespawnEvent;
import com.google.gson.JsonObject;

import coffee.laeven.soulanchor.SoulAnchor;
import coffee.laeven.soulanchor.config.Configurable;
import coffee.laeven.soulanchor.config.item.ConfigItem;
import coffee.laeven.soulanchor.playerdata.PlayerDataCtrl;
import coffee.laeven.soulanchor.utils.ChecksumUtils;
import coffee.laeven.soulanchor.utils.DelayUtils;
import coffee.laeven.soulanchor.utils.DialogBuilder;
import coffee.laeven.soulanchor.utils.FUtils;
import coffee.laeven.soulanchor.utils.Logg;
import coffee.laeven.soulanchor.utils.PrintUtils;
import coffee.laeven.soulanchor.utils.SoundUtils;
import coffee.laeven.soulanchor.utils.json.JUtils;
import io.papermc.paper.dialog.Dialog;

public class RespawnCtrl implements Listener
{
	private static Map<UUID,RespawnManager> respawnMap = new HashMap<>();
	private static Map<Location,Set<UUID>> respawnLocationCache = new HashMap<>();
	
	static
	{
		BedRespawnLocation.createObstructionCheckPoints();
		AnchorRespawnLocation.createObstructionCheckPoints();
	}
	
	public static void loadRespawnLocations(Player p)
	{
		loadRespawnLocations(p.getUniqueId());
	}
	
	public static void loadRespawnLocations(UUID uuid)
	{
		assertManagerExists(uuid);
			
		// Player data path
		Path respawnLocationFile = SoulAnchor.internalFilePath("respawnlocations" + File.separator + uuid.toString() + File.separator + "respawnlocations.json");
		
		if(!Files.exists(respawnLocationFile)) { return; }
		
		// Existing data exists, attempt to load it
		JsonObject dataObj = JUtils.readToObject(respawnLocationFile);
		
		// If loading did not fail, attempt to deserialise
		if(dataObj != null)
		{
			try
			{
				// Attempt to deserialise data.
				getRespawnManager(uuid).deserialise(dataObj);
				return;
			}
			catch(IllegalStateException e)
			{
				// Could not deserialise data so treat as corrupted
				Logg.error("Could not deserialise RespawnLocations " + uuid.toString(),e);
			}
		}
		
		Logg.error("Could not load RespawnLocations file " + respawnLocationFile.toString());
	}
	
	public static boolean saveRespawnLocation(UUID uuid)
	{
		boolean saveSuccessful = false;
		
		try
		{
			JsonObject data = getRespawnManager(uuid).serialise();
			String json = JUtils.toJsonString(data,true);
			
			JUtils.write(getRespawnManager(uuid).getRespawnLocationsPath(),data,true);
			
			long checksumOfMemory = ChecksumUtils.getChecksum(json.getBytes());
			long checksumOfFile = FUtils.checksumFile(getRespawnManager(uuid).getRespawnLocationsPath());
			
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
		
		return saveSuccessful;
	}
	
	public static void addRespawnLocation(UUID uuid,RespawnLocation loc)
	{
		Objects.requireNonNull(uuid,"UUID cannot be null!");
		Objects.requireNonNull(loc,"RespawnLocation cannot be null!");
		assertManagerExists(uuid);
		respawnMap.get(uuid).addLocation(loc);
		RespawnCtrl.saveRespawnLocation(uuid);
	}
	
	public static RespawnManager getRespawnManager(UUID uuid)
	{
		Objects.requireNonNull(uuid,"UUID cannot be null!");
		assertManagerExists(uuid);
		return respawnMap.get(uuid);
	}
	
	private static void assertManagerExists(UUID uuid)
	{
		Objects.requireNonNull(uuid,"UUID cannot be null!");
		if(!respawnMap.containsKey(uuid)) { respawnMap.put(uuid,new RespawnManager(uuid)); }
	}
	
	@EventHandler
	public void onInteract(PlayerInteractEvent e)
	{
		// Only fire once
		if(e.getHand() != EquipmentSlot.HAND) { return; }
		
		if(!e.getPlayer().isSneaking()) { return; }
		if(e.getAction() != Action.LEFT_CLICK_BLOCK) { return; }
		if(!Tag.BEDS.getValues().contains(e.getClickedBlock().getType()) && e.getClickedBlock().getType() != Material.RESPAWN_ANCHOR) { return; }
		
		e.setCancelled(true);
		
		if(Tag.BEDS.getValues().contains(e.getClickedBlock().getType()))
		{
			if(!Config.BEDS_ENABLED.get()) { SoundUtils.playErrorSound(e.getPlayer()); return; }
			if(getRespawnManager(e.getPlayer().getUniqueId()).getNumberOfBedLocations() >= Config.MAX_BED_RESPAWN_LOCATIONS.get()) { SoundUtils.playErrorSound(e.getPlayer()); return; }
			if(e.getClickedBlock().getWorld().getEnvironment() != Environment.NORMAL) { SoundUtils.playErrorSound(e.getPlayer()); return; }
		}
		else if(e.getClickedBlock().getType() == Material.RESPAWN_ANCHOR)
		{
			if(!Config.ANCHORS_ENABLED.get()) { SoundUtils.playErrorSound(e.getPlayer()); return; }
			if(getRespawnManager(e.getPlayer().getUniqueId()).getNumberOfAnchorLocations() >= Config.MAX_ANCHOR_RESPAWN_LOCATIONS.get()) { SoundUtils.playErrorSound(e.getPlayer()); return; }
			if(e.getClickedBlock().getWorld().getEnvironment() != Environment.NETHER) { SoundUtils.playErrorSound(e.getPlayer()); return; }
		}
		
		if(getRespawnManager(e.getPlayer().getUniqueId()).getNumberOfRespawnLocations() >= Config.MAX_TOTAL_LOCATIONS.get()) { SoundUtils.playErrorSound(e.getPlayer()); return; }
		
		Dialog d = DialogBuilder.create("Respawn Point Name")
				.canCloseWithEscape(true)
				.addPlainMessageBody("Set the name of your respawn point",200)
				.addTextInput("respawn_name","respawn_name",200,false,"",32,null)
				.typeNotice()
				.setNoticeAction("Confirm Name",200,
				(view, audience) -> 
			    {
			    	if(!(audience instanceof Player p)) { return; }
			    	
			    	String respawnName = view.getText("respawn_name");
			    	
			    	if(respawnName == null || respawnName.isEmpty() || respawnName.isBlank())
			    	{
			    		SoundUtils.playErrorSound(e.getPlayer());
			    		PrintUtils.error(p,"Respawn point must have a name!");
			    		return;
			    	}
			    	
			    	if(getRespawnManager(p.getUniqueId()).hasRespawnLocation(respawnName))
			    	{
			    		SoundUtils.playErrorSound(e.getPlayer());
			    		PrintUtils.error(p,"You already have a respawn location called '" + respawnName + "'!");
			    		return;
			    	}
			    	
			    	RespawnLocation newRespawnLocation = RespawnLocation.of(p,respawnName,e.getClickedBlock());
			    	String existingLocationName = getRespawnManager(e.getPlayer().getUniqueId()).hasRespawnLocation(newRespawnLocation.getLocation());
			    	
			    	if(existingLocationName != null)
			    	{
			    		SoundUtils.playErrorSound(e.getPlayer());
			    		PrintUtils.error(p,"You already have this location as a respawn location! Your name for it is '" + respawnName + "'! ");
			    		return;
			    	}
			    	
			    	addRespawnLocation(p.getUniqueId(),newRespawnLocation);
			    	PrintUtils.success(p,"Respawn point '" + respawnName + "' created!");
			    })
				.build();
		
		DelayUtils.executeDelayedBukkitTask(() ->
		{
			e.getPlayer().showDialog(d);
		},1);
	}
	
	@EventHandler
	public void onPostRespawn(PlayerPostRespawnEvent e)
	{
		Logg.debug("Post Respawn -> " + e.getPlayer().getName());
		
		// When respawning save must happen to stop 0 health being saved to the players data file which will cause them to die the next time its loaded
		PlayerDataCtrl.savePlayerData(e.getPlayer().getUniqueId(),false);
		getRespawnManager(e.getPlayer().getUniqueId()).showRespawnMenu();
	}
	
	@EventHandler
	public void onRespawn(PlayerRespawnEvent e)
	{
		if(!Config.RESPAWN_FORCE_RESPAWN_AT_WORLD_SPAWN.get()) { return; }
		
		Logg.debug("Respawn -> " + e.getPlayer().getName());
		
		Location worldSpawn = e.getPlayer().getWorld().getSpawnLocation();
		e.setRespawnLocation(new Location(worldSpawn.getWorld(),worldSpawn.getX(),worldSpawn.getY(),worldSpawn.getZ()));
	}
	
	public static void loadAllRespawnLocations()
	{
		if(!Files.exists(SoulAnchor.internalFilePath("respawnlocations"))) { return; }
		
		FUtils.getPathsInDirectory(SoulAnchor.internalFilePath("respawnlocations")).forEach(respawnLocationFolder ->
		{
			loadRespawnLocations(UUID.fromString(respawnLocationFolder.getFileName().toString()));
		});
	}
	
	public static void cacheLocations(UUID uuid)
	{
		getRespawnManager(uuid).getBedRespawnLocations().values().forEach(brl ->
		{
			respawnLocationCache.putIfAbsent(brl.getHeadOfBed(),new HashSet<>());
			respawnLocationCache.get(brl.getHeadOfBed()).add(uuid);
		});
		
		getRespawnManager(uuid).getAnchorRespawnLocations().values().forEach(arl ->
		{
			respawnLocationCache.putIfAbsent(arl.getAnchorLocation(),new HashSet<>());
			respawnLocationCache.get(arl.getAnchorLocation()).add(uuid);
		});
	}
	
	public static void cacheLocation(UUID uuid,RespawnLocation loc)
	{
		respawnLocationCache.putIfAbsent(loc.getLocation(),new HashSet<>());
		respawnLocationCache.get(loc.getLocation()).add(uuid);
	}
	
	@EventHandler
	public static void onBlockBreak(BlockBreakEvent e)
	{
		if(!Tag.BEDS.getValues().contains(e.getBlock().getType()) && e.getBlock().getType() != Material.RESPAWN_ANCHOR) { return; }
		if(!respawnLocationCache.containsKey(e.getBlock().getLocation())) { return; }
		
		Set<UUID> playersAffected = respawnLocationCache.get(e.getBlock().getLocation());
		
		playersAffected.forEach(uuid ->
		{
			getRespawnManager(uuid).removeLocation(e.getBlock().getLocation());
		});
	}
	
	public static class Config implements Configurable
	{
		public static final ConfigItem<Boolean> RESPAWN_FORCE_RESPAWN_AT_WORLD_SPAWN = new ConfigItem<>("soul_anchor.force_respawn_at_world_spawn",false,"If a player will be forced to spawn at world spawn rather than at their bed or anchor by default after a death (if applicable)");
		public static final ConfigItem<Boolean> BEDS_ENABLED = new ConfigItem<>("soul_anchor.beds_enabled",true,"If beds can be set as a respawn point for the player.");
		public static final ConfigItem<Boolean> ANCHORS_ENABLED = new ConfigItem<>("soul_anchor.anchors_enabled",true,"If anchors can be set as a respawn point for the player.");
		public static final ConfigItem<Integer> MAX_BED_RESPAWN_LOCATIONS = new ConfigItem<>("soul_anchor.max_anchor_respawn_locations",10,"The maximum number of beds a player can set as respawn locations.");
		public static final ConfigItem<Integer> MAX_ANCHOR_RESPAWN_LOCATIONS = new ConfigItem<>("soul_anchor.max_bed_respawn_locations",10,"The maximum number of anchors a player can set as respawn locations.");
		public static final ConfigItem<Integer> MAX_TOTAL_LOCATIONS = new ConfigItem<>("soul_anchor.max_total_locations",10,"The maximum number of respawn locations a player can have.");
		public static final ConfigItem<Integer> RESPAWN_COOLDOWN = new ConfigItem<>("soul_anchor.respawn_cooldown",300,"The number of seconds the player must wait before being able to use the same respawn point again.");
		public static final ConfigItem<String> CHECK_RESPAWN_LOCATIONS = new ConfigItem<>("soul_anchor.check_respawn_locations","on_show","An optimisation setting. When a player respawns they are presented with the respawn menu."
				+ " 'on_show' will have the server validate ALL locations by checking that the appropriate block still exists there (expensive). 'on_button_click' will have the server only validate the location selected by the player (cheaper).",new String[] {"on_show","on_button_click"});
	}
}
