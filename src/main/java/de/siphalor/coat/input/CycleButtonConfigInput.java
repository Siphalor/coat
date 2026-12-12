package de.siphalor.coat.input;

import de.siphalor.coat.Coat;
import de.siphalor.coat.util.CoatUtil;
import de.siphalor.coat.util.EnumeratedMaterial;
import java.util.Arrays;
//- import java.util.Collection;
import java.util.Collections;
import java.util.List;

//- import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
//- import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
//- import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationTrigger;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
//- import net.minecraft.network.chat.TranslatableComponent;

public class CycleButtonConfigInput<T> extends AbstractContainerEventHandler implements ConfigInput<T> {
	private static final String NULL_TEXT_KEY = Coat.MOD_ID + ".input.enumerated.null";
	//# if MC_VERSION_NUMBER >= 11900
	private static final Component NULL_TEXT = Component.translatable(NULL_TEXT_KEY);
	//# else
	//- private static final Component NULL_TEXT = new TranslatableComponent(NULL_TEXT_KEY);
	//# end

	private static final int BUTTON_PADDING = 2;
	private static final int DEFAULT_WIDTH = 100;

	private final EnumeratedMaterial<T> enumeratedMaterial;
	private final boolean nullAllowed;
	private final Button button;
	private int preferredWidth = DEFAULT_WIDTH;
	private T value;
	private InputChangeListener<T> changeListener;

	public CycleButtonConfigInput(EnumeratedMaterial<T> enumeratedMaterial, boolean nullAllowed, T value) {
		this.enumeratedMaterial = enumeratedMaterial;
		this.nullAllowed = nullAllowed;
		this.value = value;
		determinePreferredWidth();
		//# if MC_VERSION_NUMBER >= 11903
		this.button = Button.builder(getValueDisplayText(value), (_button) -> onClick())
				.size(preferredWidth, 20)
				.build();
		//# else
		//- this.button = new Button(0, 0, preferredWidth, 20, getValueDisplayText(value), (_button) -> onClick());
		//# end
	}

	private void determinePreferredWidth() {
		Font font = Minecraft.getInstance().font;
		preferredWidth = Arrays.stream(enumeratedMaterial.values())
				.mapToInt(value -> font.width(enumeratedMaterial.asText(value)))
				.max()
				.orElse(DEFAULT_WIDTH) + 2 * BUTTON_PADDING;
	}

	//# if MC_VERSION_NUMBER >= 11904
	@Override
	public ScreenRectangle getRectangle() {
		return button.getRectangle();
	}
	//# end

	@Override
	public int getHeight() {
		return button.getHeight();
	}

	@Override
	public int getPreferredWidth() {
		return preferredWidth;
	}

	private void onClick() {
		setValue(nextValue());
	}

	private T nextValue() {
		for (int i = 0; i < enumeratedMaterial.values().length; i++) {
			if (enumeratedMaterial.values()[i] == value) {
				if (i + 1 < enumeratedMaterial.values().length) {
					return enumeratedMaterial.values()[i + 1];
				} else if (nullAllowed) {
					return null;
				} else {
					return enumeratedMaterial.values()[0];
				}
			}
		}
		return enumeratedMaterial.values()[0];
	}

	@Override
	public T getValue() {
		return value;
	}

	@Override
	public void setValue(T value) {
		if (this.value != value) {
			this.value = value;
			valueChanged();
		}
	}

	private void valueChanged() {
		button.setMessage(getValueDisplayText(value));
		if (changeListener != null) {
			changeListener.inputChanged(value);
		}
	}

	@Override
	public void setChangeListener(InputChangeListener<T> changeListener) {
		this.changeListener = changeListener;
	}

	private Component getValueDisplayText(T value) {
		if (value != null) {
			return enumeratedMaterial.asText(value);
		}
		try {
			return enumeratedMaterial.asText(null);
		} catch (Exception e) {
			return NULL_TEXT;
		}
	}

	@Override
	public boolean isMouseOver(double mouseX, double mouseY) {
		return button.isMouseOver(mouseX, mouseY);
	}

	@Override
	public List<? extends GuiEventListener> children() {
		return Collections.singletonList(button);
	}

	@Override
	public void setFocused(boolean focused) {
		//# if MC_VERSION_NUMBER >= 11904
		button.setFocused(focused);
		//# else
		//- button.changeFocus(true);
		//# end
	}

	//# if MC_VERSION_NUMBER >= 11904
	@Override
	public boolean isFocused() {
		return button.isFocused();
	}
	//# end

	@Override
	public void render(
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
	) {
		CoatUtil.setButtonPosition(button, x, y);
		button.setWidth(width);
		//# if RENDERING == "GUI_GRAPHICS_EXTRACTOR_PURE"
		extractRenderState(context);
		//# elif RENDERING == "GUI_GRAPHICS_EXTRACTOR"
		//- extractRenderState(context, mouseX, mouseY, tickDelta);
		//# else
		//- render(context, mouseX, mouseY, tickDelta);
		//# end
	}

	//# if RENDERING == "GUI_GRAPHICS_EXTRACTOR_PURE"
	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		button.extractRenderState(graphics);
	}
	//# elif RENDERING == "GUI_GRAPHICS_EXTRACTOR"
	//- @Override
	//- public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tickDelta) {
	//- 	button.extractRenderState(graphics, mouseX, mouseY, tickDelta);
	//- }
	//# else
	//- @Override
	//- public void render(
	//- 		//# if RENDERING == "GUI_GRAPHICS"
	//- 		GuiGraphics context,
	//- 		//# else
	//- 		PoseStack context,
	//- 		//# end
	//- 		int mouseX,
	//- 		int mouseY,
	//- 		float tickDelta
	//- ) {
	//- 	button.render(context, mouseX, mouseY, tickDelta);
	//- }
	//# end


	//# if MC_VERSION_NUMBER >= 11700
	//# if MC_VERSION_NUMBER >= 260400
	@Override
	public NarrationPriority narrationPriority(NarrationTrigger narrationTrigger) {
		return button.narrationPriority(narrationTrigger);
	}
	//# else
	//- @Override
	//- public NarrationPriority narrationPriority() {
	//- 	return button.narrationPriority();
	//- }
	//# end

	@Override
	public void updateNarration(NarrationElementOutput output) {
		output.add(NarratedElementType.TITLE, getValueDisplayText(value));
		if (isActive()) {
			Component nextValueText = getValueDisplayText(nextValue());
			if (getFocused() != null) {
				output.add(
						NarratedElementType.USAGE,
						//# if MC_VERSION_NUMBER >= 11900
						Component.translatable("narration.cycle_button.usage.focused", nextValueText)
						//# else
						//- new TranslatableComponent("narration.cycle_button.usage.focused", nextValueText)
						//# end
				);
			} else {
				output.add(
						NarratedElementType.USAGE,
						//# if MC_VERSION_NUMBER >= 11900
						Component.translatable("narration.cycle_button.usage.hovered", nextValueText)
						//# else
						//- new TranslatableComponent("narration.cycle_button.usage.hovered", nextValueText)
						//# end
				);
			}
		}
	}
	//# end
}
