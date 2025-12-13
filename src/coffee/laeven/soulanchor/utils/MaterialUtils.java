package coffee.laeven.soulanchor.utils;

import org.bukkit.Material;

public class MaterialUtils
{
	/**
	 * Returns the name of a material given the material enumerator
	 * @param mat The material
	 * @return The material name
	 */
	public static String getNameFromMaterial(Material mat)
	{
		StringBuilder sb = new StringBuilder();
		
		// Get raw material name represented by its enumerator
		String materialName = mat.toString().toLowerCase();
		String[] materialNameParts = materialName.split("_");
		
		// For each word in the material name
		for(String material : materialNameParts)
		{
			// Make the first letter of the word capital
			String capital = String.valueOf(material.charAt(0)).toUpperCase();
			String headlessWord = material.substring(1,material.length());
			
			// Append it to the material name
			sb.append(capital + headlessWord + " ");
		}
		
		// Return the complete material string but remove the last character because it's a space
		return sb.toString().substring(0,sb.toString().length() - 1);
	}
}
