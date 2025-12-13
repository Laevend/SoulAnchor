package coffee.laeven.soulanchor.utils.structs;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;

import coffee.laeven.soulanchor.utils.Logg;

/**
 * Utility class to split block data up and manipulate it cheaply and easily
 * @author Laeven
 */
public class SplitBlockData
{
	private String[][] dataArr = null;
	private Material mat = null;
	
	public static SplitBlockData unpack(BlockData data)
	{
		return new SplitBlockData(data);
	}
	
	public static SplitBlockData unpack(Material mat)
	{
		return new SplitBlockData(mat);
	}
	
	private SplitBlockData(BlockData bData)
	{
		unpack1(bData);
	}
	
	private SplitBlockData(Material mat)
	{
		unpack1(mat);
	}
	
	/**
	 * Unpacks block data into a 2D array
	 * @param bData BlockData to unpack
	 */
	private void unpack1(BlockData bData)
	{
		unpack1(bData.getMaterial());
		
		String blockData = bData.getAsString();
		
		// Removes the material name and the '[' and ']' at either end of the block data string
		blockData = blockData.substring(blockData.indexOf('[') + 1,blockData.length());
		
		// Split data into entries of a key=value
		String[] entries = blockData.split(",");
		
		// Populate array
		for(String entry : entries)
		{
			// Split into key and value pairs
			String[] parts = entry.split("=");
			
			SearchAndInsert:
			for(int i = 0; i < dataArr.length; i++)
			{
				if(parts[0].equals(dataArr[i][0]))
				{
					Logg.verb("Overwriting data value [" + dataArr[i][1] + "] from '" + dataArr[i][0] + "' -> '" + parts[1] + "'",Logg.VerbGroup.SPLIT_BLOCK_DATA);
					dataArr[i][1] = parts[1];
					break SearchAndInsert;
				}
			}
		}
	}
	
	/**
	 * Unpacks block data into a 2D array
	 * @param mat Material to unpack block data from
	 */
	private void unpack1(Material mat)
	{
		if(!mat.isBlock()) { throw new IllegalStateException("Material is not a block type! '" + mat.toString() + "'"); }
		
		String blockData = Bukkit.createBlockData(mat).getAsString(false);
		int sqrBrcktIndex = blockData.indexOf('[');
		
		this.mat = mat;
		
		if(sqrBrcktIndex == -1) { throw new IllegalStateException("Block data cannot be unpacked from a block that has no block data! '" + mat.toString() + "'"); }
		
		// Removes the material name and the '[' and ']' at either end of the block data string
		blockData = blockData.substring(sqrBrcktIndex + 1,blockData.length());
		
		// Split data into entries of a key=value
		String[] entries = blockData.split(",");
		
		dataArr = new String[entries.length][2];
		
		int i = 0;		
		for(String entry : entries)
		{
			// Split into key and value pairs
			String[] parts = entry.split("=");
			dataArr[i][0] = parts[0];
			dataArr[i][1] = parts[1];
			
			Logg.verb("Unpacking data for '" + mat.toString() + "' -> " + parts[0] + "=" + parts[1],Logg.VerbGroup.SPLIT_BLOCK_DATA);
			
			i++;
		}
	}
	
	/**
	 * Packs the block data up into a block data instance
	 * @return BlockData
	 */
	public BlockData pack()
	{
		return Bukkit.createBlockData(pack1());
	}
	
	/**
	 * Packs the block data up into a string
	 * @return BlockData string
	 */
	private String pack1()
	{
		StringBuilder sb = new StringBuilder();
				
		sb.append("minecraft:" + mat.toString().toLowerCase() + "[");
		
		for(int i = 0; i < dataArr.length; i++)
		{
			sb.append(dataArr[i][0] + "=" + dataArr[i][1]);
		}
		
		sb.append("]");
		
		return sb.toString();
	}
	
	public boolean containsKey(String key)
	{
		for(int i = 0; i < dataArr.length; i++)
		{
			if(key.equals(dataArr[i][0])) { return true; }
		}
		
		return false;
	}
	
	public boolean containsValue(String value)
	{
		for(int i = 0; i < dataArr.length; i++)
		{
			if(value.equals(dataArr[i][1])) { return true; }
		}
		
		return false;
	}
	
	public String get(String key)
	{
		for(int i = 0; i < dataArr.length; i++)
		{
			Logg.debug("Key Matching " + key + " -> " + dataArr[i][0]);
			if(key.equals(dataArr[i][0])) { return dataArr[i][1]; }
		}
		
		Logg.warn("Block data key '" + key + "' not found!");
		return null;
	}
	
	public void set(String key,String value)
	{
		for(int i = 0; i < dataArr.length; i++)
		{
			if(key.equals(dataArr[i][0])) { dataArr[i][1] = value; return; }
		}
		
		Logg.warn("Block data key '" + key + "' not found!");
	}
	
	@Override
	public String toString()
	{
		return pack1();
	}
}
