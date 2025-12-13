package coffee.laeven.soulanchor.commands;

import java.net.MalformedURLException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Player;
import org.bukkit.entity.Pose;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MainHand;
import org.bukkit.profile.PlayerTextures;
import org.bukkit.profile.PlayerTextures.SkinModel;

import com.destroystokyo.paper.SkinParts;
import com.destroystokyo.paper.profile.PlayerProfile;

import coffee.laeven.soulanchor.utils.DelayUtils;
import coffee.laeven.soulanchor.utils.PrintUtils;
import coffee.laeven.soulanchor.utils.structs.TabTree;
import coffee.laeven.soulanchor.utils.structs.TabTree.Node;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import net.kyori.adventure.text.Component;

public class NPCCommand extends BaseCommand
{
	private static final String SPAWN = "spawn";
	
	private static final String UUID_ = "uuid";
	private static final String TEXTURE = "texture";

	
	public void onCommand(CommandSender sender,String[] args)
	{
		if(args.length < 4)
		{
			PrintUtils.error(sender,"Not enough arguments!");
			return;
		}
		
		if(!assertArgument(args[0],SPAWN))
		{
			PrintUtils.error(sender,"Bad arguments!");
			return;
		}
		
		switch(args[0])
		{
			case SPAWN:
			{
				if(!assertArgument(args[1],UUID_,TEXTURE))
				{
					PrintUtils.error(sender,"Bad arguments!");
					return;
				}
				
				switch(args[1])
				{
					case UUID_ -> spawnWithUUID(sender,args[2],args[3]);
					case TEXTURE -> spawnWithTexture(sender,args[2],args[3]);
				}
			}
		}
	}
	
	private void spawnWithUUID(CommandSender sender,String uuid,String name)
	{
		Player p = (Player) sender;
		
		for(int i = 0; i < 10; i++)
		{
			for(int j = 0; j < 10; j++)
			{
				spawnWithUUID2(sender,uuid,name,p.getLocation().clone().add(i,0,j));
			}
		}
	}
	
	private void spawnWithUUID2(CommandSender sender,String uuid,String name,Location loc)
	{
		Player p = (Player) sender;
		PlayerProfile pp = Bukkit.createProfile(UUID.fromString(uuid));
		
		Mannequin npc = (Mannequin) p.getWorld().spawnEntity(loc,EntityType.MANNEQUIN);
		npc.setMainHand(MainHand.RIGHT);
		npc.setProfile(ResolvableProfile.resolvableProfile(pp));
		npc.setSkinParts(SkinParts.allParts());
		npc.setDescription(null);
		npc.customName(Component.text(name));
		npc.setCustomNameVisible(true);
		
		npc.getEquipment().setBoots(new ItemStack(Material.NETHERITE_BOOTS));
		npc.getEquipment().setChestplate(new ItemStack(Material.NETHERITE_CHESTPLATE));
		npc.getEquipment().setLeggings(new ItemStack(Material.NETHERITE_LEGGINGS));
		npc.getEquipment().setHelmet(new ItemStack(Material.NETHERITE_HELMET));
		npc.getEquipment().setItemInMainHand(new ItemStack(Material.NETHERITE_SWORD));
		npc.getEquipment().setItemInOffHand(new ItemStack(Material.SHIELD));
		
		DelayUtils.executeDelayedTask(() ->
		{
			npc.setPose(Pose.SWIMMING,true);
		},100);
		
		DelayUtils.executeDelayedTask(() ->
		{
			npc.setPose(Pose.FALL_FLYING,true);
		},200);
		
		DelayUtils.executeDelayedTask(() ->
		{
			npc.setPose(Pose.SNEAKING,true);
		},300);
		
		DelayUtils.executeDelayedTask(() ->
		{
			npc.setPose(Pose.SLEEPING,true);
		},400);
		
		DelayUtils.executeDelayedTask(() ->
		{
			npc.setPose(Pose.STANDING,true);
		},600);
	}
	
	private void spawnWithTexture(CommandSender sender,String texture,String name)
	{
		Player p = (Player) sender;
		PlayerProfile pp = Bukkit.createProfile("Notch");
		PlayerTextures tex = pp.getTextures();
		
		try
		{
			tex.setSkin(URI.create("http://textures.minecraft.net/texture/" + texture).toURL(),SkinModel.SLIM);
			pp.setTextures(tex);
		} catch (MalformedURLException e1)
		{
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		
		Mannequin npc = (Mannequin) p.getWorld().spawnEntity(p.getLocation(),EntityType.MANNEQUIN);
		npc.setMainHand(MainHand.RIGHT);
		npc.setProfile(ResolvableProfile.resolvableProfile(pp));
		npc.setSkinParts(SkinParts.allParts());
		npc.setDescription(null);
		npc.customName(Component.text(name));
		npc.setCustomNameVisible(true);
		
		DelayUtils.executeDelayedTask(() ->
		{
			npc.setPose(Pose.SWIMMING,true);
		},100);
		
		DelayUtils.executeDelayedTask(() ->
		{
			npc.setPose(Pose.FALL_FLYING,true);
		},200);
		
		DelayUtils.executeDelayedTask(() ->
		{
			npc.setPose(Pose.SNEAKING,true);
		},300);
		
		DelayUtils.executeDelayedTask(() ->
		{
			npc.setPose(Pose.SLEEPING,true);
		},400);
		
		DelayUtils.executeDelayedTask(() ->
		{
			npc.setPose(Pose.STANDING,true);
		},600);
	}
	
	private static TabTree tree = new TabTree();
	
	public NPCCommand()
	{
		tree.getRoot().addBranch(SPAWN).addBranch(UUID_).addBranch("<uuid>");
		tree.getRoot().branches.get(SPAWN).addBranch(TEXTURE).addBranch("<texture>");
	}
	
	@Override
	public List<String> onTab(CommandSender sender,String[] args)
	{
		Node nextNode = tree.getRoot();
		if(args == null || args.length == 1) { return new ArrayList<>(nextNode.branches.keySet()); }
		return Collections.emptyList();
	}
}
