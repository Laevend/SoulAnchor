package coffee.laeven.soulanchor.respawn;

import java.io.File;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World.Environment;
import org.bukkit.block.data.type.RespawnAnchor;
import org.bukkit.entity.Player;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import coffee.laeven.soulanchor.SoulAnchor;
import coffee.laeven.soulanchor.playerdata.PlayerDataCtrl;
import coffee.laeven.soulanchor.utils.DialogBuilder;
import coffee.laeven.soulanchor.utils.DialogBuilder.TypeMultiAction;
import coffee.laeven.soulanchor.utils.DialogBuilder.TypeNotice;
import coffee.laeven.soulanchor.utils.Logg;
import coffee.laeven.soulanchor.utils.SoundUtils;
import coffee.laeven.soulanchor.utils.clocks.RepeatingClock;
import coffee.laeven.soulanchor.utils.json.PersistJson;
import coffee.laeven.soulanchor.utils.tools.Deserialise;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.DialogBase.DialogAfterAction;

public class RespawnManager implements PersistJson
{
	private UUID owner;
	private RespawnDialogClock rdc;
	private Map<String,BedRespawnLocation> bedRespawnLocations = new HashMap<>();
	private Map<String,AnchorRespawnLocation> anchorRespawnLocations = new HashMap<>();
	
	public RespawnManager(UUID owner)
	{
		this.owner = owner;
	}
	
	public void addLocation(RespawnLocation rl)
	{
		if(rl instanceof BedRespawnLocation brs)
		{
			bedRespawnLocations.put(brs.getName(),brs);
			RespawnCtrl.cacheLocation(owner,brs);
			return;
		}
		else if(rl instanceof AnchorRespawnLocation arl)
		{
			anchorRespawnLocations.put(arl.getName(),arl);
			RespawnCtrl.cacheLocation(owner,arl);
			return;
		}
		
		Logg.error("Respawn location " + rl.getName() + " is not an instance of Anchor or Bed respawn location!");
	}
	
	public void removeLocation(String name)
	{
		bedRespawnLocations.remove(name);
		anchorRespawnLocations.remove(name);
	}
	
	public void removeLocation(Location loc)
	{
		if(loc.getWorld().getEnvironment() == Environment.NORMAL)
		{
			for(String name : bedRespawnLocations.keySet())
			{
				if(bedRespawnLocations.get(name).getHeadOfBed().equals(loc))
				{
					bedRespawnLocations.remove(name);
					return;
				}
			}
		}
		else if(loc.getWorld().getEnvironment() == Environment.NETHER)
		{	
			for(String name : anchorRespawnLocations.keySet())
			{
				if(anchorRespawnLocations.get(name).getAnchorLocation().equals(loc))
				{
					anchorRespawnLocations.remove(name);
					return;
				}
			}
		}
	}
	
	public boolean hasRespawnLocation(String name)
	{
		if(bedRespawnLocations.containsKey(name)) { return true; }
		if(anchorRespawnLocations.containsKey(name)) { return true; }
		return false;
	}
	
	/**
	 * Checks if this player already has a respawn location at this location
	 * @param loc Location to check
	 * @return The name of the respawn location that already exists here, null if no location exists
	 */
	public String hasRespawnLocation(Location loc)
	{
		if(loc.getWorld().getEnvironment() == Environment.NORMAL)
		{
			for(String name : bedRespawnLocations.keySet())
			{
				if(bedRespawnLocations.get(name).getHeadOfBed().equals(loc))
				{
					return name;
				}
			}
		}
		else if(loc.getWorld().getEnvironment() == Environment.NETHER)
		{	
			for(String name : anchorRespawnLocations.keySet())
			{
				if(anchorRespawnLocations.get(name).getAnchorLocation().equals(loc))
				{
					return name;
				}
			}
		}
		
		return null;
	}
	
	public UUID getOwner()
	{
		return owner;
	}
	
	public int getNumberOfBedLocations()
	{
		return bedRespawnLocations.size();
	}
	
	public int getNumberOfAnchorLocations()
	{
		return anchorRespawnLocations.size();
	}
	
	public Map<String,BedRespawnLocation> getBedRespawnLocations()
	{
		return bedRespawnLocations;
	}

	public Map<String,AnchorRespawnLocation> getAnchorRespawnLocations()
	{
		return anchorRespawnLocations;
	}

