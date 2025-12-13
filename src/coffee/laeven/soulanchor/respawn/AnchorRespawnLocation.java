package coffee.laeven.soulanchor.respawn;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.RespawnAnchor;
import org.bukkit.entity.Player;

import com.google.gson.JsonObject;

import coffee.laeven.soulanchor.utils.Logg;
import coffee.laeven.soulanchor.utils.MathUtils;
import coffee.laeven.soulanchor.utils.json.PersistJson;
import coffee.laeven.soulanchor.utils.tools.Deserialise;
import coffee.laeven.soulanchor.utils.tools.Deserialise.Type;
import coffee.laeven.soulanchor.utils.tools.Serialise;

public class AnchorRespawnLocation extends RespawnLocation implements PersistJson
{
	private Location anchorLocation;
	private static List<int[]> spawnPoints = new ArrayList<>();
	
	public AnchorRespawnLocation(RespawnManager manager,String name,Location loc)
	{
		this(manager,name,loc.getBlock());
	}
	
	public AnchorRespawnLocation(RespawnManager manager,String name,Block block)
	{
		super(manager);
		Objects.requireNonNull(block,"Block cannot be null!");
		if(block.getType() != Material.RESPAWN_ANCHOR ) { throw new IllegalStateException("AnchorRespawnLocation cannot be type " + block.getType() + "! Only respawn anchors are permitted!"); }
		respawnMat = block.getType();
		anchorLocation = block.getLocation();
		this.name = name;
	}
	
	public AnchorRespawnLocation(RespawnManager manager,JsonObject obj)
	{
		super(manager,obj);
		deserialise(obj);
	}
	
	public static void createObstructionCheckPoints()
	{
		spawnPoints.add(new int[] {0,0,-1});
		spawnPoints.add(new int[] {-1,0,0});
		spawnPoints.add(new int[] {0,0,1});
		spawnPoints.add(new int[] {1,0,0});
		spawnPoints.add(new int[] {-1,0,-1});
		spawnPoints.add(new int[] {1,0,-1});
		spawnPoints.add(new int[] {-1,0,1});
		spawnPoints.add(new int[] {1,0,1});
		
		spawnPoints.add(new int[] {0,1,-1});
		spawnPoints.add(new int[] {-1,1,0});
		spawnPoints.add(new int[] {0,1,1});
		spawnPoints.add(new int[] {1,1,0});
		spawnPoints.add(new int[] {-1,1,-1});
		spawnPoints.add(new int[] {1,1,-1});
		spawnPoints.add(new int[] {-1,1,1});
		spawnPoints.add(new int[] {1,1,1});
		
		spawnPoints.add(new int[] {0,-1,-1});
		spawnPoints.add(new int[] {-1,-1,0});
		spawnPoints.add(new int[] {0,-1,1});
		spawnPoints.add(new int[] {1,-1,0});
		spawnPoints.add(new int[] {-1,-1,-1});
		spawnPoints.add(new int[] {1,-1,-1});
		spawnPoints.add(new int[] {-1,-1,1});
		spawnPoints.add(new int[] {1,-1,1});
		
		spawnPoints.add(new int[] {0,1,0});
	}
	
	@Override
	public boolean respawn()
	{
		Location spawn = anchorLocation.clone();
		
		for(int[] relativeLoc : spawnPoints)
		{
			spawn.add(relativeLoc[0],relativeLoc[1],relativeLoc[2]);
			
			if(!isObstructed(spawn))
			{
				Player p =Bukkit.getPlayer(manager.getOwner());
				if(p == null) { return false; }
				
				spawn.add(0.5,0,0.5);
				p.teleport(spawn);
				setLastUse(System.currentTimeMillis());
				
				RespawnAnchor anchor = (RespawnAnchor) anchorLocation.getBlock().getBlockData();
				anchor.setCharges(MathUtils.clamp(0,4,(anchor.getCharges() - 1)));
				anchorLocation.getBlock().setBlockData(anchor);
				return true;
			}
			
			spawn.subtract(relativeLoc[0],relativeLoc[1],relativeLoc[2]);
		}
		
		return false;
	}
	
	public Location getAnchorLocation()
	{
		return anchorLocation;
	}
	
	@Override
	public String getFormattedCords()
	{
		return "xyz: " + RespawnLocation.locationFormat.format(anchorLocation.getX()) + " " +
				RespawnLocation.locationFormat.format(anchorLocation.getY()) + " " +
				RespawnLocation.locationFormat.format(anchorLocation.getZ());
	}

	public static final String RESPAWN_MATERIAL = "respawn_material";
	public static final String NAME = "name";
	
	public static final String ANCHOR_LOCATION = "anchor_location";
	
	@Override
	public JsonObject serialise() throws IllegalStateException
	{
		JsonObject obj = new JsonObject();
		
		obj.addProperty(RESPAWN_MATERIAL,respawnMat.toString());
		obj.addProperty(NAME,name);
		obj.add(ANCHOR_LOCATION,Serialise.location(anchorLocation));
		
		return obj;
	}

	@Override
	public void deserialise(JsonObject obj) throws IllegalStateException
	{
		respawnMat = Deserialise.assertAndGetEnum(RESPAWN_MATERIAL,Material.class,obj);
		name = Deserialise.assertAndGetProperty(NAME,Type.STRING,obj).getAsString();
		anchorLocation = Deserialise.location(Deserialise.assertAndGetProperty(ANCHOR_LOCATION,Type.JSON_OBJECT,obj).getAsJsonObject());
	}

	@Override
	public boolean exists()
	{
		return getAnchorLocation().getBlock().getType() == Material.RESPAWN_ANCHOR;
	}

	@Override
	public Location getLocation()
	{
		return anchorLocation;
	}
}
