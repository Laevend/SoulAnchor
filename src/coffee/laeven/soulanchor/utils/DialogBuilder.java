package coffee.laeven.soulanchor.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.bukkit.inventory.ItemStack;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.DialogBase.DialogAfterAction;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.action.DialogActionCallback;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.input.SingleOptionDialogInput;
import io.papermc.paper.registry.data.dialog.input.TextDialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;

public class DialogBuilder
{
	private Component title;
	private Component externalTitle = null;
	private boolean canCloseWithEscape = true;
    private boolean pause = false;
    private DialogAfterAction afterAction = DialogAfterAction.CLOSE;
    private List<DialogBody> body = new ArrayList<>();
    private List<DialogInput> inputs = new ArrayList<>();
	
	public static DialogBuilder create(String title)
	{
		return new DialogBuilder(title);
	}
	
	public DialogBuilder(String title)
	{
		this.title = Component.text(title);
	}
	
	public DialogBuilder title(String title)
	{
		this.title = Component.text(title);
		return this;
	}
	
	public DialogBuilder externalTitle(String externalTitle)
	{
		this.externalTitle = Component.text(externalTitle);
		return this;
	}
	
	public DialogBuilder canCloseWithEscape(boolean canClose)
	{
		this.canCloseWithEscape = canClose;
		return this;
	}
	
	public DialogBuilder isPaused(boolean paused)
	{
		this.pause = paused;
		return this;
	}
	
	public DialogBuilder afterAction(DialogAfterAction action)
	{
		this.afterAction = action;
		return this;
	}
	
	public DialogBuilder addItemBody(ItemStack stack,String description,boolean showDecorations,boolean showTooltip,int width,int height)
	{
		body.add(DialogBody.item(stack,DialogBody.plainMessage(Component.text(description)),showDecorations,showTooltip,width,height));
		return this;
	}
	
	public DialogBuilder addPlainMessageBody(String message)
	{
		body.add(DialogBody.plainMessage(Component.text(message)));
		return this;
	}
	
	public DialogBuilder addPlainMessageBody(String message,int width)
	{
		body.add(DialogBody.plainMessage(Component.text(message),width));
		return this;
	}
	
	public DialogBuilder addBooleanInput(String key,String label,boolean initial,String onTrueValue,String onFalseValue)
	{
		inputs.add(DialogInput.bool(key,Component.text(label),initial,onTrueValue,onFalseValue));
		return this;
	}
	
	public DialogBuilder addNumberRangeInput(String key,String label,float start,float end,int width,String labelFormat,float initial,float step)
	{
		inputs.add(DialogInput.numberRange(key,width,Component.text(label),labelFormat,start,end,initial,step));
		return this;
	}
	
	public DialogBuilder addSingleOptionInput(String key,String label,List<SingleOptionDialogInput.OptionEntry> entries,int width,boolean labelVisible)
	{
		inputs.add(DialogInput.singleOption(key,width,entries,Component.text(label),labelVisible));
		return this;
	}
	
	public DialogBuilder addTextInput(String key,String label,int width,boolean labelVisible,String initial,int maxLength,TextDialogInput.MultilineOptions multilineOptions)
	{
		inputs.add(DialogInput.text(key,width,Component.text(label),labelVisible,initial,maxLength,multilineOptions));
		return this;
	}
	
	public TypeConfirmation typeConfirmation()
	{
		return new TypeConfirmation();
	}
	
	public TypeList typeList()
	{
		return new TypeList();
	}
	
	public TypeMultiAction typeMultiAction()
	{
		return new TypeMultiAction();
	}
	
	public TypeNotice typeNotice()
	{
		return new TypeNotice();
	}
	
	public TypeServerLinks typeServerLinks()
	{
		return new TypeServerLinks();
	}
	
	private ActionButton createActionButton(String label,int width,DialogActionCallback callback)
	{
		return ActionButton.builder(Component.text(label)).width(width).action
		(
			DialogAction.customClick
			(
				callback,
			    ClickCallback.Options.builder()
			        .uses(1) // Set the number of uses for this callback. Defaults to 1
			        .lifetime(ClickCallback.DEFAULT_LIFETIME) // Set the lifetime of the callback. Defaults to 12 hours
			        .build()
			)
		).build();
	}
	
	private ActionButton createActionButton(String label,int width,String tooltip,DialogActionCallback callback)
	{
		return ActionButton.builder(Component.text(label)).width(width).action
		(
			DialogAction.customClick
			(
				callback,
			    ClickCallback.Options.builder()
			        .uses(1) // Set the number of uses for this callback. Defaults to 1
			        .lifetime(ClickCallback.DEFAULT_LIFETIME) // Set the lifetime of the callback. Defaults to 12 hours
			        .build()
			)
		).tooltip(Component.text(tooltip)).build();
	}
	
	public class TypeConfirmation
	{
		private ActionButton yesButton = null;
		private ActionButton noButton = null;
		
