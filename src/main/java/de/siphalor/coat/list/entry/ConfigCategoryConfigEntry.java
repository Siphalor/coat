package de.siphalor.coat.list.entry;

import com.google.common.collect.ImmutableList;
//- import com.mojang.blaze3d.vertex.PoseStack;
//- import com.mojang.blaze3d.platform.cursor.CursorTypes;
import de.siphalor.coat.Coat;
import de.siphalor.coat.cursor.CoatCursorTypes;
import de.siphalor.coat.handler.ConfigEntryHandler;
import de.siphalor.coat.handler.Message;
import de.siphalor.coat.input.ConfigInput;
import de.siphalor.coat.input.InputChangeListener;
//- import de.siphalor.coat.util.CoatNarrationUtils;
import de.siphalor.coat.util.CoatUtil;
import de.siphalor.coat.util.TextButtonWidget;
import lombok.AccessLevel;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
//- import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationTrigger;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
//- import net.minecraft.network.chat.TranslatableComponent;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
//- import java.util.Collections;
//- import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * A config entry with an input, a description and a reset button.
 *
 * @param <V> The value type
 */
public class ConfigCategoryConfigEntry<V> extends ConfigContainerCompoundEntry implements InputChangeListener<V> {
	private static final String DEFAULT_TEXT_KEY = Coat.MOD_ID + ".default";
	private static final String DEFAULT_HOVER_TEXT_KEY = Coat.MOD_ID + ".default.hover";
	private static final String EXPAND_NARRATION_TEXT_KEY = Coat.MOD_ID + ".entry.name.expand.narration";
	private static final String COLLAPSE_NARRATION_TEXT_KEY = Coat.MOD_ID + ".entry.name.collapse.narration";
	//# if MC_VERSION_NUMBER >= 11900
	private static final Component DEFAULT_TEXT = Component.translatable(DEFAULT_TEXT_KEY);
	private static final Component DEFAULT_HOVER_TEXT = Component.translatable(DEFAULT_HOVER_TEXT_KEY);
	//# else
	//- private static final Component DEFAULT_TEXT = new TranslatableComponent(DEFAULT_TEXT_KEY);
	//- private static final Component DEFAULT_HOVER_TEXT = new TranslatableComponent(DEFAULT_HOVER_TEXT_KEY);
	//# end
	//# if MC_VERSION_NUMBER >= 12005
	private static final Duration DURATION_QUASI_INDEFINITE = Duration.of(14, ChronoUnit.DAYS);
	//# end
	private static final int TEXT_INDENT = 8;
	private final Font font;
	private final TextButtonWidget nameWidget;
	//# if MC_VERSION_NUMBER >= 11700
	private final NameWidgetNarratableEntry nameWidgetNarratableEntry;
	//# end
	private final Component description;
	private MultiLineLabel descriptionMultiline;
	private final ConfigEntryHandler<V> entryHandler;
	private final ConfigInput<V> input;
	//# if MC_VERSION_NUMBER >= 11700
	private final ConfigInputNarratableEntry inputNarratableEntry;
	//# end
	@Getter(AccessLevel.PRIVATE)
	private final Button defaultButton;
	private Collection<Message> messages;
	/**
	 * Whether the description and messages of this entry are currently displayed.
	 */
	@Getter
	private boolean expanded;
	/**
	 * Whether there is any description or messages to display.
	 */
	@Getter
	private boolean isExpansionEmpty;
	private boolean hovered;
	private Message hoveredMessage;
	private boolean hoveredDescription;
	private int leftInputOffset;
	private int inputWidth;

