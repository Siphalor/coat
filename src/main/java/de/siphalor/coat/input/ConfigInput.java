package de.siphalor.coat.input;

//- import com.mojang.blaze3d.vertex.PoseStack;
//- import com.mojang.blaze3d.vertex.PoseStack;
//- import de.siphalor.coat.util.CoatNarrationUtils;
//- import net.minecraft.client.gui.GuiGraphics;
import de.siphalor.coat.Coat;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
//- import net.minecraft.client.gui.components.Widget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationTrigger;
import net.minecraft.network.chat.Component;
//- import net.minecraft.network.chat.TranslatableComponent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * A user input for a configuration entry.
 *
 * @param <V> The value type to be read and written
 */
public interface ConfigInput<V>
		extends GuiEventListener,
		/*# if MC_VERSION_NUMBER >= 11903 */Renderable/*# else *//*- Widget *//*# end */
		/*# if MC_VERSION_NUMBER >= 11700 */, NarratableEntry/*# end */
{
	/**
	 * Get a hint for how wide the input should render.
	 * If the render method provides a greater width, the input should render with that width,
	 * preferably aligning to the right.
	 *
	 * @return The preferred width or {@code -1} if there is no preferred width.
	 * In this case, the parent should render at maximum width.
	 */
	default int getPreferredWidth() {
		return -1;
	}

	/**
	 * Gets the current height of the input.
	 * Call to {@link de.siphalor.coat.list.EntryContainer#entryHeightChanged(GuiEventListener)} to propagate height changes.
	 *
	 * @return The current height
	 */
	int getHeight();

	/**
	 * The current value of this input.
	 *
	 * @return The current value
	 */
	V getValue();

	/**
	 * Updates the value of this input.
	 *
	 * @param value The new value
	 */
	void setValue(V value);

	/**
	 * Set a listener that should be called whenever the input changes.
	 *
	 * @param changeListener The listener to use
	 */
	void setChangeListener(InputChangeListener<V> changeListener);

	/**
	 * Sets whether this input is currently focused and should render and function like that.
	 *
	 * @param focused The focus
	 */
	void setFocused(boolean focused);

	/**
	 * Called on every render tick.
	 *
	 * @deprecated Use {@link ConfigInput#tickConfigInput()} instead.
	 */
	@Deprecated
	default void tick() {

	}

	/**
	 * Called on every render tick.
	 */
	default void tickConfigInput() {
		tick();
	}

	/**
	 * Renders this config input
	 *
	 * @param context     The context used for rendering
	 * @param x           The x position where the render area for this input begins
	 * @param y           The y position to render this
	 * @param width       The maximum width to render this width
	 * @param entryHeight The height of the enclosing config entry
	 * @param mouseX      The current x position of the mouse
	 * @param mouseY      The current y position of the mouse
	 * @param hovered     Whether this input is currently hovered by the mouse
	 * @param tickDelta   The render tick delta
	 */
	void render(
		//# if RENDERING == "GUI_GRAPHICS_EXTRACTOR_PURE" || RENDERING == "GUI_GRAPHICS_EXTRACTOR"
		GuiGraphicsExtractor context,
		//# elif RENDERING == "GUI_GRAPHICS"
		//- GuiGraphics context,
		//# else
		//- PoseStack context,
		//# end
		int x,
		int y,
		int width,
		int entryHeight,
		//# if RENDERING == "GUI_GRAPHICS_EXTRACTOR_PURE"
		boolean hovered
		//# else
		//- int mouseX,
		//- int mouseY,
		//- boolean hovered,
		//- float tickDelta
		//# end
	);

	//# if MC_VERSION_NUMBER >= 12104
	@Override
	default Collection<? extends NarratableEntry> getNarratables() {
		if (this instanceof ContainerEventHandler) {
			List<NarratableEntry> narratables = new ArrayList<>();
			for (GuiEventListener child : ((ContainerEventHandler) this).children()) {
				if (child instanceof NarratableEntry) {
					narratables.add((NarratableEntry) child);
				}
			}
			if (!narratables.isEmpty()) {
				return narratables;
			}
		}
		return Collections.singletonList(this);
	}
	//# end

	//# if MC_VERSION_NUMBER >= 11700
	@Override
	default NarrationPriority narrationPriority(
			/*# if MC_VERSION_NUMBER >= 260400 */NarrationTrigger narrationTrigger/*# end */
	) {
		return NarrationPriority.NONE;
	}

	@Override
	default void updateNarration(NarrationElementOutput output) {
		//# if MC_VERSION_NUMBER <= 12103
		//- if (this instanceof ContainerEventHandler) {
		//- 	if (CoatNarrationUtils.containerUpdateNarration((ContainerEventHandler) this, output)) {
		//- 		return;
		//- 	}
		//- }
		//# end

		String valueText = getValue() == null ? "empty" : getValue().toString();
		output.add(
				NarratedElementType.TITLE,
				//# if MC_VERSION_NUMBER >= 11900
				Component.translatable(Coat.MOD_ID + ".config.input.narration.fallback", valueText)
				//# else
				//- new TranslatableComponent(Coat.MOD_ID + ".config.input.narration.fallback", valueText)
				//# end
		);
	}
	//# end
}
