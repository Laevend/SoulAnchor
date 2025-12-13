package coffee.laeven.soulanchor.commands;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.bukkit.command.CommandSender;

import coffee.laeven.soulanchor.SoulAnchor;
import coffee.laeven.soulanchor.config.YamlConfig;
import coffee.laeven.soulanchor.utils.Logg;
import coffee.laeven.soulanchor.utils.PrintUtils;
import coffee.laeven.soulanchor.utils.structs.TabTree;
import coffee.laeven.soulanchor.utils.structs.TabTree.Node;

public class SoulAnchorCommand extends BaseCommand
{
	private static final String TOGGLE_VERBOSE_MESSAGES = "toggle-verbose-messages";
	private static final String FORCE_RESPAWN = "force-respawn";
	private static final String RELOAD_CONFIG = "reload-config";
	
	public void onCommand(CommandSender sender,String[] args)
	{
		if(args.length < 1)
		{
			PrintUtils.error(sender,"Not enough arguments!");
			return;
		}
		
		if(!assertArgument(args[0],TOGGLE_VERBOSE_MESSAGES,RELOAD_CONFIG))
		{
			PrintUtils.error(sender,"Bad arguments!");
			return;
		}
		
		switch(args[0])
		{
			case TOGGLE_VERBOSE_MESSAGES -> toggleVerboseMessages(sender);
			case RELOAD_CONFIG -> reloadConfig(sender);
		}
	}
	
	private void toggleVerboseMessages(CommandSender sender)
	{
		Logg.setHideVerbose(Logg.isHideVerbose() ? false : true);
		
		Logg.Config.HIDE_VERBOSE.set(Logg.isHideVerbose());
		SoulAnchor.getConfigFile().saveConfig();
		
		if(Logg.isHideVerbose())
		{
			PrintUtils.info(sender,"Verbose messages are now hidden.");
			return;
		}
		
		PrintUtils.info(sender,"Verbose messages are now shown.");
	}
	
	private void reloadConfig(CommandSender sender)
	{
		PrintUtils.info(sender,"Reloading config...");
		SoulAnchor.instance().reloadConfig();
		
		if(((YamlConfig) SoulAnchor.getConfigFile()).isLoaded())
		{
			PrintUtils.success(sender,"Config reloaded!");
		}
		else
		{
			PrintUtils.error(sender,"Error reloading config! Check console!");
		}
	}
	
	private static TabTree tree = new TabTree();
	
	public SoulAnchorCommand()
	{
		tree.getRoot().addBranch(TOGGLE_VERBOSE_MESSAGES);
		tree.getRoot().addBranch(RELOAD_CONFIG);
	}
	
	@Override
	public List<String> onTab(CommandSender sender,String[] args)
	{
		Node nextNode = tree.getRoot();
		if(args == null || args.length == 1) { return new ArrayList<>(nextNode.branches.keySet()); }
		return Collections.emptyList();
	}
}