	/**
	 * Constructs a new config entry.
	 *
	 * @param name         The name of this entry
	 * @param description  The description text of this entry
	 * @param entryHandler An entry handler for this entry
	 * @param input        The config input to use
	 */
	public ConfigCategoryConfigEntry(MutableComponent name, MutableComponent description, ConfigEntryHandler<V> entryHandler, ConfigInput<V> input) {
		super();
		nameWidget = new TextButtonWidget(0, 0, 100, 12, name, button -> userToggleExpansion());
		nameWidget.setHoverEffect(false);
		//# if MC_VERSION_NUMBER >= 11903
		updateNameNarration();
		//# end
		//# if MC_VERSION_NUMBER >= 12110
		nameWidget.setActionCursorType(CoatCursorTypes.helpCursor());
		//# end
		setName(name.copy());
		this.description = description;
		this.entryHandler = entryHandler;
		this.input = input;
		input.setChangeListener(this);
		//# if MC_VERSION_NUMBER >= 11700
		this.nameWidgetNarratableEntry = new NameWidgetNarratableEntry();
		this.inputNarratableEntry = new ConfigInputNarratableEntry();
		//# end

		Minecraft minecraft = Minecraft.getInstance();
		font = minecraft.font;
		//# if MC_VERSION_NUMBER >= 11903
		MutableComponent tooltipText = DEFAULT_HOVER_TEXT.plainCopy();
		tooltipText.append("\n").append(entryHandler.asText(entryHandler.getDefault()));
		defaultButton = Button.builder(DEFAULT_TEXT, button -> input.setValue(entryHandler.getDefault()))
				.size(10, 20).tooltip(Tooltip.create(tooltipText)).build();
		//# else
		//- defaultButton = new Button(
		//- 		0, 0, 10, 20, DEFAULT_TEXT, button -> input.setValue(entryHandler.getDefault()),
		//- 		(button, context, mouseX, mouseY) -> {
		//- 			if (button.active) {
		//- 				List<FormattedCharSequence> wrappedLines = CoatUtil.wrapTooltip(
		//- 						font,
		//- 						minecraft,
		//- 						entryHandler.asText(entryHandler.getDefault())
		//- 				);
		//- 				List<FormattedCharSequence> all = new ArrayList<>(wrappedLines.size() + 1);
		//- 				all.add(DEFAULT_HOVER_TEXT.getVisualOrderText());
		//- 				all.addAll(wrappedLines);
		//- 				minecraft.screen.renderTooltip(context, all, mouseX, mouseY);
		//- 			}
		//- 		}
		//- );
		//# end

		inputChanged(input.getValue());
	}

	/**
	 * Sets whether the additional is visible.
	 *
	 * @param expanded Whether the entry should be expanded
	 */
	public void setExpanded(boolean expanded) {
		if (expanded) {
			updateExpanded(parent.getEntryWidth());
		}
		boolean old = this.expanded;
		this.expanded = expanded;
		//# if MC_VERSION_NUMBER >= 11903
		updateNameNarration();
		//# end
		if (old != expanded) {
			parent.entryHeightChanged(this);
		}
	}

