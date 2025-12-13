package coffee.laeven.soulanchor.playerdata;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Player;
import org.bukkit.entity.Pose;
import org.bukkit.inventory.MainHand;
import org.bukkit.potion.PotionEffect;

import com.destroystokyo.paper.SkinParts;
import com.destroystokyo.paper.profile.PlayerProfile;
import com.google.gson.JsonObject;

import coffee.laeven.soulanchor.playerdata.PlayerInventory.Slot;
import coffee.laeven.soulanchor.utils.ColourUtils;
import coffee.laeven.soulanchor.utils.DelayUtils;
import coffee.laeven.soulanchor.utils.Logg;
import coffee.laeven.soulanchor.utils.PlayerUtils;
import coffee.laeven.soulanchor.utils.data.DataUtils;
import coffee.laeven.soulanchor.utils.json.PersistJson;
import coffee.laeven.soulanchor.utils.structs.Pair;
import coffee.laeven.soulanchor.utils.tools.Deserialise;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import net.kyori.adventure.text.Component;

/**
 * 
 * @author Laeven
 *
 */
public class PlayerMannequin implements PersistJson
{
	private PlayerData parent;
	private Mannequin man = null;
	private UUID mannequinUUID = null;
	private Entity vehicle = null;
	private UUID vehicleUUID = null;
	private boolean dead = false;
	private boolean inVehicle = false;
	
	public PlayerMannequin(PlayerData data)
	{
		this.parent = data;
	}
	
	public Mannequin getMannequin()
	{
		return man;
	}
	
	/**
	 * Find the mannequin in the world that is represented by this objects mannequinUUID
	 */
	public void bindEntity()
	{
		if(dead || mannequinUUID == null)
		{
			Logg.verb("[" +(parent.getName()) +"] - Mannequin is dead or has no UUID. Not expecting a mannequin in world...",Logg.VerbGroup.PLAYER_DATA);
			return;
		}
		
		PlayerEntityData ped = parent.getEntityData();
		
		ped.getLocation().getChunk().load(true);
		man = (Mannequin) ped.getLocation().getWorld().getEntity(mannequinUUID);
		
		if(man != null)
		{
			Logg.verb("[" +(parent.getName()) +"] - Mannequin entity binded successfully via UUID!",Logg.VerbGroup.PLAYER_DATA);
			return;
		}
		
		// Could not find via UUID, find using near entities
		Collection<Mannequin> mans =  ped.getLocation().getNearbyEntitiesByType(Mannequin.class,10);
		
		for(Mannequin mann : mans)
		{
			Logg.debug("Mannequin Entity " + mann.getUniqueId());
			
			if(!DataUtils.has("owner",mann)) { continue; }
			if(DataUtils.get("owner",mann).asString().equals(parent.getOwner().toString()))
			{
				mannequinUUID = mann.getUniqueId();
				man = mann;
				Logg.verb("[" +(parent.getName()) +"] - Mannequin entity binded successfully via search!",Logg.VerbGroup.PLAYER_DATA);
				return;
			}
		}
		
		Logg.verb("[" +(parent.getName()) +"] - Mannequin entity not binded!",Logg.VerbGroup.PLAYER_DATA);
	}
	
	/**
	 * cleans up any duplicate mannequins that stay spawned for unknown reasons after a player joins
	 */
	public void cleanup()
	{
		PlayerEntityData ped = parent.getEntityData();
		
		// Could not find via UUID, find using near entities
		Collection<Mannequin> mans =  ped.getLocation().getNearbyEntitiesByType(Mannequin.class,5);
		
		for(Mannequin mann : mans)
		{
			// Check mannequin is a sleeping corpse for a player
			if(!DataUtils.has("owner",mann)) { continue; }
			
			// Check the mannequin owner is for this player
			if(!DataUtils.get("owner",mann).asString().equals(parent.getOwner().toString())) { continue; }
			
			Logg.warn("Duplicate mannequin removed! " + mann.getUniqueId());
			mann.remove();
		}
	}
	
