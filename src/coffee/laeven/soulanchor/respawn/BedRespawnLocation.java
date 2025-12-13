package coffee.laeven.soulanchor.respawn;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import com.google.gson.JsonObject;

import coffee.laeven.soulanchor.utils.json.PersistJson;
import coffee.laeven.soulanchor.utils.structs.SplitBlockData;
import coffee.laeven.soulanchor.utils.tools.Deserialise;
import coffee.laeven.soulanchor.utils.tools.Deserialise.Type;
import coffee.laeven.soulanchor.utils.tools.Serialise;

public class BedRespawnLocation extends RespawnLocation implements PersistJson
{
	private String facing;
	private Location bedHead;
	private static Map<String,List<int[]>> spawnPoints = new HashMap<>();
	
	public BedRespawnLocation(RespawnManager manager,String name,Location loc)
	{
		this(manager,name,loc.getBlock());
	}
	
	public BedRespawnLocation(RespawnManager manager,String name,Block block)
	{
		super(manager);
		if(!Tag.BEDS.getValues().contains(block.getType())) { throw new IllegalStateException("BedRespawnLocation cannot be type " + block.getType() + "! Only beds are permitted!"); }
		respawnMat = block.getType();
		this.name = name;
		
		SplitBlockData bd = SplitBlockData.unpack(block.getBlockData());
		
		facing = bd.get("facing");
		
		// If block is head
		if(bd.get("part").equals("foot"))
		{
			switch(facing)
			{
				case "north" -> bedHead = new Location(block.getWorld(),block.getX(),block.getY(),block.getZ() + 1);
				case "south" -> bedHead = new Location(block.getWorld(),block.getX(),block.getY(),block.getZ() - 1);
				case "east" -> bedHead = new Location(block.getWorld(),block.getX() - 1,block.getY(),block.getZ());
				case "west" -> bedHead = new Location(block.getWorld(),block.getX() + 1,block.getY(),block.getZ());
			}
		}
		// Block must be foot
		else
		{
			bedHead = new Location(block.getWorld(),block.getX(),block.getY(),block.getZ());
		}
		
		if(!Tag.BEDS.getValues().contains(bedHead.getBlock().getType()))
		{
			bedHead = null;
			throw new IllegalStateException("BedRespawnLocation is missing the head of a bed...");
		}
	}
	
	public BedRespawnLocation(RespawnManager manager,JsonObject obj)
	{
		super(manager,obj);
		deserialise(obj);
	}
	