	/**
	 * Called when this entry is collapsed or gets expanded.
	 *
	 * @param width The new width of this entry
	 */
	@Deprecated
	protected void updateExpanded(int width) {
		//# if MC_VERSION_NUMBER >= 12111
		MutableComponent description = this.description.copy();
		description.withColor(CoatUtil.SECONDARY_TEXT_COLOR.getArgb());
		//# end
		descriptionMultiline = MultiLineLabel.create(Minecraft.getInstance().font, description, width - TEXT_INDENT);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void widthChanged(int newWidth) {
		super.widthChanged(newWidth);

		int inputWidth = input.getPreferredWidth(); // actual width without gaps
		// these parts include the gaps
		int namePart = (int) (newWidth * 0.3);
		int controlsPart = (int) (newWidth * 0.2);
		if (inputWidth > 0) {
			int rest = newWidth - namePart - inputWidth - CoatUtil.MARGIN - controlsPart;
			if (rest > 0) {
				namePart += rest;
			} else {
				inputWidth += rest;
			}
		} else { // auto input width
			inputWidth = newWidth - namePart - CoatUtil.MARGIN - controlsPart;
		}

		nameWidget.setWidth(namePart - CoatUtil.HALF_MARGIN);
		this.inputWidth = inputWidth;
		this.leftInputOffset = namePart + CoatUtil.HALF_MARGIN;
		defaultButton.setWidth(controlsPart - CoatUtil.HALF_MARGIN);

		//# if MC_VERSION_NUMBER >= 12111
		updateExpanded(newWidth);
		//# else
		//- if (isExpanded()) {
		//- 	updateExpanded(newWidth);
		//- }
		//# end
	}

	/**
	 * Updates the name of the entry and uses the appropriate text style.
	 *
	 * @param name The new name
	 */
	protected void setName(MutableComponent name) {
		Message.Level level = getHighestMessageLevel();
		if (level == null) {
			name.setStyle(Style.EMPTY);
		} else {
			name.setStyle(level.getTextStyle());
		}
		nameWidget.setMessage(name);
		//# if MC_VERSION_NUMBER >= 11903
		updateNameNarration();
		//# end
	}

	//# if MC_VERSION_NUMBER >= 11903
	private void updateNameNarration() {
		if (isExpansionEmpty) {
			nameWidget.setNarrationMessage(nameWidget.getMessage());
		} else {
			nameWidget.setNarrationMessage(Component.translatable(
					expanded ? COLLAPSE_NARRATION_TEXT_KEY : EXPAND_NARRATION_TEXT_KEY,
					nameWidget.getMessage()
			));
		}
	}
	//# end

	/**
	 * {@inheritDoc}
	 */
	@Override
	public List<? extends GuiEventListener> children() {
		return ImmutableList.of(nameWidget, input, defaultButton);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void tick() {
		input.tickConfigInput();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	//# if RENDERING == "GUI_GRAPHICS_EXTRACTOR_PURE"
	public void render(GuiGraphicsExtractor graphics, int x, int y, int entryWidth, int entryHeight, boolean hovered) {
		super.render(graphics, x, y, entryWidth, entryHeight, hovered);

		int mouseX = graphics.mouseX();
		int mouseY = graphics.mouseY();
	//# elif RENDERING == "GUI_GRAPHICS_EXTRACTOR"
	//- public void render(GuiGraphicsExtractor graphics, int x, int y, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta) {
	//- 	super.render(graphics, x, y, entryWidth, entryHeight, mouseX, mouseY, hovered, tickDelta);
	//# elif RENDERING == "GUI_GRAPHICS"
	//- public void render(GuiGraphics graphics, int x, int y, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta) {
	//- 	super.render(graphics, x, y, entryWidth, entryHeight, mouseX, mouseY, hovered, tickDelta);
	//# else
	//- public void render(PoseStack graphics, int x, int y, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta) {
	//- 	super.render(graphics, x, y, entryWidth, entryHeight, mouseX, mouseY, hovered, tickDelta);
	//# end
		int inputHeight = input.getHeight();
		int messageHeight = Math.max(20, inputHeight);
		int top = y + CoatUtil.MARGIN;
		int right = x + entryWidth;
		int bottom = y + entryHeight;

		this.hovered = hovered && mouseY >= y + CoatUtil.MARGIN;
		if (this.hovered) {
			//# if RENDERING == "GUI_GRAPHICS_EXTRACTOR_PURE" || RENDERING == "GUI_GRAPHICS_EXTRACTOR" || RENDERING == "GUI_GRAPHICS"
			graphics.fill(x, top, right, bottom, CoatUtil.HOVER_BG_COLOR.getArgb());
			//# elif RENDERING == "POSE_STACK"
			//- fill(graphics, x, top, right, bottom, CoatUtil.HOVER_BG_COLOR.getArgb());
			//# end

			//# if MC_VERSION_NUMBER >= 12110
			if (!isExpansionEmpty) {
				graphics.requestCursor(CoatCursorTypes.helpCursor());
			}
			//# end
		}

		int textY = top + (int) ((messageHeight - 8) / 2F);

		int inputLeft = x + leftInputOffset;
		boolean hoveredInput = hovered && mouseY >= top && mouseY < top + inputHeight
				&& mouseX >= inputLeft && mouseX < inputLeft + inputWidth;
		//# if RENDERING == "GUI_GRAPHICS_EXTRACTOR_PURE"
		input.render(graphics, inputLeft, top + (messageHeight - inputHeight) / 2, inputWidth, entryHeight, hoveredInput);
		//# else
		//- input.render(graphics, x + leftInputOffset, top + (messageHeight - inputHeight) / 2, inputWidth, entryHeight, mouseX, mouseY, hoveredInput, tickDelta);
		//# end
		//# if MC_VERSION_NUMBER >= 11700
		inputNarratableEntry.hovered = hoveredInput;
		//# end

		CoatUtil.setButtonPosition(defaultButton, x + entryWidth - defaultButton.getWidth() + CoatUtil.HALF_MARGIN, top);
		CoatUtil.setButtonPosition(nameWidget, x, textY - 2);

		//# if RENDERING == "GUI_GRAPHICS_EXTRACTOR_PURE"
		defaultButton.extractRenderState(graphics);
		nameWidget.extractRenderState(graphics);
		//# elif RENDERING == "GUI_GRAPHICS_EXTRACTOR"
		//- defaultButton.extractRenderState(graphics, mouseX, mouseY, tickDelta);
		//- nameWidget.extractRenderState(graphics, mouseX, mouseY, tickDelta);
		//# else
		//- defaultButton.render(graphics, mouseX, mouseY, tickDelta);
		//- nameWidget.render(graphics, mouseX, mouseY, tickDelta);
		//# end

		hoveredMessage = null;
		int curY = top + messageHeight + CoatUtil.MARGIN;
		int msgX = x + TEXT_INDENT;
		int msgWidth = entryWidth - TEXT_INDENT;
		for (Message message : messages) {
			if (message.getLevel().getSeverity() >= Message.Level.DISPLAY_THRESHOLD) {
				int paragraphBottom = drawMessageParagraph(graphics, msgX, curY, msgWidth, message);
				if (hovered && mouseY >= curY && mouseY < paragraphBottom) {
					hoveredMessage = message;
				}
				curY = paragraphBottom;
			}
		}

		if (isExpanded()) {
			for (Message message : messages) {
				if (message.getLevel().getSeverity() < Message.Level.DISPLAY_THRESHOLD) {
					int paragraphBottom = drawMessageParagraph(graphics, msgX, curY, msgWidth, message);
					if (hovered && mouseY >= curY && mouseY < paragraphBottom) {
						hoveredDescription = true;
					}
					curY = paragraphBottom;
				}
			}
			if (hovered && mouseY >= curY) {
				hoveredDescription = true;
			}

			//# if MC_VERSION_NUMBER >= 12111
			descriptionMultiline.visitLines(TextAlignment.LEFT, msgX, curY, 9, graphics.textRenderer());
			//# elif MC_VERSION_NUMBER >= 12110
			//- descriptionMultiline.render(graphics, MultiLineLabel.Align.LEFT, msgX, curY, 9, true, CoatUtil.SECONDARY_TEXT_COLOR.getArgb());
			//# else
			//- descriptionMultiline.renderLeftAlignedNoShadow(graphics, msgX, curY, 9, CoatUtil.SECONDARY_TEXT_COLOR.getArgb());
			//# end
		} else {
			hoveredDescription = false;
		}
	}

	private int drawMessageParagraph(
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
		Message message
	) {
		List<FormattedCharSequence> lines = font.split(message.getText(), width);
		for (FormattedCharSequence line : lines) {
			//# if RENDERING == "GUI_GRAPHICS_EXTRACTOR_PURE" || RENDERING == "GUI_GRAPHICS_EXTRACTOR"
			context.text(font, line, x, y, 0xffffffff, false);
			//# elif RENDERING == "GUI_GRAPHICS"
			//- context.drawString(font, line, x, y, 0xffffffff, false);
			//# else
			//- font.draw(context, line, x, y, 0xffffffff);
			//# end
			y += 9;
		}
		y += CoatUtil.MARGIN;
		return y;
	}

	/**
	 * Gets the base height for this entry.
	 *
	 * @return The height of the collapsed entry
	 */
	public int getBaseHeight() {
		int msgHeight = 0;
		for (Message message : messages) {
			if (message.getLevel().getSeverity() >= Message.Level.DISPLAY_THRESHOLD) {
				msgHeight += font.split(message.getText(), parent.getEntryWidth()).size() * 9 + CoatUtil.MARGIN;
			}
		}
		if (msgHeight > 0) {
			msgHeight += CoatUtil.MARGIN;
		}
		return CoatUtil.MARGIN + Math.max(20, input.getHeight()) + msgHeight;
	}

	/**
	 * Gets the height of the expansion.
	 *
	 * @return The height of the expansion
	 */
	public int getExpansionHeight() {
		int height = 0;
		if (descriptionMultiline != MultiLineLabel.EMPTY) {
			height += CoatUtil.MARGIN + descriptionMultiline.getLineCount() * 9;
		}
		for (Message message : messages) {
			if (message.getLevel().getSeverity() < Message.Level.DISPLAY_THRESHOLD) {
				height += font.split(message.getText(), parent.getEntryWidth()).size() * 9 + CoatUtil.MARGIN;
			}
		}
		return height;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public int getHeight() {
		if (isExpanded()) {
			return getBaseHeight() + getExpansionHeight();
		} else {
			return getBaseHeight();
		}
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void setFocused(GuiEventListener focused) {
		GuiEventListener old = getFocused();
		if (old != focused) {
			if (old == input) {
				input.setFocused(false);
			}
			super.setFocused(focused);
			if (focused == input) {
				input.setFocused(true);
			}
		}
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public int getEntryWidth() {
		return parent.getEntryWidth();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void inputChanged(V newValue) {
		if (!Objects.equals(newValue, entryHandler.getDefault())) {
			defaultButton.active = true;
			//# if MC_VERSION_NUMBER >= 12005
			defaultButton.setTooltipDelay(Duration.ZERO);
			//# elif MC_VERSION_NUMBER >= 11903
			//- defaultButton.setTooltipDelay(0);
			//# end
		} else {
			if (defaultButton.isFocused()) {
				//# if MC_VERSION_NUMBER >= 11904
				setFocused(false);
				//# else
				//- setFocused(null);
				//# end
			}
			defaultButton.active = false;
			//# if MC_VERSION_NUMBER >= 12005
			defaultButton.setTooltipDelay(DURATION_QUASI_INDEFINITE);
			//# elif MC_VERSION_NUMBER >= 11903
			//- defaultButton.setTooltipDelay(Integer.MAX_VALUE);
			//# end
		}
		setMessages(entryHandler.getMessages(newValue));
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void save() {
		super.save();
		entryHandler.save(input.getValue());
	}

	/**
	 * Gets the highest severity level of the currently defined messages on this entry.
	 *
	 * @return The message level
	 */
	public Message.Level getHighestMessageLevel() {
		if (messages == null) {
			return null;
		}

		Message.Level highestLevel = null;
		int highestSeverity = Integer.MIN_VALUE, severity;
		for (Message message : messages) {
			severity = message.getLevel().getSeverity();
			if (severity > highestSeverity) {
				highestSeverity = severity;
				highestLevel = message.getLevel();
			}
		}
		return highestLevel;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Collection<Message> getMessages() {
		return messages;
	}

	@Override
	public Collection<Message> getDisplayMessages() {
		if (expanded) {
			return messages;
		}
		return messages.stream()
				.filter(message -> message.getLevel().getSeverity() >= Message.Level.DISPLAY_THRESHOLD)
				.collect(Collectors.toList());
	}

	/**
	 * Sets the current messages to be displayed for this entry.
	 *
	 * @param messages The messages to be displayed
	 */
	protected void setMessages(Collection<Message> messages) {
		this.messages = messages;
		for (Message message : messages) {
			message.setOrigin(this);
		}
		if (parent != null) {
			parent.entryHeightChanged(this);
		}
		// shallow copy is required because the OrderedText in MutableText is cached, so the style needs to be force updated
		setName(nameWidget.getOriginalMessage().plainCopy());

		isExpansionEmpty = !calcHasExpansionContent();
		nameWidget.active = !isExpansionEmpty;
		if (isExpansionEmpty) {
			setExpanded(false);
		}
	}

	private boolean calcHasExpansionContent() {
		if (description != null && !description.getString().isEmpty()) {
			return true;
		}
		for (Message message : messages) {
			if (message.getLevel().getSeverity() < Message.Level.DISPLAY_THRESHOLD) {
				return true;
			}
		}
		return false;
	}

	@Override
	//# if MC_VERSION_NUMBER >= 12110
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (!super.mouseClicked(event, doubleClick) && hovered) {
	//# else
	//- public boolean mouseClicked(double mouseX, double mouseY, int button) {
	//- 	if (!super.mouseClicked(mouseX, mouseY, button) && hovered) {
	//# end
			return userToggleExpansion();
		}
		return true;
	}

	private boolean userToggleExpansion() {
		if (!isExpansionEmpty()) {
			CoatUtil.playClickSound();
			setExpanded(!isExpanded());
			return true;
		}
		return false;
	}

	//# if MC_VERSION_NUMBER >= 12104
	@Override
	public Collection<? extends NarratableEntry> getNarratables() {
		List<NarratableEntry> narratables = new ArrayList<>();
		narratables.add(this);
		narratables.add(nameWidgetNarratableEntry);
		narratables.add(inputNarratableEntry);
		narratables.add(defaultButton);
		return narratables;
	}

	//# if MC_VERSION_NUMBER >= 260400
	@Override
	public NarrationPriority narrationPriority(NarrationTrigger narrationTrigger) {
		return NarrationPriority.of(
				false,
				hoveredMessage != null || hoveredDescription,
				narrationTrigger
		);
	}
	//# else
	//- @Override
	//- public NarrationPriority narrationPriority() {
	//- 	return hoveredMessage != null || hoveredDescription ? NarrationPriority.HOVERED : NarrationPriority.NONE;
	//- }
	//# end
	//# elif MC_VERSION_NUMBER >= 11700
	//- @Override
	//- public NarrationPriority narrationPriority() {
		//- NarrationPriority priority = CoatNarrationUtils.containerNarrationPriority(this);
		//- if (priority != NarrationPriority.NONE) {
		//- 	return priority;
		//- }

		//- return hoveredMessage != null || hoveredDescription ? NarrationPriority.HOVERED : NarrationPriority.NONE;
	//- }
	//# end

	//# if MC_VERSION_NUMBER >= 11700
	@Override
	public void updateNarration(NarrationElementOutput output) {
		if (hoveredMessage != null) {
			output.add(NarratedElementType.TITLE, getMessageNarration(hoveredMessage));
			return;
		} else if (hoveredDescription) {
			output.add(NarratedElementType.HINT, description);
			return;
		}

		//# if MC_VERSION_NUMBER <= 12103
		//- if (nameWidget.isHovered()) {
		//- 	nameWidgetNarratableEntry.updateNarration(output);
		//- } else if (inputNarratableEntry.hovered) {
		//- 	inputNarratableEntry.updateNarration(output);
		//- } else if (nameWidget.isFocused()) {
		//- 	nameWidgetNarratableEntry.updateNarration(output);
		//- } else if (getFocused() == input) {
		//- 	inputNarratableEntry.updateNarration(output);
		//- }
		//# end
	}

	private class NameWidgetNarratableEntry implements NarratableEntry {
		//# if MC_VERSION_NUMBER >= 260400
		@Override
		public NarrationPriority narrationPriority(NarrationTrigger narrationTrigger) {
			return nameWidget.narrationPriority(narrationTrigger);
		}
		//# else
		//- @Override
		//- public NarrationPriority narrationPriority() {
		//- 	return nameWidget.narrationPriority();
		//- }
		//# end

		@Override
		public void updateNarration(NarrationElementOutput output) {
			nameWidget.updateNarration(output);
			updateDisplayMessageNarration(output);
			if (expanded) {
				output.nest().add(NarratedElementType.HINT, description);
			}
		}
	}

	private class ConfigInputNarratableEntry implements NarratableEntry {
		private boolean hovered;

		//# if MC_VERSION_NUMBER >= 260400
		@Override
		public NarrationPriority narrationPriority(NarrationTrigger narrationTrigger) {
			return NarrationPriority.of(getFocused() == input, hovered, narrationTrigger);
		}
		//# else
		//- @Override
		//- public NarrationPriority narrationPriority() {
		//- 	if (getFocused() == input) {
		//- 		return NarrationPriority.FOCUSED;
		//- 	} else if (hovered) {
		//- 		return NarrationPriority.HOVERED;
		//- 	} else {
		//- 		return NarrationPriority.NONE;
		//- 	}
		//- }
		//# end

		@Override
		public void updateNarration(NarrationElementOutput output) {
			input.updateNarration(output);
			updateDisplayMessageNarration(output);
		}
	}
	//# end
}