	/**
	 * Overwrites the players mannequin entity data with the saved
	 * entity data stored in this object
	 * @return 
	 */
	public void spawn()
	{
		if(dead) { return; }
		
		despawn();
		
		PlayerEntityData ped = parent.getEntityData();
		PlayerProfile pp = Bukkit.createProfile(getParent().getOwner());
		
		if(!ped.getLocation().getChunk().load(true))
		{
			Logg.error("Could not spawn mannequin for " + getParent().getOwner() + ". Chunk could not be loaded " + ped.getLocation().getChunk().getX() + "," + ped.getLocation().getChunk().getZ());
			return;
		}
		
		// Find entity in world
		if(mannequinUUID != null)
		{
			Logg.verb("[" +(parent.getName()) +"] - Expecting mannequin! Searching for entity...",Logg.VerbGroup.PLAYER_DATA);
			bindEntity();
			
			// If we found it already exists in the world don't spawn another, return
			if(man != null) { return; }
			else
			{
				Logg.verb("[" +(parent.getName()) +"] - Mannequin entity not found, spawning new one!",Logg.VerbGroup.PLAYER_DATA);
			}
		}
		
		Logg.verb("[" +(parent.getName()) +"] - Spawning new mannequin entity...",Logg.VerbGroup.PLAYER_DATA);
		
		man = (Mannequin) ped.getLocation().getWorld().spawnEntity(ped.getLocation(),EntityType.MANNEQUIN);
		mannequinUUID = man.getUniqueId();
		
		DataUtils.set("owner",getParent().getOwner().toString(),man);
		
		for(PotionEffect eff : ped.getPotionEffects())
		{
			man.addPotionEffect(eff);
		}
		
		for(Iterator<Attribute> it = Registry.ATTRIBUTE.iterator(); it.hasNext();)
		{
			Attribute attribute = it.next();
			AttributeInstance attIns = man.getAttribute(attribute);
			String attributeName = attribute.getKey().getKey();
			
			// If attribute is not applicable to player then it will be null. Also check if its even in the map (new attributes will not be)
			if(attIns == null || !ped.getAttributes().containsKey(attributeName) ) { continue; }
			
			// Get base value and modifiers
			Pair<Double,Collection<AttributeModifier>> attributeBaseAndMods = ped.getAttributes().get(attributeName);
			
			attIns.setBaseValue(attributeBaseAndMods.getValueA());
			
			// Remove old modifiers (if any)
			for(AttributeModifier mod : attIns.getModifiers())
			{
				attIns.removeModifier(mod);
			}
			
			// Set new modifiers
			for(AttributeModifier mod : attributeBaseAndMods.getValueB())
			{
				attIns.addModifier(mod);
			}
		}
		
		man.setMainHand(MainHand.RIGHT);
		man.setProfile(ResolvableProfile.resolvableProfile(pp));
		man.setSkinParts(SkinParts.allParts());
		man.setDescription(null);
		man.customName(Component.text(ColourUtils.translate("&c" + getParent().getName())));
		man.setCustomNameVisible(true);
		man.setPose(Pose.SLEEPING);
		
		man.getEquipment().setBoots(parent.getInventory().getItem(PlayerInventory.Slot.BOOT_SLOT));
		man.getEquipment().setChestplate(parent.getInventory().getItem(PlayerInventory.Slot.CHEST_SLOT));
		man.getEquipment().setLeggings(parent.getInventory().getItem(PlayerInventory.Slot.LEGS_SLOT));
		man.getEquipment().setHelmet(parent.getInventory().getItem(PlayerInventory.Slot.HELM_SLOT));
		man.getEquipment().setItemInMainHand(parent.getInventory().getItem(parent.getInventory().getMainHandSlot()));
		man.getEquipment().setItemInOffHand(parent.getInventory().getItem(PlayerInventory.Slot.OFFHAND_SLOT));
		
		man.setHealth(ped.getHealth());
		man.setFireTicks(ped.getFireTicks());
		man.setFallDistance(ped.getFallDistance());
		man.setGliding(ped.isGliding());
		man.setGlowing(ped.isGlowing());
		man.setFreezeTicks(ped.getFreezeTicks());
		man.setMaximumNoDamageTicks(ped.getMaxNoDamageTicks());
		man.setNoDamageTicks(ped.getNoDamageTicks());
		man.setVelocity(ped.getVelocity());
		man.setMaximumAir(ped.getMaxAir());
		man.setRemainingAir(ped.getRemainingAir());
		
		if(!inVehicle) { return; }
		if(vehicleUUID == null)
		{
			inVehicle = false;
			vehicle = null;
			vehicleUUID = null;
			Logg.error("Could not spawn mannequin in vehicle!");
			return;
		}
		
		// Find entity in world
		Logg.verb("Vehicle UUID available. Searching for entity...",Logg.VerbGroup.PLAYER_DATA);
		vehicle = ped.getLocation().getWorld().getEntity(vehicleUUID);
		
		if(vehicle == null)
		{
			inVehicle = false;
			vehicle = null;
			vehicleUUID = null;
			Logg.verb("Vehicle entity not found!",Logg.VerbGroup.PLAYER_DATA);
			return;
		}
		
		Logg.verb("Vehicle found!",Logg.VerbGroup.PLAYER_DATA);
		vehicle.addPassenger(man);
	}
	
