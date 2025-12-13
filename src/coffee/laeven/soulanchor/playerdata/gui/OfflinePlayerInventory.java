package coffee.laeven.soulanchor.playerdata.gui;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import coffee.laeven.soulanchor.playerdata.PlayerData;
import coffee.laeven.soulanchor.playerdata.PlayerDataCtrl;
import coffee.laeven.soulanchor.playerdata.PlayerInventory;
import coffee.laeven.soulanchor.playerdata.PlayerInventory.Slot;
import coffee.laeven.soulanchor.utils.DelayUtils;
import coffee.laeven.soulanchor.utils.ItemUtils;
import coffee.laeven.soulanchor.utils.Logg;
import coffee.laeven.soulanchor.utils.data.DataUtils;
import net.kyori.adventure.text.Component;

/**
 * I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS 
 * I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS 
 * I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS 
 * I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS 
 * I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS 
 * I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS 
 * I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS 
 * I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS 
 * I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS 
 * I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS 
 * I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS 
 * I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS 
 * I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS 
 * I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS I HATE THIS CLASS 
 */
public class OfflinePlayerInventory implements InventoryHolder, Listener
{
	private final UUID offlinePlayerUUID;
	private static ItemStack divider = new ItemStack(Material.RED_STAINED_GLASS_PANE);
	private InventoryView view;
	
	private static ItemStack helmSlot = new ItemStack(Material.BARRIER);
	private static ItemStack chestSlot = new ItemStack(Material.BARRIER);
	private static ItemStack legsSlot = new ItemStack(Material.BARRIER);
	private static ItemStack bootSlot = new ItemStack(Material.BARRIER);
	
	static
	{
		divider = ItemUtils.setName(" ",divider);
		helmSlot = ItemUtils.setName("Helm Slot",helmSlot);
		chestSlot = ItemUtils.setName("Chest Slot",chestSlot);
		legsSlot = ItemUtils.setName("Legs Slot",legsSlot);
		bootSlot = ItemUtils.setName("Boot Slot",bootSlot);
		
		// Sign the stack to prevent it being stolen
		DataUtils.set("sign",UUID.randomUUID().toString(),divider);
	}
	
	private static final Set<Integer> dividerSlots = Set.of
	(
		0,2,9,11,18,20,27,29,36,37,38,45,47
	);
	
	private static final int[] contentsSlots = 
	{
		3,4,5,6,7,8,
		12,13,14,15,16,17,
		21,22,23,24,25,26,
		30,31,32,33,34,35,
		39,40,41,42,43,44,
		48,49,50,51,52,53
	};
	
	private static final int[] armourSlots = 
	{
		1,
		10,
		19,
		28
	};
	
	private static final int offhandSlot = 46;
	
	// So that listener can initialise
	public OfflinePlayerInventory()
	{
		this.offlinePlayerUUID = UUID.randomUUID();
	}
	
	public OfflinePlayerInventory(UUID offlinePlayer)
	{
		this.offlinePlayerUUID = offlinePlayer;
	}
	
	public UUID getOfflinePlayerUUID()
	{
		return offlinePlayerUUID;
	}

	public InventoryView getView()
	{
		return view;
	}
	
	public void open(Player thief)
	{
		view = thief.openInventory(getInventory());
	}
	
	@EventHandler
	public static void onClick(InventoryDragEvent e)
	{
		 if (!(e.getInventory().getHolder(false) instanceof OfflinePlayerInventory)) { return; }
		 
		 for(int slot : e.getInventorySlots())
		 {
			 if(dividerSlots.contains(slot))
			 {
				 e.setCancelled(true);
				 return;
			 }
			 
			 for(int armourSlot : armourSlots)
			 {
				 if(armourSlot == slot)
				 {
					 e.setCancelled(true);
					 return;
				 }
			 }
		 }
	}
	
