package coffee.laeven.soulanchor.playerdata;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.potion.PotionEffect;
import org.bukkit.util.Vector;

import com.google.gson.JsonObject;

import coffee.laeven.soulanchor.utils.Logg;
import coffee.laeven.soulanchor.utils.PlayerUtils;
import coffee.laeven.soulanchor.utils.WorldUtils;
import coffee.laeven.soulanchor.utils.json.PersistJson;
import coffee.laeven.soulanchor.utils.structs.Pair;
import coffee.laeven.soulanchor.utils.tools.Deserialise;
import coffee.laeven.soulanchor.utils.tools.Serialise;

/**
 * 
 * @author Laeven
 *
 */
public class PlayerEntityData implements PersistJson
{
	private PlayerData parent;
	
	private GameMode gamemode = GameMode.SURVIVAL;
	private Location location = new Location(Bukkit.getWorld(WorldUtils.getDefaultWorldName()),0,Bukkit.getWorlds().getFirst().getHighestBlockYAt(0,0),0);
	private int expTotal = 0;
	private boolean allowFlight = false;
	private float flySpeed = 0.1f;
	private boolean isHealthScaled = false;
	private double healthScale = 20.0d;
	private double health = 20.0d;
	private float exhaustion = 0.0f;
	private int starvationRate = 80;
	private int foodLevel = 20;
	private Location respawnLocation = null;
	private float walkSpeed = 0.2f;
	private int fireTicks = -20;
	private float fallDistance = 0.0f;
	private boolean isGliding = false;
	private boolean isGlowing = false;
	private int freezeTicks = 0;
	private int maxNoDamageTicks = 20;
	private int noDamageTicks = 0;
	private Vector velocity = new Vector(0.0d,-0.0784000015258789d,0.0d);
	private int maxAir = 300;
	private int remainingAir = 300;
	private Collection<PotionEffect> potionEffects = List.of();
	private Map<String,Pair<Double,Collection<AttributeModifier>>> attributes = new HashMap<>();
	
	public PlayerEntityData(PlayerData data)
	{
		this.parent = data;
	}
	
	public void onPostRespawn()
	{
		updateFromPlayer();
	}
	
	/**
	 * Updates the contents of this object with the owners entity data
	 */
	public void updateFromPlayer()
	{
		if(!PlayerUtils.isOnline(parent.getOwner())) { return; }
		
		Player p = PlayerUtils.getPlayer(parent.getOwner());
		
		attributes.clear();
		
		for(Iterator<Attribute> it = Registry.ATTRIBUTE.iterator(); it.hasNext();)
		{
			Attribute attribute = it.next();
			AttributeInstance attIns = p.getAttribute(attribute);
			
			// If attribute is not applicable to player then it will be null
			if(attIns == null) { continue; }
			
			if(attribute.getKey().getKey().equals("movement_speed"))
			{
				Logg.debug("Setting to data from player -> movement_speed: " + attIns.getBaseValue());
			}
			
			attributes.put(attribute.getKey().getKey(),new Pair<>(attIns.getBaseValue(),attIns.getModifiers()));
		}
		
		getParent().setName(p.getName());
		gamemode = p.getGameMode();
		location = p.getLocation();
		expTotal = p.getTotalExperience();
		allowFlight = p.getAllowFlight();
		flySpeed = p.getFlySpeed();
		isHealthScaled = p.isHealthScaled();
		healthScale = p.getHealthScale();
		health = p.getHealth();
		exhaustion = p.getExhaustion();
		starvationRate = p.getStarvationRate();
		foodLevel = p.getFoodLevel();
		respawnLocation = p.getRespawnLocation();
		walkSpeed = p.getWalkSpeed();
		fireTicks = p.getFireTicks();
		fallDistance = p.getFallDistance();
		isGliding = p.isGliding();
		isGlowing = p.isGlowing();
		freezeTicks = p.getFreezeTicks();
		maxNoDamageTicks = p.getMaximumNoDamageTicks();
		noDamageTicks = p.getNoDamageTicks();
		velocity = p.getVelocity();
		maxAir = p.getMaximumAir();
		remainingAir = p.getRemainingAir();
		potionEffects = p.getActivePotionEffects();
	}
	
