package coffee.laeven.soulanchor.playerdata;

import java.io.File;
import java.nio.file.Path;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.google.gson.JsonObject;

import coffee.laeven.soulanchor.SoulAnchor;
import coffee.laeven.soulanchor.death.DeathRecord;
import coffee.laeven.soulanchor.death.EnvDeathRecord;
import coffee.laeven.soulanchor.death.PlayerDeathRecord;
import coffee.laeven.soulanchor.utils.Logg;
import coffee.laeven.soulanchor.utils.json.JUtils;
import coffee.laeven.soulanchor.utils.json.PersistJson;
import coffee.laeven.soulanchor.utils.tools.Deserialise;
import coffee.laeven.soulanchor.utils.tools.Deserialise.Type;

/**
 * 
 * @author Laeven
 *
 */
public class PlayerData implements PersistJson
{
	private UUID owner = null;
	private String name = null;
	
	private DeathRecord lastDeathRecord = null;
	
	private PlayerInventory inv = null;
	private PlayerEnderchest echest = null;
	private PlayerEntityData entityData = null;
	private PlayerMannequin mannequin = null;
	
	/**
	 * Create a new PlayerData
	 * @param p Player
	 */
	public PlayerData(Player p)
	{
		this(p.getUniqueId());
		name = p.getName();
	}
	
	/**
	 * Create a new PlayerData
	 * @param uuid Player UUID
	 */
	public PlayerData(UUID uuid)
	{
		this.owner = uuid;
		
		Player p = Bukkit.getPlayer(owner);
		
		if(p != null)
		{
			name = p.getName();
		}
	}

	/**
	 * Owner of account
	 * @return
	 */
	public UUID getOwner()
	{
		return owner;
	}
	
	public String getName()
	{
		if(name == null)
		{
			Player p = Bukkit.getPlayer(owner);
			
			if(p != null)
			{
				name = p.getName();
			}
		}
		
		return name;
	}
	
	protected void setName(String name)
	{
		this.name = name;
	}

	public DeathRecord getLastDeathRecord()
	{
		return lastDeathRecord;
	}

	public void setLastDeathRecord(DeathRecord lastDeathRecord)
	{
		this.lastDeathRecord = lastDeathRecord;
	}

	public PlayerInventory getInventory()
	{
		if(this.inv == null) { this.inv = new PlayerInventory(this); }		
		return inv;
	}
	
	public void setInventory(PlayerInventory inv)
	{
		this.inv = inv;
	}
	
	public PlayerEnderchest getEnderchest()
	{
		if(this.echest == null) { this.echest = new PlayerEnderchest(this); }		
		return echest;
	}
	
	public void setEnderchest(PlayerEnderchest echest)
	{
		this.echest = echest;
	}
	
	public PlayerEntityData getEntityData()
	{
		if(this.entityData == null) { this.entityData = new PlayerEntityData(this); }		
		return entityData;
	}
	
	public void setEntityData(PlayerEntityData entityData)
	{
		this.entityData = entityData;
	}
	
	public PlayerMannequin getMannequin()
	{
		if(this.mannequin == null) { this.mannequin = new PlayerMannequin(this); }		
		return mannequin;
	}
	
	public void setMannequin(PlayerMannequin mannequin)
	{
		this.mannequin = mannequin;
		
	}

	public void printDataToConsole()
	{
		try
		{
			String json = JUtils.toJsonString(serialise(),true);
			Logg.info("Player Data Json > " + owner.toString());
			Logg.info("&e" + json);
			return;
		}
		catch(IllegalStateException e)
		{
			Logg.error("Could not serialise PlayerData " + owner.toString(),e);
		}
	}

	/**
	 * Get the file path of where a players data file is stored.
	 * @return Path of a players data file.
	 */
	public Path getPlayerDataPath()
	{
		return SoulAnchor.internalFilePath("playerdata" + File.separator + getOwner().toString() + File.separator + "playerdata.json");
	}
	
	public static final String OWNER = "owner";
	public static final String NAME = "name";
	public static final String PLAYER_INVENTORY = "player_inventory";
	public static final String PLAYER_ENDERCHEST = "player_enderchest";
	public static final String PLAYER_ENTITY = "player_entity";
	public static final String PLAYER_MANNEQUIN = "player_mannequin";
	
	public static final String LAST_DEATH_RECORD = "last_death_record";

	@Override
	public JsonObject serialise() throws IllegalStateException
	{
		JsonObject obj = new JsonObject();
		
		obj.addProperty(OWNER,owner.toString());
		obj.addProperty(NAME,name);
		
		if(lastDeathRecord != null) { obj.add(LAST_DEATH_RECORD,lastDeathRecord.serialise()); }
		
		obj.add(PLAYER_INVENTORY,getInventory().serialise());
		obj.add(PLAYER_ENDERCHEST,getEnderchest().serialise());
		obj.add(PLAYER_ENTITY,getEntityData().serialise());
		obj.add(PLAYER_MANNEQUIN,getMannequin().serialise());
		return obj;
	}

	@Override
	public void deserialise(JsonObject obj) throws IllegalStateException
	{
		Deserialise.assertProperty(OWNER,Deserialise.Type.STRING,obj);
		name = Deserialise.assertAndGetProperty(NAME,Deserialise.Type.STRING,obj).getAsString();
		
		if(obj.has(LAST_DEATH_RECORD))
		{
			boolean isPlayerDeathRecord = Deserialise.assertAndGetProperty(PlayerDeathRecord.IS_PLAYER_DEATH_RECORD,Type.BOOLEAN,obj.get(LAST_DEATH_RECORD).getAsJsonObject()).getAsBoolean();
			
			if(isPlayerDeathRecord)
			{
				lastDeathRecord = new PlayerDeathRecord(obj.get(LAST_DEATH_RECORD).getAsJsonObject());
			}
			else
			{
				lastDeathRecord = new EnvDeathRecord(obj.get(LAST_DEATH_RECORD).getAsJsonObject());
			}
		}
		
		Deserialise.assertProperty(PLAYER_INVENTORY,Deserialise.Type.JSON_OBJECT,obj);
		Deserialise.assertProperty(PLAYER_ENDERCHEST,Deserialise.Type.JSON_OBJECT,obj);
		Deserialise.assertProperty(PLAYER_ENTITY,Deserialise.Type.JSON_OBJECT,obj);
		Deserialise.assertProperty(PLAYER_MANNEQUIN,Deserialise.Type.JSON_OBJECT,obj);
		
		owner = Deserialise.uuid(obj.get(OWNER));
		
		getInventory().deserialise(obj.get(PLAYER_INVENTORY).getAsJsonObject());
		getEnderchest().deserialise(obj.get(PLAYER_ENDERCHEST).getAsJsonObject());
		getEntityData().deserialise(obj.get(PLAYER_ENTITY).getAsJsonObject());
		getMannequin().deserialise(obj.get(PLAYER_MANNEQUIN).getAsJsonObject());
	}
}