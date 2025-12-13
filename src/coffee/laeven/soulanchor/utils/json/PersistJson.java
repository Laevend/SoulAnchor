package coffee.laeven.soulanchor.utils.json;

import com.google.gson.JsonObject;

public interface PersistJson
{
	public JsonObject serialise() throws IllegalStateException;
	
	public void deserialise(JsonObject obj) throws IllegalStateException;
}