	public int getNumberOfRespawnLocations()
	{
		return (getNumberOfBedLocations() + getNumberOfAnchorLocations());
	}
	
	public void showRespawnMenu()
	{
		Player p = Bukkit.getPlayer(owner);
		if(p == null || !p.isOnline()) { return; }
		
		if(bedRespawnLocations.isEmpty() && anchorRespawnLocations.isEmpty())
		{
			showDialog(p);
			startRespawnDialogClock();
		}
		else
		{
			if(RespawnCtrl.Config.CHECK_RESPAWN_LOCATIONS.get().equals("on_show"))
			{
				Dialog dialog = DialogBuilder.create("Select Respawn Point")
						.canCloseWithEscape(false) // Otherwise clock would not stop
						.afterAction(DialogAfterAction.NONE)
						.addPlainMessageBody("Checking respawn points...",200)
						.typeNotice()
						.setNoticeAction("Exit Menu",150,
						(view, audience) -> 
					    {
					    	audience.closeDialog();
					    	stopRespawnDialogClock();
					    }).build();
				
				p.showDialog(dialog);
				
				validateAllRespawnLocations();
				
				showDialog(p);
				startRespawnDialogClock();
			}
			else
			{
				showDialog(p);
				startRespawnDialogClock();	
			}
		}
	}
	
	/**
	 * Checks all respawn locations still have their block counterparts at their location
	 */
	private void validateAllRespawnLocations()
	{
		for(Iterator<Entry<String,BedRespawnLocation>> it = bedRespawnLocations.entrySet().iterator(); it.hasNext();)
		{
			Entry<String, BedRespawnLocation> entry = it.next();
			
			if(!entry.getValue().exists())
			{
				it.remove();
			}
		}
		
		for(Iterator<Entry<String,AnchorRespawnLocation>> it = anchorRespawnLocations.entrySet().iterator(); it.hasNext();)
		{
			Entry<String, AnchorRespawnLocation> entry = it.next();
			
			if(!entry.getValue().exists())
			{
				it.remove();
			}
		}
	}
	
	/**
	 * Checks a single respawn location for its block counterpart at its location
	 * @param name RespawnLocation name
	 */
	private boolean validateRespawnLocation(String name)
	{
		if(bedRespawnLocations.containsKey(name))
		{
			if(bedRespawnLocations.get(name).exists())
			{
				bedRespawnLocations.remove(name);
				return false;
			}
			
			return true;
		}
		
		if(!anchorRespawnLocations.containsKey(name))
		{
			if(anchorRespawnLocations.get(name).exists())
			{
				anchorRespawnLocations.remove(name);
				return false;
			}
			
			return true;
		}
		
		Logg.error("Could not validate respawn location '" + name + "' as it doesn't exist!" );
		return false;
	}
	
	/**
	 * Create debug clock to view cooldowns on the players action bar
	 */
	private void startRespawnDialogClock()
	{
		if(rdc == null) { rdc = new RespawnDialogClock(Bukkit.getPlayer(owner)); }
		if(rdc.isEnabled()) { return; }
		rdc.start();
	}
	
	private void stopRespawnDialogClock()
	{
		if(rdc == null || !rdc.isEnabled()) { return; }
		rdc.stop();
	}
	
	private void showDialog(Player pp)
	{
		DialogBuilder builder;
		
		if(PlayerDataCtrl.getPlayerData(pp).getLastDeathRecord() != null)
		{
			builder = PlayerDataCtrl.getPlayerData(pp).getLastDeathRecord().getDialog();
		}
		else
		{
			builder = DialogBuilder.create("Select Respawn Point")
					.canCloseWithEscape(true)
					.afterAction(DialogAfterAction.NONE)
					.addPlainMessageBody("Select a bed or anchor to respawn at.",200);
		}
		
		if(bedRespawnLocations.isEmpty() && anchorRespawnLocations.isEmpty())
		{
			TypeNotice nBuilder = builder.typeNotice();
			
			nBuilder.setNoticeAction("Respawn",150,
			(view, audience) -> 
		    {
		    	audience.closeDialog();
		    	stopRespawnDialogClock();
		    });
			
			pp.showDialog(nBuilder.build());
		}
		else
		{
			TypeMultiAction maBuilder = builder.typeMultiAction();
			
			for(RespawnLocation loc : bedRespawnLocations.values())
			{
				addRespawnLocationButton(maBuilder,loc);
			}
			
			for(RespawnLocation loc : anchorRespawnLocations.values())
			{
				addRespawnLocationButton(maBuilder,loc);
			}
			
			maBuilder.setExitAction("Exit Menu",150,
			(view, audience) -> 
		    {
		    	audience.closeDialog();
		    	stopRespawnDialogClock();
		    });
			
			pp.showDialog(maBuilder.build());
		}
	}
	
