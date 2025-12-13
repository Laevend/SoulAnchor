package coffee.laeven.soulanchor.death;

import com.google.gson.JsonObject;

import coffee.laeven.soulanchor.utils.DialogBuilder;
import coffee.laeven.soulanchor.utils.json.PersistJson;

public abstract class DeathRecord implements PersistJson
{
	protected boolean playerDeathRecord;
	
	public DeathRecord() {}
	
	public DeathRecord(JsonObject obj)
	{
		deserialise(obj);
	}
	
	public abstract void clear();
	
	public abstract DialogBuilder getDialog();
	
	public PlayerDeathRecord getAsPlayerDeathRecord()
	{
		return (PlayerDeathRecord) this;
	}
	
	public EnvDeathRecord getAsEnvDeathRecord()
	{
		return (EnvDeathRecord) this;
	}
}