	/**
	 * Overwrites the players entity data with the saved
	 * entity data stored in this object
	 */
	public void loadToPlayer()
	{
		if(!PlayerUtils.isOnline(parent.getOwner())) { return; }
		
		Player p = PlayerUtils.getPlayer(parent.getOwner());
		
		p.setGameMode(gamemode);
		p.teleport(location,TeleportCause.PLUGIN);
		p.setTotalExperience(expTotal);
		p.setAllowFlight(allowFlight);
		p.setFlySpeed(flySpeed);
		p.setHealthScaled(isHealthScaled);
		p.setHealthScale(healthScale);
		p.setHealth(health);
		p.setExhaustion(exhaustion);
		p.setStarvationRate(starvationRate);
		p.setFoodLevel(foodLevel);
		p.setRespawnLocation(respawnLocation);
		p.setWalkSpeed(walkSpeed);
		p.setFireTicks(fireTicks);
		p.setFallDistance(fallDistance);
		p.setGliding(isGliding);
		p.setGlowing(isGlowing);
		p.setFreezeTicks(freezeTicks);
		p.setMaximumNoDamageTicks(maxNoDamageTicks);
		p.setNoDamageTicks(noDamageTicks);
		p.setVelocity(velocity);
		p.setMaximumAir(maxAir);
		p.setRemainingAir(remainingAir);
		
		for(Iterator<PotionEffect> it = p.getActivePotionEffects().iterator(); it.hasNext();)
		{
			PotionEffect eff = it.next();
			p.removePotionEffect(eff.getType());
		}
		
		for(PotionEffect eff : potionEffects)
		{
			p.addPotionEffect(eff);
		}
		
		for(Iterator<Attribute> it = Registry.ATTRIBUTE.iterator(); it.hasNext();)
		{
			Attribute attribute = it.next();
			AttributeInstance attIns = p.getAttribute(attribute);
			String attributeName = attribute.getKey().getKey();
			
			// If attribute is not applicable to player then it will be null. Also check if its even in the map (new attributes will not be)
			if(attIns == null || !attributes.containsKey(attributeName) ) { continue; }
			
			// Get base value and modifiers
			Pair<Double,Collection<AttributeModifier>> attributeBaseAndMods = attributes.get(attributeName);
			
			if(attribute.getKey().getKey().equals("movement_speed"))
			{
				Logg.debug("Setting to player from data -> movement_speed: " + attributeBaseAndMods.getValueA());
			}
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
	}
	
	public GameMode getGamemode()
	{
		return gamemode;
	}

	public void setGamemode(GameMode gamemode)
	{
		this.gamemode = gamemode;
	}

	public Location getLocation()
	{
		return location;
	}

	public void setLocation(Location location)
	{
		this.location = location;
	}

	public int getExpTotal()
	{
		return expTotal;
	}

	public void setExpTotal(int expTotal)
	{
		this.expTotal = expTotal;
	}

	public boolean isAllowFlight()
	{
		return allowFlight;
	}

	public void setAllowFlight(boolean allowFlight)
	{
		this.allowFlight = allowFlight;
	}

	public float getFlySpeed()
	{
		return flySpeed;
	}

	public void setFlySpeed(float flySpeed)
	{
		this.flySpeed = flySpeed;
	}

	public boolean isHealthScaled()
	{
		return isHealthScaled;
	}

	public void setHealthScaled(boolean isHealthScaled)
	{
		this.isHealthScaled = isHealthScaled;
	}

	public double getHealthScale()
	{
		return healthScale;
	}

	public void setHealthScale(double healthScale)
	{
		this.healthScale = healthScale;
	}

	public double getHealth()
	{
		return health;
	}

	public void setHealth(double health)
	{
		this.health = health;
	}

	public float getExhaustion()
	{
		return exhaustion;
	}

	public void setExhaustion(float exhaustion)
	{
		this.exhaustion = exhaustion;
	}

	public int getStarvationRate()
	{
		return starvationRate;
	}

	public void setStarvationRate(int starvationRate)
	{
		this.starvationRate = starvationRate;
	}

	public int getFoodLevel()
	{
		return foodLevel;
	}

	public void setFoodLevel(int foodLevel)
	{
		this.foodLevel = foodLevel;
	}

	public Location getRespawnLocation()
	{
		return respawnLocation;
	}

	public void setRespawnLocation(Location respawnLocation)
	{
		this.respawnLocation = respawnLocation;
	}

	public float getWalkSpeed()
	{
		return walkSpeed;
	}

	public void setWalkSpeed(float walkSpeed)
	{
		this.walkSpeed = walkSpeed;
	}

	public int getFireTicks()
	{
		return fireTicks;
	}

	public void setFireTicks(int fireTicks)
	{
		this.fireTicks = fireTicks;
	}

	public float getFallDistance()
	{
		return fallDistance;
	}

	public void setFallDistance(float fallDistance)
	{
		this.fallDistance = fallDistance;
	}

	public boolean isGliding()
	{
		return isGliding;
	}

	public void setGliding(boolean isGliding)
	{
		this.isGliding = isGliding;
	}

	public boolean isGlowing()
	{
		return isGlowing;
	}

	public void setGlowing(boolean isGlowing)
	{
		this.isGlowing = isGlowing;
	}

	public int getFreezeTicks()
	{
		return freezeTicks;
	}

	public void setFreezeTicks(int freezeTicks)
	{
		this.freezeTicks = freezeTicks;
	}

	public int getMaxNoDamageTicks()
	{
		return maxNoDamageTicks;
	}

	public void setMaxNoDamageTicks(int maxNoDamageTicks)
	{
		this.maxNoDamageTicks = maxNoDamageTicks;
	}

	public int getNoDamageTicks()
	{
		return noDamageTicks;
	}

	public void setNoDamageTicks(int noDamageTicks)
	{
		this.noDamageTicks = noDamageTicks;
	}

	public Vector getVelocity()
	{
		return velocity;
	}

	public void setVelocity(Vector velocity)
	{
		this.velocity = velocity;
	}

	public int getMaxAir()
	{
		return maxAir;
	}

	public void setMaxAir(int maxAir)
	{
		this.maxAir = maxAir;
	}

	public int getRemainingAir()
	{
		return remainingAir;
	}

	public void setRemainingAir(int remainingAir)
	{
		this.remainingAir = remainingAir;
	}

	public Collection<PotionEffect> getPotionEffects()
	{
		return potionEffects;
	}

	public void setPotionEffects(Collection<PotionEffect> potionEffects)
	{
		this.potionEffects = potionEffects;
	}

	public Map<String, Pair<Double, Collection<AttributeModifier>>> getAttributes()
	{
		return attributes;
	}

	public void setAttributes(Map<String, Pair<Double, Collection<AttributeModifier>>> attributes)
	{
		this.attributes = attributes;
	}

	public void setParent(PlayerData parent)
	{
		this.parent = parent;
	}
	
	public PlayerData getParent()
	{
		return parent;
	}
	
	public static final String NPC_DEAD = "npc_dead";
	public static final String GAMEMODE = "gamemode";
	public static final String LOCATION = "location";
	public static final String EXP_TOTAL = "exp_total";
	public static final String ALLOW_FLIGHT = "allow_flight";
	public static final String FLY_SPEED = "fly_speed";
	public static final String IS_HEALTH_SCALED = "is_health_scaled";
	public static final String HEALTH_SCALE = "health_scale";
	public static final String HEALTH = "health";
	public static final String EXHAUSTION = "exhaustion";
	public static final String STARVATION_RATE = "starvation_rate";
	public static final String FOOD_LEVEL = "food_level";
	public static final String LOCALE = "locale";
	public static final String RESPAWN_LOCATION = "respawn_location";
	public static final String WALK_SPEED = "walk_speed";
	public static final String FIRE_TICKS = "fire_ticks";
	public static final String FALL_DISTANCE = "fall_distance";
	public static final String IS_GLIDING = "is_gliding";
	public static final String IS_GLOWING = "is_glowing";
	public static final String FREEZE_TICKS = "freeze_ticks";
	public static final String MAX_NO_DAMAGE_TICKS = "max_no_damage_ticks";
	public static final String NO_DAMAGE_TICKS = "no_damage_ticks";
	public static final String IS_SWIMMING = "is_swimming";
	public static final String VELOCITY = "velocity";
	public static final String HAS_VISUAL_FIRE = "has_visual_fire";
	public static final String MAX_AIR = "max_air";
	public static final String REMAINING_AIR = "remaining_air";
	public static final String POTION_EFFECTS = "potion_effects";
	public static final String ATTRIBUTES = "attributes";
	
	@Override
	public JsonObject serialise() throws IllegalStateException
	{
		JsonObject obj = new JsonObject();
		
		obj.addProperty(GAMEMODE,gamemode.toString());
		obj.add(LOCATION,Serialise.location(location));
		obj.addProperty(EXP_TOTAL,expTotal);
		obj.addProperty(ALLOW_FLIGHT,allowFlight);
		obj.addProperty(FLY_SPEED,flySpeed);
		obj.addProperty(IS_HEALTH_SCALED,isHealthScaled);
		obj.addProperty(HEALTH_SCALE,healthScale);
		obj.addProperty(HEALTH,health);
		obj.addProperty(EXHAUSTION,exhaustion);
		obj.addProperty(STARVATION_RATE,starvationRate);
		obj.addProperty(FOOD_LEVEL,foodLevel);
		
		if(respawnLocation != null)
		{
			obj.add(RESPAWN_LOCATION,Serialise.location(respawnLocation));
		}
		
		obj.addProperty(WALK_SPEED,walkSpeed);
		obj.addProperty(FIRE_TICKS,fireTicks);
		obj.addProperty(FALL_DISTANCE,fallDistance);
		obj.addProperty(IS_GLIDING,isGliding);
		obj.addProperty(IS_GLOWING,isGlowing);
		obj.addProperty(FREEZE_TICKS,freezeTicks);
		obj.addProperty(MAX_NO_DAMAGE_TICKS,maxNoDamageTicks);
		obj.addProperty(NO_DAMAGE_TICKS,noDamageTicks);
		obj.add(VELOCITY,Serialise.vector(velocity));
		obj.addProperty(MAX_AIR,maxAir);
		obj.addProperty(REMAINING_AIR,remainingAir);
		obj.add(POTION_EFFECTS,Serialise.potionEffects(potionEffects));
		
		obj.add(ATTRIBUTES,Serialise.attributes(attributes));
		
		return obj;
	}

	@Override
	public void deserialise(JsonObject obj) throws IllegalStateException
	{
		gamemode = Deserialise.assertAndGetEnum(GAMEMODE,GameMode.class,obj);
		location = Deserialise.location(Deserialise.assertAndGetProperty(LOCATION,Deserialise.Type.JSON_OBJECT,obj).getAsJsonObject());
		expTotal = Deserialise.assertAndGetProperty(EXP_TOTAL,Deserialise.Type.NUMBER,obj).getAsInt();
		allowFlight = Deserialise.assertAndGetProperty(ALLOW_FLIGHT,Deserialise.Type.BOOLEAN,obj).getAsBoolean();
		flySpeed = Deserialise.assertAndGetProperty(FLY_SPEED,Deserialise.Type.NUMBER,obj).getAsFloat();
		isHealthScaled = Deserialise.assertAndGetProperty(IS_HEALTH_SCALED,Deserialise.Type.BOOLEAN,obj).getAsBoolean();
		healthScale = Deserialise.assertAndGetProperty(HEALTH_SCALE,Deserialise.Type.NUMBER,obj).getAsDouble();
		health = Deserialise.assertAndGetProperty(HEALTH,Deserialise.Type.NUMBER,obj).getAsDouble();
		exhaustion = Deserialise.assertAndGetProperty(EXHAUSTION,Deserialise.Type.NUMBER,obj).getAsFloat();
		starvationRate = Deserialise.assertAndGetProperty(STARVATION_RATE,Deserialise.Type.NUMBER,obj).getAsInt();
		foodLevel = Deserialise.assertAndGetProperty(FOOD_LEVEL,Deserialise.Type.NUMBER,obj).getAsInt();
		
		if(obj.has(RESPAWN_LOCATION))
		{
			respawnLocation =  Deserialise.location(Deserialise.assertAndGetProperty(RESPAWN_LOCATION,Deserialise.Type.JSON_OBJECT,obj).getAsJsonObject());
		}
		
		walkSpeed = Deserialise.assertAndGetProperty(WALK_SPEED,Deserialise.Type.NUMBER,obj).getAsFloat();
		fireTicks = Deserialise.assertAndGetProperty(FIRE_TICKS,Deserialise.Type.NUMBER,obj).getAsInt();
		fallDistance = Deserialise.assertAndGetProperty(FALL_DISTANCE,Deserialise.Type.NUMBER,obj).getAsFloat();
		isGliding = Deserialise.assertAndGetProperty(IS_GLIDING,Deserialise.Type.BOOLEAN,obj).getAsBoolean();
		isGlowing = Deserialise.assertAndGetProperty(IS_GLOWING,Deserialise.Type.BOOLEAN,obj).getAsBoolean();
		freezeTicks = Deserialise.assertAndGetProperty(FREEZE_TICKS,Deserialise.Type.NUMBER,obj).getAsInt();
		maxNoDamageTicks = Deserialise.assertAndGetProperty(MAX_NO_DAMAGE_TICKS,Deserialise.Type.NUMBER,obj).getAsInt();
		noDamageTicks = Deserialise.assertAndGetProperty(NO_DAMAGE_TICKS,Deserialise.Type.NUMBER,obj).getAsInt();
		velocity = Deserialise.vector(Deserialise.assertAndGetProperty(VELOCITY,Deserialise.Type.JSON_OBJECT,obj).getAsJsonObject());
		maxAir = Deserialise.assertAndGetProperty(MAX_AIR,Deserialise.Type.NUMBER,obj).getAsInt();
		remainingAir = Deserialise.assertAndGetProperty(REMAINING_AIR,Deserialise.Type.NUMBER,obj).getAsInt();
		potionEffects = Deserialise.potionEffects(Deserialise.assertAndGetProperty(POTION_EFFECTS,Deserialise.Type.JSON_ARRAY,obj).getAsJsonArray());
		
		attributes = Deserialise.attributes(Deserialise.assertAndGetProperty(ATTRIBUTES,Deserialise.Type.JSON_ARRAY,obj).getAsJsonArray());
	}
}