	public void despawn()
	{
		if(man == null || man.isDead()) { return; }
		
		if(inVehicle && vehicle != null)
		{
			vehicle.removePassenger(man);
			man.remove();
			mannequinUUID = null;
		}
		else
		{
			man.remove();
			mannequinUUID = null;
			inVehicle = false;
			vehicle = null;
			vehicleUUID = null;
		}
	}
	
	public void loadArmourToMannequin()
	{
		Logg.debug("<4>>>");
		if(dead) { return; }
		Logg.debug("<5>>>");
		PlayerInventory inv = parent.getInventory();
		
		if(inv.containsItem(inv.getMainHandSlot())) { man.getEquipment().setItemInMainHand(inv.getItem(inv.getMainHandSlot()),false); } else { man.getEquipment().setItemInMainHand(null,false); }
		if(inv.containsItem(Slot.OFFHAND_SLOT)) { man.getEquipment().setItemInOffHand(inv.getItem(Slot.OFFHAND_SLOT),false); } else { man.getEquipment().setItemInOffHand(null,false); }
		
		if(inv.containsItem(Slot.BOOT_SLOT)) { man.getEquipment().setBoots(inv.getItem(Slot.BOOT_SLOT),false); } else { man.getEquipment().setBoots(null,false); }
		if(inv.containsItem(Slot.LEGS_SLOT)) { man.getEquipment().setLeggings(inv.getItem(Slot.LEGS_SLOT),false); } else { man.getEquipment().setLeggings(null,false); }
		if(inv.containsItem(Slot.CHEST_SLOT)) { man.getEquipment().setChestplate(inv.getItem(Slot.CHEST_SLOT),false); } else { man.getEquipment().setChestplate(null,false); }
		if(inv.containsItem(Slot.HELM_SLOT)) { man.getEquipment().setHelmet(inv.getItem(Slot.HELM_SLOT),false); } else { man.getEquipment().setHelmet(null,false); }
	}
	
	public void updateFromMannequin()
	{
		if(man == null || dead) { return; }
		
		PlayerEntityData ped = parent.getEntityData();
		
		Map<String,Pair<Double,Collection<AttributeModifier>>> attributes = new HashMap<>();
		
		for(Iterator<Attribute> it = Registry.ATTRIBUTE.iterator(); it.hasNext();)
		{
			Attribute attribute = it.next();
			AttributeInstance attIns = man.getAttribute(attribute);
			
			// If attribute is not applicable to player then it will be null
			if(attIns == null) { continue; }
			
			if(attribute.getKey().getKey().equals("movement_speed"))
			{
				Logg.debug("Setting to data from player -> movement_speed: " + attIns.getBaseValue());
			}
			
			attributes.put(attribute.getKey().getKey(),new Pair<>(attIns.getBaseValue(),attIns.getModifiers()));
		}
		
		ped.setAttributes(attributes);
		ped.setPotionEffects(man.getActivePotionEffects());
		ped.setLocation(man.getLocation());
		ped.setHealth(man.getHealth());
		ped.setFireTicks(man.getFireTicks());
		ped.setFallDistance(man.getFallDistance());
		ped.setGliding(man.isGliding());
		ped.setGlowing(man.isGlowing());
		ped.setFreezeTicks(man.getFreezeTicks());
		ped.setMaxNoDamageTicks(man.getMaximumNoDamageTicks());
		ped.setNoDamageTicks(man.getNoDamageTicks());
		ped.setVelocity(ped.getVelocity());
		ped.setMaxAir(man.getMaximumAir());
		ped.setRemainingAir(man.getRemainingAir());
		
		if(man.isInsideVehicle())
		{
			inVehicle = true;
			vehicle = man.getVehicle();
			vehicleUUID = man.getVehicle().getUniqueId();
		}
		else
		{
			inVehicle = false;
			vehicle = null;
			vehicleUUID = null;
		}
	}
	
