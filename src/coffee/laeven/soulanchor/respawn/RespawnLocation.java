package coffee.laeven.soulanchor.respawn;

import java.text.DecimalFormat;
import java.util.Objects;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import com.google.gson.JsonObject;

import coffee.laeven.soulanchor.utils.Logg;
import coffee.laeven.soulanchor.utils.TimeUtils;
import coffee.laeven.soulanchor.utils.json.PersistJson;

public abstract class RespawnLocation implements PersistJson
{
	public static DecimalFormat locationFormat = new DecimalFormat("#.#");
	
	protected RespawnManager manager;
	protected Material respawnMat;
	protected String name;
	protected long lastUse = 0;
	
	@SuppressWarnings("unchecked")
	public static <T extends RespawnLocation> T of(Player p,String name,Block block)
	{
		Objects.requireNonNull(block,"Block cannot be null!");
		if(!Tag.BEDS.getValues().contains(block.getType()) && block.getType() != Material.RESPAWN_ANCHOR ) { throw new IllegalStateException("RespawnLocation cannot be type " + block.getType() + "! Only beds and respawn anchors are permitted!"); }
		
		if(block.getType() == Material.RESPAWN_ANCHOR)
		{
			return (T) new AnchorRespawnLocation(RespawnCtrl.getRespawnManager(p.getUniqueId()),name,block);
		}
		
		return (T) new BedRespawnLocation(RespawnCtrl.getRespawnManager(p.getUniqueId()),name,block);
	}
	
	@SuppressWarnings("unchecked")
	public static <T extends RespawnLocation> T of(Player p,String name,Location loc)
	{
		Objects.requireNonNull(loc,"Location cannot be null!");
		if(!Tag.BEDS.getValues().contains(loc.getBlock().getType()) && loc.getBlock().getType() != Material.RESPAWN_ANCHOR ) { throw new IllegalStateException("RespawnLocation cannot be type " + loc.getBlock().getType() + "! Only beds and respawn anchors are permitted!"); }
		
		if(loc.getBlock().getType() == Material.RESPAWN_ANCHOR)
		{
			return (T) new AnchorRespawnLocation(RespawnCtrl.getRespawnManager(p.getUniqueId()),name,loc);
		}
		
		return (T) new BedRespawnLocation(RespawnCtrl.getRespawnManager(p.getUniqueId()),name,loc);
	}
	
	public RespawnLocation(RespawnManager manager)
	{
		this.manager = manager;
	}
	
	public RespawnLocation(RespawnManager manager,JsonObject obj)
	{
		this.manager = manager;
		deserialise(obj);
	}
	
	public abstract boolean respawn();
	
	/**
	 * Checks if a player can exist in this block space
	 * @param loc Location to check
	 * @return
	 */
	protected boolean isObstructed(Location loc)
	{
		// Check block space player stands in
		Material mat = loc.getBlock().getType();
		Logg.debug("IsAir:" +  mat.isAir() + ", IsCollide:" + mat.isCollidable() + ", IsSolid:" + mat.isSolid());
		if(!mat.isAir() && mat.isCollidable()) { return true; }
		
		// Check block underneath
		loc.subtract(0d,1d,0);
		mat = loc.getBlock().getType();
		if(mat.isAir() && !mat.isCollidable() && !mat.isSolid()) { loc.add(0d,1d,0); return true; }
		loc.add(0d,1d,0);
		
		// Check block above
		loc.add(0d,1d,0);
		mat = loc.getBlock().getType();
		if(!mat.isAir() && mat.isCollidable()) { loc.subtract(0d,1d,0); return true; }
		loc.subtract(0d,1d,0);
		
		return false;
	}
	
	public RespawnManager getManager()
	{
		return manager;
	}

	public Material getRespawnMat()
	{
		return respawnMat;
	}

	public String getName()
	{
		return name;
	}
	
	public String getFormattedRemainingCooldown()
	{
		if((getLastUse() + getUseCooldown()) >  System.currentTimeMillis())
		{
			return TimeUtils.getDateFormat(((getLastUse() + getUseCooldown()) - System.currentTimeMillis()),TimeUtils.PATTERN_COLON_mm_ss);
		}
		
		return "00:00";
	}
	
	public abstract String getFormattedCords();
	
	public abstract boolean exists();
	
	public abstract Location getLocation();

	public long getUseCooldown()
	{
		return RespawnCtrl.Config.RESPAWN_COOLDOWN.get() * 1000;
	}

	public long getLastUse()
	{
		return lastUse;
	}

	public void setLastUse(long lastUse)
	{
		this.lastUse = lastUse;
	}
}
