package coffee.laeven.soulanchor.death;

import org.bukkit.Material;
import org.bukkit.damage.DamageType;
import org.bukkit.inventory.ItemStack;

import com.google.gson.JsonObject;

import coffee.laeven.soulanchor.utils.DialogBuilder;
import coffee.laeven.soulanchor.utils.tools.Deserialise;
import io.papermc.paper.registry.data.dialog.DialogBase.DialogAfterAction;

public class EnvDeathRecord extends DeathRecord
{
	private String damageType = null;
	
	public EnvDeathRecord(DamageType damageType)
	{
		this.damageType = damageType.getKey().getKey();
		this.playerDeathRecord = false;
	}
	
	public EnvDeathRecord(JsonObject obj)
	{
		deserialise(obj);
	}

	public String getDamageType()
	{
		return damageType;
	}

	public void clear()
	{
		this.damageType = null;
	}
	
	public DialogBuilder getDialog()
	{
		DialogBuilder builder = DialogBuilder.create("Select Respawn Point")
				.canCloseWithEscape(true)
				.afterAction(DialogAfterAction.NONE)
				.addItemBody(getItemForDamageType(),"You were killed by the environment via " + damageType + ".",true,true,16,16)
				.addPlainMessageBody("Select a bed or anchor to respawn at.",200);
		return builder;
	}
	
	public ItemStack getItemForDamageType()
	{
		ItemStack stack = null;
		
		switch(damageType)
		{
			case "cactus" -> stack = new ItemStack(Material.CACTUS);
			case "campfire" -> stack = new ItemStack(Material.CAMPFIRE);
			case "cramming" -> stack = new ItemStack(Material.COW_SPAWN_EGG);
			case "dragon_breath" -> stack = new ItemStack(Material.DRAGON_HEAD);
			case "drown" -> stack = new ItemStack(Material.WATER_BUCKET);
			case "ender_pearl" -> stack = new ItemStack(Material.ENDER_PEARL);
			case "explosion" -> stack = new ItemStack(Material.TNT);
			case "fall" -> stack = new ItemStack(Material.CHAINMAIL_BOOTS);
			case "falling_anvil" -> stack = new ItemStack(Material.ANVIL);
			case "falling_block" -> stack = new ItemStack(Material.SAND);
			case "falling_stalactite" -> stack = new ItemStack(Material.POINTED_DRIPSTONE);
			case "fireball" -> stack = new ItemStack(Material.FIRE_CHARGE);
			case "fireworks" -> stack = new ItemStack(Material.FIREWORK_ROCKET);
			case "fly_into_wall" -> stack = new ItemStack(Material.ELYTRA);
			case "freeze" -> stack = new ItemStack(Material.POWDER_SNOW_BUCKET);
			case "hot_floor" -> stack = new ItemStack(Material.MAGMA_BLOCK);
			case "in_fire" -> stack = new ItemStack(Material.FLINT_AND_STEEL);
			case "in_wall" -> stack = new ItemStack(Material.STONE);
			case "indirect_magic" -> stack = new ItemStack(Material.EVOKER_SPAWN_EGG);
			case "lava" -> stack = new ItemStack(Material.LAVA_BUCKET);
			case "lightning_bolt" -> stack = new ItemStack(Material.LIGHTNING_ROD);
			case "mace_smash" -> stack = new ItemStack(Material.MACE);
			case "magic" -> stack = new ItemStack(Material.EVOKER_SPAWN_EGG);
			case "mob_attack" -> stack = new ItemStack(Material.PUFFERFISH);
			case "mob_attack_no_aggro" -> stack = new ItemStack(Material.GOAT_SPAWN_EGG);
			case "mob_projectile" -> stack = new ItemStack(Material.SHULKER_BOX);
			case "on_fire" -> stack = new ItemStack(Material.FLINT_AND_STEEL);
			case "out_of_world" -> stack = new ItemStack(Material.STRUCTURE_VOID);
			case "outside_border" -> stack = new ItemStack(Material.BARRIER);
			case "sonic_boom" -> stack = new ItemStack(Material.WARDEN_SPAWN_EGG);
			case "spit" -> stack = new ItemStack(Material.LLAMA_SPAWN_EGG);
			case "stalagmite" -> stack = new ItemStack(Material.POINTED_DRIPSTONE);
			case "starve" -> stack = new ItemStack(Material.CHICKEN);
			case "sting" -> stack = new ItemStack(Material.BEE_NEST);
			case "sweet_berry_bush" -> stack = new ItemStack(Material.SWEET_BERRIES);
			case "thorns" -> stack = new ItemStack(Material.DIAMOND_CHESTPLATE);
			case "thrown" -> stack = new ItemStack(Material.SNOWBALL);
			case "trident" -> stack = new ItemStack(Material.TRIDENT);
			case "unattributed_fireball" -> stack = new ItemStack(Material.FIRE_CHARGE);
			case "wind_charge" -> stack = new ItemStack(Material.WIND_CHARGE);
			case "wither" -> stack = new ItemStack(Material.WITHER_SPAWN_EGG);
			case "wither_skull" -> stack = new ItemStack(Material.WITHER_SKELETON_SKULL);
			default -> stack = new ItemStack(Material.STRUCTURE_BLOCK);
		}
		
		return stack;
	}

	public static final String IS_PLAYER_DEATH_RECORD = "is_player_death_record";
	public static final String DAMAGE_TYPE = "damage_type";

	@Override
	public JsonObject serialise() throws IllegalStateException
	{
		JsonObject obj = new JsonObject();
		
		obj.addProperty(IS_PLAYER_DEATH_RECORD,playerDeathRecord);
		obj.addProperty(DAMAGE_TYPE,damageType);
		return obj;
	}

	@Override
	public void deserialise(JsonObject obj) throws IllegalStateException
	{
		playerDeathRecord = false;
		damageType = Deserialise.assertAndGetProperty(DAMAGE_TYPE,Deserialise.Type.STRING,obj).getAsString();
	}
}