	// This dumb ass code exists because I don't have a GUI framework to work with .-.
	@EventHandler
	public static void onClick(InventoryClickEvent e)
	{
		 if (!(e.getInventory().getHolder(false) instanceof OfflinePlayerInventory)) { return; }
		 
		 if(e.getClick() != ClickType.LEFT && e.getClick() != ClickType.RIGHT && e.getClick() != ClickType.SHIFT_LEFT && e.getClick() != ClickType.SHIFT_RIGHT)
		 {
			 e.setCancelled(true);
			 return;
		 }
		 
		 if(dividerSlots.contains(e.getRawSlot()))
		 {
			 e.setCancelled(true);
			 return;
		 }
		 
		 if((e.getClick() == ClickType.SHIFT_LEFT || e.getClick() == ClickType.SHIFT_RIGHT) && e.getCurrentItem() != null && e.getClickedInventory().getType() == e.getView().getBottomInventory().getType())
		 {			 
			 if(e.getRawSlot() != armourSlots[0] && e.getView().getItem(armourSlots[0]).getType() == Material.BARRIER && Tag.ITEMS_HEAD_ARMOR.isTagged(e.getCurrentItem().getType()))
			 {
				 e.setCancelled(true);
				 e.getView().setItem(armourSlots[0],e.getCurrentItem().clone());
				 e.setCurrentItem(null);
				 return;
			 }
			 else if(e.getRawSlot() != armourSlots[1] && e.getView().getItem(armourSlots[1]).getType() == Material.BARRIER && Tag.ITEMS_CHEST_ARMOR.isTagged(e.getCurrentItem().getType()))
			 {
				 e.setCancelled(true);
				 e.getView().setItem(armourSlots[1],e.getCurrentItem().clone());
				 e.setCurrentItem(null);
				 return;
			 }
			 else if(e.getRawSlot() != armourSlots[2] && e.getView().getItem(armourSlots[2]).getType() == Material.BARRIER && Tag.ITEMS_LEG_ARMOR.isTagged(e.getCurrentItem().getType()))
			 {
				 e.setCancelled(true);
				 e.getView().setItem(armourSlots[2],e.getCurrentItem().clone());
				 e.setCurrentItem(null);
				 return;
			 }
			 else if(e.getRawSlot() != armourSlots[3] && e.getView().getItem(armourSlots[3]).getType() == Material.BARRIER && Tag.ITEMS_FOOT_ARMOR.isTagged(e.getCurrentItem().getType()))
			 {
				 e.setCancelled(true);
				 e.getView().setItem(armourSlots[3],e.getCurrentItem().clone());
				 e.setCurrentItem(null);
				 return;
			 }
		 }
		 
		 for(int armourSlot : armourSlots)
		 {
			 if(e.getRawSlot() == armourSlot)
			 {
				 if(e.getClick() == ClickType.SHIFT_LEFT || e.getClick() == ClickType.SHIFT_RIGHT)
				 {			 
					 if(e.getRawSlot() == armourSlots[0] && e.getView().getItem(armourSlots[0]).getType() != Material.BARRIER)
					 {
						 DelayUtils.executeDelayedBukkitTask(() -> e.setCurrentItem(helmSlot.clone()),1);
						 return;
					 }
					 else if(e.getRawSlot() == armourSlots[1] && e.getView().getItem(armourSlots[1]).getType() != Material.BARRIER)
					 {
						 DelayUtils.executeDelayedBukkitTask(() -> e.setCurrentItem(chestSlot.clone()),1);
						 return;
					 }
					 else if(e.getRawSlot() == armourSlots[2] && e.getView().getItem(armourSlots[2]).getType() != Material.BARRIER)
					 {
						 DelayUtils.executeDelayedBukkitTask(() -> e.setCurrentItem(legsSlot.clone()),1);
						 return;
					 }
					 else if(e.getRawSlot() == armourSlots[3] && e.getView().getItem(armourSlots[3]).getType() != Material.BARRIER)
					 {
						 DelayUtils.executeDelayedBukkitTask(() -> e.setCurrentItem(bootSlot.clone()),1);
						 return;
					 }
					 else
					 {
						 e.setCancelled(true);
					 }
				 }
				 
				 if(e.getAction() == InventoryAction.PLACE_ALL || e.getAction() == InventoryAction.PLACE_SOME || e.getAction() == InventoryAction.PLACE_ONE)
				 {
					 if(e.getRawSlot() == armourSlots[0] && e.getView().getItem(armourSlots[0]).getType() == Material.BARRIER && Tag.ITEMS_HEAD_ARMOR.isTagged(e.getCursor().getType()))
					 {
						 e.setCancelled(true);
						 e.getView().setItem(armourSlots[0],e.getCursor().clone());
						 e.getView().getPlayer().setItemOnCursor(null);
						 return;
					 }
					 else if(e.getRawSlot() == armourSlots[1] && e.getView().getItem(armourSlots[1]).getType() == Material.BARRIER && Tag.ITEMS_CHEST_ARMOR.isTagged(e.getCursor().getType()))
					 {
						 e.setCancelled(true);
						 e.getView().setItem(armourSlots[1],e.getCursor().clone());
						 e.getView().getPlayer().setItemOnCursor(null);
						 return;
					 }
					 else if(e.getRawSlot() == armourSlots[2] && e.getView().getItem(armourSlots[2]).getType() == Material.BARRIER && Tag.ITEMS_LEG_ARMOR.isTagged(e.getCursor().getType()))
					 {
						 e.setCancelled(true);
						 e.getView().setItem(armourSlots[2],e.getCursor().clone());
						 e.getView().getPlayer().setItemOnCursor(null);
						 return;
					 }
					 else if(e.getRawSlot() == armourSlots[3] && e.getView().getItem(armourSlots[3]).getType() == Material.BARRIER && Tag.ITEMS_FOOT_ARMOR.isTagged(e.getCursor().getType()))
					 {
						 e.setCancelled(true);
						 e.getView().setItem(armourSlots[3],e.getCursor().clone());
						 e.getView().getPlayer().setItemOnCursor(null);
						 return;
					 }
				 }
				 
				 if(e.getAction() == InventoryAction.PICKUP_ALL || e.getAction() == InventoryAction.PICKUP_SOME || e.getAction() == InventoryAction.PICKUP_ONE)
				 {
					 switch(e.getRawSlot())
					 {
					 	case 1 ->
					 	{
					 		if(e.getCurrentItem().getType() != Material.BARRIER)
					 		{
					 			 e.setCancelled(true);
								 e.getView().setCursor(e.getCurrentItem().clone());
								 e.setCurrentItem(helmSlot.clone());
					 		}
					 	}
					 	case 10 ->
					 	{
					 		if(e.getCurrentItem().getType() != Material.BARRIER)
					 		{
					 			 e.setCancelled(true);
								 e.getView().setCursor(e.getCurrentItem().clone());
								 e.setCurrentItem(chestSlot.clone());
					 		}
					 	}
					 	case 19 ->
					 	{
					 		if(e.getCurrentItem().getType() != Material.BARRIER)
					 		{
					 			 e.setCancelled(true);
								 e.getView().setCursor(e.getCurrentItem().clone());
								 e.setCurrentItem(legsSlot.clone());
					 		}
					 	}
					 	case 28 ->
					 	{
					 		if(e.getCurrentItem().getType() != Material.BARRIER)
					 		{
					 			 e.setCancelled(true);
								 e.getView().setCursor(e.getCurrentItem().clone());
								 e.setCurrentItem(bootSlot.clone());
					 		}
					 	}
					 }
				 }
			 }
		 }
	}
	