		/**
		 * Create a 'yes' action button with a callback
		 * <p>
		 * (view, audience) -> 
		 * {
		 * 		// Callback logic
		 * }
		 * @param callback Callback function to run when button is clicked
		 * @return ActionButton
		 */
		public TypeConfirmation setYesAction(String label,int width,DialogActionCallback callback)
		{
			yesButton = createActionButton(label,width,callback);
			return this;
		}
		
		/**
		 * Create a 'no' action button with a callback
		 * <p>
		 * (view, audience) -> 
		 * {
		 * 		// Callback logic
		 * }
		 * @param callback Callback function to run when button is clicked
		 * @return ActionButton
		 */
		public TypeConfirmation setNoAction(String label,int width,DialogActionCallback callback)
		{
			noButton = createActionButton(label,width,callback);
			return this;
		}
		
		public Dialog build()
		{
			Objects.requireNonNull(yesButton,"YesButton cannot be null!");
			Objects.requireNonNull(noButton,"NoButton cannot be null!");
			
			return Dialog.create(builder -> 
			{
				builder.empty()
				.base(DialogBase.create(title,externalTitle,canCloseWithEscape,pause,afterAction,body,inputs))
				.type(DialogType.confirmation(yesButton,noButton));
			});
		}
	}
	
	public class TypeList
	{
		// Not implemented
	}
	
	public class TypeMultiAction
	{
		private List<ActionButton> actionButtons = new ArrayList<>();
		private ActionButton exitButton = null;
		private int columns = 1;
		
		/**
		 * Create an action button with a callback
		 * <p>
		 * (view, audience) -> 
		 * {
		 * 		// Callback logic
		 * }
		 * @param callback Callback function to run when button is clicked
		 * @return ActionButton
		 */
		public TypeMultiAction addAction(String label,int width,DialogActionCallback callback)
		{
			actionButtons.add(createActionButton(label,width,callback));
			return this;
		}
		
		/**
		 * Create an action button with a callback
		 * <p>
		 * (view, audience) -> 
		 * {
		 * 		// Callback logic
		 * }
		 * @param callback Callback function to run when button is clicked
		 * @return ActionButton
		 */
		public TypeMultiAction addAction(String label,int width,String tooltip,DialogActionCallback callback)
		{
			actionButtons.add(createActionButton(label,width,tooltip,callback));
			return this;
		}
		
		/**
		 * Create an exit action button with a callback
		 * <p>
		 * (view, audience) -> 
		 * {
		 * 		// Callback logic
		 * }
		 * @param callback Callback function to run when button is clicked
		 * @return ActionButton
		 */
		public TypeMultiAction setExitAction(String label,int width,DialogActionCallback callback)
		{
			exitButton = createActionButton(label,width,callback);
			return this;
		}
		
		public TypeMultiAction setColumns(int columns)
		{
			this.columns = columns;
			return this;
		}
		
		public Dialog build()
		{
			return Dialog.create(builder -> 
			{
				builder.empty()
				.base(DialogBase.create(title,externalTitle,canCloseWithEscape,pause,afterAction,body,inputs))
				.type(DialogType.multiAction(actionButtons,exitButton,columns));
			});
		}
	}
	
	public class TypeNotice
	{
		private ActionButton noticeButton = null;
		
		/**
		 * Create a 'yes' action button with a callback
		 * <p>
		 * (view, audience) -> 
		 * {
		 * 		// Callback logic
		 * }
		 * @param callback Callback function to run when button is clicked
		 * @return ActionButton
		 */
		public TypeNotice setNoticeAction(String label,int width,DialogActionCallback callback)
		{
			noticeButton = createActionButton(label,width,callback);
			return this;
		}
		
		public Dialog build()
		{
			Objects.requireNonNull(noticeButton,"NoticeButton cannot be null!");
			
			return Dialog.create(builder -> 
			{
				builder.empty()
				.base(DialogBase.create(title,externalTitle,canCloseWithEscape,pause,afterAction,body,inputs))
				.type(DialogType.notice(noticeButton));
			});
		}
	}
	
	public class TypeServerLinks
	{
		private ActionButton exitButton = null;
		int columns = 1;
		int buttonwidth = 200;
		
		/**
		 * Create an exit action button with a callback
		 * <p>
		 * (view, audience) -> 
		 * {
		 * 		// Callback logic
		 * }
		 * @param callback Callback function to run when button is clicked
		 * @return ActionButton
		 */
		public TypeServerLinks setExitAction(String label,int width,DialogActionCallback callback)
		{
			exitButton = createActionButton(label,width,callback);
			return this;
		}
		
		public TypeServerLinks setButtonWidth(int width)
		{
			this.buttonwidth = width;
			return this;
		}
		
		public TypeServerLinks setColumns(int columns)
		{
			this.columns = columns;
			return this;
		}
		
		public Dialog build()
		{
			Objects.requireNonNull(exitButton,"ExitButton cannot be null!");
			
			return Dialog.create(builder -> 
			{
				builder.empty()
				.base(DialogBase.create(title,externalTitle,canCloseWithEscape,pause,afterAction,body,inputs))
				.type(DialogType.serverLinks(exitButton,columns,buttonwidth));
			});
		}
	}
}