	public static void createObstructionCheckPoints()
	{
		spawnPoints.put("north",new ArrayList<>());
		spawnPoints.get("north").add(new int[] {1,0,0});
		spawnPoints.get("north").add(new int[] {1,0,1});
		spawnPoints.get("north").add(new int[] {1,0,2});
		spawnPoints.get("north").add(new int[] {0,0,2});
		spawnPoints.get("north").add(new int[] {-1,0,0});
		spawnPoints.get("north").add(new int[] {-1,0,1});
		spawnPoints.get("north").add(new int[] {-1,0,2});
		spawnPoints.get("north").add(new int[] {0,0,-1});
		spawnPoints.get("north").add(new int[] {1,0,-1});
		spawnPoints.get("north").add(new int[] {-1,0,-1});
		spawnPoints.get("north").add(new int[] {0,1,0});
		spawnPoints.get("north").add(new int[] {0,1,1});
		
		spawnPoints.put("south",new ArrayList<>());
		spawnPoints.get("south").add(new int[] {-1,0,0});
		spawnPoints.get("south").add(new int[] {-1,0,-1});
		spawnPoints.get("south").add(new int[] {-1,0,-2});
		spawnPoints.get("south").add(new int[] {0,0,-2});
		spawnPoints.get("south").add(new int[] {1,0,0});
		spawnPoints.get("south").add(new int[] {1,0,-1});
		spawnPoints.get("south").add(new int[] {1,0,-2});
		spawnPoints.get("south").add(new int[] {0,0,1});
		spawnPoints.get("south").add(new int[] {-1,0,1});
		spawnPoints.get("south").add(new int[] {1,0,1});
		spawnPoints.get("south").add(new int[] {0,1,0});
		spawnPoints.get("south").add(new int[] {0,1,-1});
		
		spawnPoints.put("east",new ArrayList<>());
		spawnPoints.get("east").add(new int[] {0,0,1});
		spawnPoints.get("east").add(new int[] {-1,0,1});
		spawnPoints.get("east").add(new int[] {-2,0,1});
		spawnPoints.get("east").add(new int[] {-2,0,0});
		spawnPoints.get("east").add(new int[] {0,0,-1});
		spawnPoints.get("east").add(new int[] {-1,0,-1});
		spawnPoints.get("east").add(new int[] {-2,0,-1});
		spawnPoints.get("east").add(new int[] {1,0,0});
		spawnPoints.get("east").add(new int[] {1,0,1});
		spawnPoints.get("east").add(new int[] {1,0,-1});
		spawnPoints.get("east").add(new int[] {0,1,0});
		spawnPoints.get("east").add(new int[] {-1,1,0});
		
		spawnPoints.put("west",new ArrayList<>());
		spawnPoints.get("west").add(new int[] {0,0,-1});
		spawnPoints.get("west").add(new int[] {1,0,-1});
		spawnPoints.get("west").add(new int[] {2,0,-1});
		spawnPoints.get("west").add(new int[] {2,0,0});
		spawnPoints.get("west").add(new int[] {0,0,1});
		spawnPoints.get("west").add(new int[] {1,0,1});
		spawnPoints.get("west").add(new int[] {2,0,1});
		spawnPoints.get("west").add(new int[] {-1,0,0});
		spawnPoints.get("west").add(new int[] {-1,0,-1});
		spawnPoints.get("west").add(new int[] {-1,0,1});
		spawnPoints.get("west").add(new int[] {0,1,0});
		spawnPoints.get("west").add(new int[] {1,1,0});
	}
	
	@Override
	public boolean respawn()
	{
		Location spawn = bedHead.clone();
		
		for(int[] relativeLoc : spawnPoints.get(facing))
		{
			spawn.add(relativeLoc[0],relativeLoc[1],relativeLoc[2]);
			
			if(!isObstructed(spawn))
			{
				Player p =Bukkit.getPlayer(manager.getOwner());
				if(p == null) { return false; }
				
				spawn.add(0.5,0,0.5);
				p.teleport(spawn);
				setLastUse(System.currentTimeMillis());
				return true;
			}
			
			spawn.subtract(relativeLoc[0],relativeLoc[1],relativeLoc[2]);
		}
		
		return false;
	}
	
	public Location getHeadOfBed()
	{
		return bedHead;
	}
	
	@Override
	public String getFormattedCords()
	{
		return "xyz: " + RespawnLocation.locationFormat.format(bedHead.getX()) + " " +
				RespawnLocation.locationFormat.format(bedHead.getY()) + " " +
				RespawnLocation.locationFormat.format(bedHead.getZ());
	}

	public static final String RESPAWN_MATERIAL = "respawn_material";
	public static final String NAME = "name";
	
	public static final String FACING = "facing";
	public static final String BED_HEAD = "bed_head";
	
	@Override
	public JsonObject serialise() throws IllegalStateException
	{
		JsonObject obj = new JsonObject();
		
		obj.addProperty(RESPAWN_MATERIAL,respawnMat.toString());
		obj.addProperty(NAME,name);
		obj.addProperty(FACING,facing);
		obj.add(BED_HEAD,Serialise.location(bedHead));
		
		return obj;
	}

	@Override
	public void deserialise(JsonObject obj) throws IllegalStateException
	{
		respawnMat = Deserialise.assertAndGetEnum(RESPAWN_MATERIAL,Material.class,obj);
		name = Deserialise.assertAndGetProperty(NAME,Type.STRING,obj).getAsString();
		facing = Deserialise.assertAndGetProperty(FACING,Type.STRING,obj).getAsString();
		bedHead = Deserialise.location(Deserialise.assertAndGetProperty(BED_HEAD,Type.JSON_OBJECT,obj).getAsJsonObject());
	}

	@Override
	public boolean exists()
	{
		return Tag.BEDS.getValues().contains(getHeadOfBed().getBlock().getType());
	}

	@Override
	public Location getLocation()
	{
		return bedHead;
	}
}