	@EventHandler
	public static void onClose(InventoryCloseEvent e)
	{
		Logg.debug("<1>>>");
		
	    if (!(e.getInventory().getHolder(false) instanceof OfflinePlayerInventory inv)) { return; }
	    UUID uuid = inv.getOfflinePlayerUUID();
	    
	    PlayerData pd = PlayerDataCtrl.getPlayerData(uuid);
	    PlayerInventory pInv = pd.getInventory();
	    
	    Map<Integer,ItemStack> newInv = new HashMap<>();
	    
	    for(int i = 0; i < 35; i ++)
		{
			if(ItemUtils.isNullOrAir(e.getView().getItem(contentsSlots[i]))) { continue; }
			newInv.put(i,e.getView().getItem(contentsSlots[i]));
		}
		
	    if(e.getView().getItem(armourSlots[3]).getType() != Material.BARRIER) { newInv.put(Slot.BOOT_SLOT.getSlot(),e.getView().getItem(armourSlots[3])); }
	    if(e.getView().getItem(armourSlots[2]).getType() != Material.BARRIER) { newInv.put(Slot.LEGS_SLOT.getSlot(),e.getView().getItem(armourSlots[2])); }
	    if(e.getView().getItem(armourSlots[1]).getType() != Material.BARRIER) { newInv.put(Slot.CHEST_SLOT.getSlot(),e.getView().getItem(armourSlots[1])); }
	    if(e.getView().getItem(armourSlots[0]).getType() != Material.BARRIER) { newInv.put(Slot.HELM_SLOT.getSlot(),e.getView().getItem(armourSlots[0])); }
	    
	    if(!ItemUtils.isNullOrAir(e.getView().getItem(offhandSlot))) { newInv.put(Slot.OFFHAND_SLOT.getSlot(),e.getView().getItem(offhandSlot)); }
	    
	    // Drop Item if holding one
	    if(ItemUtils.isNullOrAir(e.getView().getCursor()))
		{
	    	e.getPlayer().getWorld().dropItem(e.getPlayer().getLocation(),e.getView().getCursor().clone());
	    	e.getPlayer().setItemOnCursor(null);
		}
	    
	    Logg.debug("<2>>>");
	    
	    pInv.setInventory(newInv);
	    
	    Logg.debug("<3>>>");
	    
	    pd.getMannequin().loadArmourToMannequin();
	    pInv.loadToPlayer();
	    PlayerDataCtrl.savePlayerData(uuid,false);
	    PlayerDataCtrl.views.remove(uuid);
	}

