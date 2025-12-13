package coffee.laeven.soulanchor.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;

/**
 * A utils file dedicated to all the bullshit APIs paper has with its fetish for components
 */
public class PaperUtils
{
	/**
	 * Converts a component to a string because everything in paper is a god damn COMPONENT for some reason
	 * @param comp Component
	 * @return String
	 */
	public static synchronized String toString(Component comp)
	{
		return ((TextComponent) comp).content();
	}
}