	public void onDeath()
	{
		// In the event an orphaned mannequin appears and its not directly attached to this account
		if(man == null) { return; }
		
		PlayerEntityData ped = parent.getEntityData();
		
		// Drop inventory
		parent.getInventory().drop(man.getLocation());
		
		// Retrieve xp
		int experienceToDrop = ped.getExpTotal();
		ped.setExpTotal(0);
		ped.setLocation(Bukkit.getWorlds().iterator().next().getSpawnLocation());
		
		// Drop enderchest
		if(PlayerDataCtrl.Config.DROP_ENDER_CHEST_ON_DEATH.get())
		{
			parent.getEnderchest().drop(ped.getLocation());
		}
		
		// Drop exp
		PlayerUtils.experienceToOrbs(experienceToDrop,ped.getLocation());
		
		// Mark as dead
		this.dead = true;
		
		// Mannequin is dead so there should no longer be a UUID associated
		mannequinUUID = null;
		inVehicle = false;
		vehicle = null;
		vehicleUUID = null;
	}
	
	/**
	 * When the owning player rejoins the server after their mannequin was killed
	 * @param e
	 */
	public void onRespawn(Player p)
	{
		this.dead = false;
		
		// Stop them dropping experience, their mannequin should of already dropped it
		p.setTotalExperience(0);
		
		// Set health to 0 to force a death
		p.setHealth(0);
		
		// Force respawn them
		p.spigot().respawn();
	}
	
	public void getInVehicle(Player p)
	{
		DelayUtils.executeDelayedBukkitTask(() ->
		{
			if(this.vehicle == null)
			{
				Logg.warn("Player " + p.getName() + " attempted to get into a null vehicle!");
				return;
			}
			
			vehicle.addPassenger(p);
		},1);
	}
	
	public boolean isDead()
	{
		return dead;
	}
	
	public boolean isInVehicle()
	{
		return inVehicle;
	}

	public void setInVehicle(boolean inVehicle)
	{
		this.inVehicle = inVehicle;
	}

	public UUID getVehicleUUID()
	{
		return vehicleUUID;
	}

	public void setVehicleUUID(UUID vehicleUUID)
	{
		this.vehicleUUID = vehicleUUID;
	}

	public void setParent(PlayerData parent)
	{
		this.parent = parent;
	}
	
	public PlayerData getParent()
	{
		return parent;
	}
	
	public static final String MANNEQUIN_DEAD = "mannequin_dead";
	public static final String MANNEQUIN_UUID = "mannequin_uuid";
	public static final String IS_IN_VEHICLE = "is_in_vehicle";
	public static final String VEHICLE_UUID = "vehicle_uuid";
	
	@Override
	public JsonObject serialise() throws IllegalStateException
	{
		JsonObject obj = new JsonObject();
		
		obj.addProperty(MANNEQUIN_DEAD,dead);
		
		if(mannequinUUID != null)
		{
			obj.addProperty(MANNEQUIN_UUID,mannequinUUID.toString());
		}
		
		obj.addProperty(IS_IN_VEHICLE,inVehicle);
		
		if(!inVehicle || vehicle == null) { return obj; }
		
		obj.addProperty(VEHICLE_UUID,vehicleUUID.toString());
		
		return obj;
	}

	@Override
	public void deserialise(JsonObject obj) throws IllegalStateException
	{
		dead = Deserialise.assertAndGetProperty(MANNEQUIN_DEAD,Deserialise.Type.BOOLEAN,obj).getAsBoolean();
		
		Deserialise.assertPropertyIfHas(MANNEQUIN_UUID,Deserialise.Type.STRING,obj);
		
		if(obj.has(MANNEQUIN_UUID))
		{
			mannequinUUID = Deserialise.uuid(obj.get(MANNEQUIN_UUID));
		}
		
		inVehicle = Deserialise.assertAndGetBooleanIfHas(IS_IN_VEHICLE,obj,false);
		
		if(!inVehicle) { return; }
		
		Deserialise.assertProperty(VEHICLE_UUID,Deserialise.Type.STRING,obj);
		vehicleUUID = Deserialise.uuid(obj.get(VEHICLE_UUID));
	}
}