	@Override
	public @NotNull Inventory getInventory()
	{
		PlayerData pd = PlayerDataCtrl.getPlayerData(offlinePlayerUUID);
		PlayerInventory pInv = pd.getInventory();
		
		Inventory inv = Bukkit.createInventory(this,54,Component.text(pd.getName() + "'s Inventory"));
		
		for(int i = 0; i < 35; i ++)
		{
			if(!pInv.containsItem(i)) { continue; }
			inv.setItem(contentsSlots[i],pInv.getItem(i));
		}
		
		if(pInv.containsItem(Slot.BOOT_SLOT)) { inv.setItem(armourSlots[3],pInv.getItem(Slot.BOOT_SLOT)); } else { inv.setItem(armourSlots[3],new ItemStack(Material.BARRIER)); }
		if(pInv.containsItem(Slot.LEGS_SLOT)) { inv.setItem(armourSlots[2],pInv.getItem(Slot.LEGS_SLOT)); } else { inv.setItem(armourSlots[2],new ItemStack(Material.BARRIER)); }
		if(pInv.containsItem(Slot.CHEST_SLOT)) { inv.setItem(armourSlots[1],pInv.getItem(Slot.CHEST_SLOT)); } else { inv.setItem(armourSlots[1],new ItemStack(Material.BARRIER)); }
		if(pInv.containsItem(Slot.HELM_SLOT)) { inv.setItem(armourSlots[0],pInv.getItem(Slot.HELM_SLOT)); } else { inv.setItem(armourSlots[0],new ItemStack(Material.BARRIER)); }
		
		if(pInv.containsItem(Slot.OFFHAND_SLOT)) { inv.setItem(offhandSlot,pInv.getItem(Slot.OFFHAND_SLOT)); }
		
		for(int dividerSlot : dividerSlots)
		{
			inv.setItem(dividerSlot,divider.clone());
		}
		
		return inv;
	}
}