	private void addRespawnLocationButton(TypeMultiAction builder,RespawnLocation loc)
	{
		builder.addAction(loc.getName() + " [" + loc.getFormattedRemainingCooldown() + "]",150,loc.getFormattedCords(),
		(view, audience) -> 
	    {
	    	if(!(audience instanceof Player p)) { return; }
	    	if(!p.getUniqueId().equals(owner))
	    	{
	    		SoundUtils.playErrorSound(p);
	    		return;
	    	}
	    	
	    	if((loc.getLastUse() + loc.getUseCooldown()) >  System.currentTimeMillis())
	    	{
	    		SoundUtils.playErrorSound(p);
	    		return;
	    	}
	    	
	    	if(RespawnCtrl.Config.CHECK_RESPAWN_LOCATIONS.get().equals("on_button_click") && !validateRespawnLocation(loc.getName()))
	    	{
	    		SoundUtils.playErrorSound(p);
	    		return;
	    	}
	    	
	    	if(loc instanceof AnchorRespawnLocation arl)
	    	{
	    		RespawnAnchor anchor = (RespawnAnchor) arl.getAnchorLocation().getBlock().getBlockData();
	    		if(anchor.getCharges() <= 0)
	    		{
		    		SoundUtils.playErrorSound(p);
		    		SoundUtils.playSound(p,Sound.BLOCK_RESPAWN_ANCHOR_DEPLETE,0.1f);
		    		return;
	    		}
	    	}			
	    	
	    	loc.respawn();
	    	audience.closeDialog();
	    	stopRespawnDialogClock();
	    });
	}
	
	private class RespawnDialogClock extends RepeatingClock 
	{
		private Player p;
		
		public RespawnDialogClock(Player p)
		{
			super("respawn_dialog_clock",20);
			this.p = p;
		}
		
		@Override
		public void start()
		{
			if(clock != null && !clock.isCancelled()) { return; }
			run();
		}
		
		@Override
		public void stop()
		{
			if(clock == null || clock.isCancelled()) { return; }
			clock.cancel();
			clock = null;
		}
		
		@Override
		public void execute() throws Exception
		{
			if(p == null || !p.isOnline())
			{
				stopRespawnDialogClock();
				return;
			}
			
			showDialog(p);
		}
	}
	
	public static final String LOCATIONS = "locations";

	@Override
	public JsonObject serialise() throws IllegalStateException
	{
		JsonObject obj = new JsonObject();
		JsonArray arr = new JsonArray();
		
		for(BedRespawnLocation loc : bedRespawnLocations.values())
		{
			arr.add(loc.serialise());
		}
		
		for(AnchorRespawnLocation loc : anchorRespawnLocations.values())
		{
			arr.add(loc.serialise());
		}
		
		obj.add(LOCATIONS,arr);
		return obj;
	}

	@Override
	public void deserialise(JsonObject obj) throws IllegalStateException
	{
		JsonArray arr = Deserialise.assertAndGetProperty(LOCATIONS,Deserialise.Type.JSON_ARRAY,obj).getAsJsonArray();
		
		for(int i = 0; i < arr.size(); i ++)
		{
			JsonObject objj = arr.get(i).getAsJsonObject();
			
			if(objj.has(BedRespawnLocation.BED_HEAD))
			{
				BedRespawnLocation brl = new BedRespawnLocation(this,objj);
				bedRespawnLocations.put(brl.getName(),brl);
			}
			else if(objj.has(AnchorRespawnLocation.ANCHOR_LOCATION))
			{
				AnchorRespawnLocation arl = new AnchorRespawnLocation(this,objj);
				anchorRespawnLocations.put(arl.getName(),arl);
			}
		}
		
		RespawnCtrl.cacheLocations(owner);
	}
	
	public Path getRespawnLocationsPath()
	{
		return SoulAnchor.internalFilePath("respawnlocations" + File.separator + getOwner().toString() + File.separator + "respawnlocations.json");
	}
}
