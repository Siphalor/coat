package de.siphalor.coat.list.entry;

import de.siphalor.coat.Coat;
import de.siphalor.coat.handler.Message;
import de.siphalor.coat.list.DynamicEntryListWidget;
//- import de.siphalor.coat.list.complex.ConfigCategoryWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.Collection;

/**
 * An entry in a {@link ConfigCategoryWidget}.
 */
public abstract class ConfigContainerEntry extends DynamicEntryListWidget.Entry {
	private static final String MESSAGE_NARRATION_TEXT_KEY = Coat.MOD_ID + ".entry.message.narration";

	/**
	 * Gets the messages brought up by this entry.
	 *
	 * @return A collection of messages
	 */
	public abstract Collection<Message> getMessages();

	public Collection<Message> getDisplayMessages() {
		return getMessages();
	}

	/**
	 * Called to save this entry and its possible children.
	 */
	public void save() {

	}

	//# if MC_VERSION_NUMBER >= 11700
	@Override
	public void updateNarration(NarrationElementOutput output) {
		updateDisplayMessageNarration(output);
	}

	protected void updateDisplayMessageNarration(NarrationElementOutput output) {
		MutableComponent component = Component.empty();
		for (Message message : getDisplayMessages()) {
			component.append(getMessageNarration(message));
		}
		output.add(NarratedElementType.HINT, component);
	}

	protected MutableComponent getMessageNarration(Message message) {
		return Component.translatable(
				MESSAGE_NARRATION_TEXT_KEY,
				Component.translatable(message.getLevel().getTranslationKey()),
				message.getText()
		);
	}
	//# end
}
