package coffee.laeven.soulanchor.death;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ThrowableProjectile;
import org.bukkit.inventory.ItemStack;

import com.google.gson.JsonObject;

import coffee.laeven.soulanchor.utils.DialogBuilder;
import coffee.laeven.soulanchor.utils.ItemUtils;
import coffee.laeven.soulanchor.utils.Logg;
import coffee.laeven.soulanchor.utils.tools.Deserialise;
import io.papermc.paper.registry.data.dialog.DialogBase.DialogAfterAction;

public class PlayerDeathRecord extends DeathRecord
{
	private String killerName = null;
	private UUID killerUUID = null;
	private ItemStack weapon = null;
	private ItemStack secondaryWeapon = null;
	private EntityType secondaryEntity = null;
	
	public PlayerDeathRecord(UUID killer)
	{
		killerUUID = killer;
		killerName = Bukkit.getPlayer(killerUUID).getName();
		this.playerDeathRecord = true;
	}
	
	public PlayerDeathRecord(JsonObject obj)
	{
		deserialise(obj);
	}
	
	public UUID getKillerUUID()
	{
		return killerUUID;
	}
	
	public void setKillerUUID(UUID killerUUID)
	{
		this.killerUUID = killerUUID;
	}

	public String getKillerName()
	{
		return killerName;
	}
	
	public void setKillerName(String killerName)
	{
		this.killerName = killerName;
	}

	public ItemStack getWeapon()
	{
		return weapon;
	}

	public void setWeapon(ItemStack weapon)
	{
		this.weapon = weapon;
	}
	
	public boolean hasWeapon()
	{
		return !ItemUtils.isNullOrAir(weapon);
	}

	public ItemStack getSecondaryWeapon()
	{
		return secondaryWeapon;
	}

	public void setSecondaryWeapon(ItemStack secondaryWeapon)
	{
		this.secondaryWeapon = secondaryWeapon;
	}
	
	public boolean hasSecondaryWeapon()
	{
		return !ItemUtils.isNullOrAir(secondaryWeapon);
	}
	
	public EntityType getSecondaryEntity()
	{
		return secondaryEntity;
	}

	public void setSecondaryEntity(EntityType secondaryEntity)
	{
		this.secondaryEntity = secondaryEntity;
	}
	
	public boolean hasSecondaryEntity()
	{
		return secondaryEntity != null;
	}
	
	public void setSecondaryCause(Entity e)
	{
		if(e instanceof ThrowableProjectile throwable)
		{
			secondaryWeapon = throwable.getItem();
		}
		else
		{
			secondaryEntity = e.getType();
		}
	}

	public void clear()
	{
		weapon = null;
		secondaryWeapon = null;
		secondaryEntity = null;
	}
	
	public DialogBuilder getDialog(	)
	{
		DialogBuilder builder = DialogBuilder.create("Select Respawn Point")
				.canCloseWithEscape(true)
				.afterAction(DialogAfterAction.NONE);
		
		Logg.debug("Weapon? " + hasWeapon() + " secondary weapon? " + hasSecondaryWeapon() + " secondary entity? " + hasSecondaryEntity());
		
		if(hasWeapon() && hasSecondaryWeapon())
		{
			builder.addItemBody(weapon,"You were killed by " + killerName + " using " + ItemUtils.getName(weapon) + ".",true,true,16,16);
			builder.addItemBody(secondaryWeapon,"With " + ItemUtils.getName(secondaryWeapon) + ".",true,true,16,16);
		}
		else if(hasWeapon() && !hasSecondaryEntity())
		{
			builder.addItemBody(weapon,"You were killed by " + killerName + " using " + ItemUtils.getName(weapon) + ".",true,true,16,16);
		}
		else if(hasSecondaryEntity())
		{
			builder.addItemBody(new ItemStack(Material.SKELETON_SKULL),"You were killed by " + killerName + " via " + secondaryEntity.toString().toLowerCase().replaceAll("_"," ") + ".",true,true,16,16);
		}
		else
		{
			builder.addPlainMessageBody("You were killed by " + killerName + " using their fists.",200);
		}
			
		builder.addPlainMessageBody("Select a bed or anchor to respawn at.",200);
		return builder;
	}

	public static final String IS_PLAYER_DEATH_RECORD = "is_player_death_record";
	public static final String PLAYER_UUID = "uuid";
	public static final String NAME = "name";
	public static final String WEAPON = "weapon";
	public static final String SECONDARY_WEAPON = "secondary_weapon";
	public static final String SECONDARY_ENTITY = "secondary_entity";

	@Override
	public JsonObject serialise() throws IllegalStateException
	{
		JsonObject obj = new JsonObject();
		
		obj.addProperty(IS_PLAYER_DEATH_RECORD,playerDeathRecord);
		obj.addProperty(PLAYER_UUID,killerUUID.toString());
		obj.addProperty(NAME,killerName);
		if(weapon != null) { obj.addProperty(WEAPON,ItemUtils.toBase64(weapon)); }
		if(secondaryWeapon != null) { obj.addProperty(SECONDARY_WEAPON,ItemUtils.toBase64(secondaryWeapon)); }
		if(secondaryEntity != null) { obj.addProperty(SECONDARY_ENTITY,secondaryEntity.toString()); }
		return obj;
	}

	@Override
	public void deserialise(JsonObject obj) throws IllegalStateException
	{
		playerDeathRecord = true;
		killerUUID = Deserialise.uuid(Deserialise.assertAndGetProperty(PLAYER_UUID,Deserialise.Type.STRING,obj));
		killerName = Deserialise.assertAndGetProperty(NAME,Deserialise.Type.STRING,obj).getAsString();
		
		String lastKillerWeaponEncoded = Deserialise.assertAndGetStringIfHas(WEAPON,obj,null);
		
		if(lastKillerWeaponEncoded != null)
		{
			weapon = ItemUtils.fromBase64(lastKillerWeaponEncoded);
		}
		
		String lastKillerSecondaryWeaponEncoded = Deserialise.assertAndGetStringIfHas(SECONDARY_WEAPON,obj,null);
		
		if(lastKillerSecondaryWeaponEncoded != null)
		{
			secondaryWeapon = ItemUtils.fromBase64(lastKillerSecondaryWeaponEncoded);
		}
		
		secondaryEntity = Deserialise.assertAndGetEnumIfHas(SECONDARY_ENTITY,EntityType.class,obj,null);
	}
}
