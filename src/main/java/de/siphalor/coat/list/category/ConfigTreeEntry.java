package de.siphalor.coat.list.category;

import de.siphalor.coat.Coat;
import de.siphalor.coat.handler.Message;
//- import de.siphalor.coat.list.complex.ConfigCategoryWidget;
import de.siphalor.coat.list.entry.ConfigContainerCompoundEntry;
import de.siphalor.coat.screen.ConfigContentWidget;
import de.siphalor.coat.screen.ConfigScreen;
//- import de.siphalor.coat.util.CoatNarrationUtils;
import de.siphalor.coat.util.CoatUtil;
import de.siphalor.coat.util.TextButtonWidget;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

//- import com.mojang.blaze3d.vertex.PoseStack;
//- import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationTrigger;
//- import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
//- import net.minecraft.network.chat.TranslatableComponent;

/**
 * An entry in the tree pane which represents a config category/{@link ConfigCategoryWidget}.
 *
 * @see ConfigCategoryWidget
 */
public class ConfigTreeEntry extends ConfigContainerCompoundEntry {
	private static final String EXPAND_TEXT_KEY = Coat.MOD_ID + ".tree.expand";
	private static final String COLLAPSE_TEXT_KEY = Coat.MOD_ID + ".tree.collapse";
	private static final String EXPAND_NARRATION_TEXT_KEY = Coat.MOD_ID + ".tree.expand.narration";
	private static final String COLLAPSE_NARRATION_TEXT_KEY = Coat.MOD_ID + ".tree.collapse.narration";
	private static final String CATEGORY_NARRATION_TEXT_KEY = Coat.MOD_ID + ".tree.narration";
	private static final String CATEGORY_OPEN_NARRATION_TEXT_KEY = Coat.MOD_ID + ".tree.narration.open";
	//# if MC_VERSION_NUMBER >= 11900
	private static final Component EXPAND_TEXT = Component.translatable(EXPAND_TEXT_KEY);
	private static final Component COLLAPSE_TEXT = Component.translatable(COLLAPSE_TEXT_KEY);
	//# else
	//- private static final Component EXPAND_TEXT = new TranslatableComponent(EXPAND_TEXT_KEY);
	//- private static final Component COLLAPSE_TEXT = new TranslatableComponent(COLLAPSE_TEXT_KEY);
	//# end

	private final TextButtonWidget collapseButton;
	private final TextButtonWidget nameButton;
	@Getter
	private final List<ConfigTreeEntry> subTrees;
	/**
	 *  The content widget that this tree entry is linked to.
	 */
	@Getter
	private final ConfigContentWidget contentWidget;
	@Getter
	private final boolean temporary;
	@Getter
	private int x;
	@Getter
	private int y;
	/**
	 *  Whether this config category is currently opened.
	 */
	@Getter
	private boolean open = false;
	/**
	 * Whether the subtrees are visible.
	 */
	@Getter
	private boolean expanded;

	/**
	 * The currently focused element.
	 */
	@Getter
	@Setter
	protected @Nullable GuiEventListener focused;

	public ConfigTreeEntry(Component name, ConfigContentWidget contentWidget) {
		this(name, contentWidget, false);
	}

	public ConfigTreeEntry(Component name, ConfigContentWidget contentWidget, boolean temporary) {
		this.contentWidget = contentWidget;
		this.temporary = temporary;
		collapseButton = new TextButtonWidget(x, y, 7, 9, EXPAND_TEXT, button -> setExpanded(!isExpanded()));
		nameButton = new TextButtonWidget(x, y, 100, 9, name, button -> (CoatUtil.<ConfigScreen>getOpenScreen()).openCategory(this));
		//# if MC_VERSION_NUMBER >= 11900
		nameButton.setNarrationMessage(Component.translatable(CATEGORY_NARRATION_TEXT_KEY, name));
		//# elif MC_VERSION_NUMBER >= 11700
		//- nameButton.setNarrationMessage(new TranslatableComponent(CATEGORY_NARRATION_TEXT_KEY, name));
		//# end

		List<ConfigTreeEntry> list = new ArrayList<>();
		for (ConfigContentWidget subWidget : contentWidget.getSubTrees()) {
			ConfigTreeEntry treeEntry = subWidget.getTreeEntry();
			treeEntry.setParent(this);
			list.add(treeEntry);
		}
		subTrees = list;

		//# if MC_VERSION_NUMBER >= 11700
		updateCollapseButtonNarrationMessage();
		//# end
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	//# if RENDERING == "GUI_GRAPHICS_EXTRACTOR_PURE"
	public void render(GuiGraphicsExtractor graphics, int x, int y, int entryWidth, int entryHeight, boolean hovered) {
		super.render(graphics, x, y, entryWidth, entryHeight, hovered);
	//# elif RENDERING == "GUI_GRAPHICS_EXTRACTOR"
	//- public void render(GuiGraphicsExtractor graphics, int x, int y, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta) {
	//- 	super.render(graphics, x, y, entryWidth, entryHeight, mouseX, mouseY, hovered, tickDelta);
	//# elif RENDERING == "GUI_GRAPHICS"
	//- public void render(GuiGraphics graphics, int x, int y, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta) {
	//- 	super.render(graphics, x, y, entryWidth, entryHeight, mouseX, mouseY, hovered, tickDelta);
	//# elif RENDERING == "POSE_STACK"
	//- public void render(PoseStack graphics, int x, int y, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta) {
	//- 	super.render(graphics, x, y, entryWidth, entryHeight, mouseX, mouseY, hovered, tickDelta);
	//# end
		this.x = x;
		this.y = y;

		boolean hoverFound = false;
		int indent = x + 6 + CoatUtil.DOUBLE_MARGIN;
		int innerWidth = getEntryWidth();

		if (!subTrees.isEmpty()) {
			CoatUtil.setButtonPosition(collapseButton, x, y);
			//# if RENDERING == "GUI_GRAPHICS_EXTRACTOR_PURE"
			collapseButton.extractRenderState(graphics);
			//# elif RENDERING == "GUI_GRAPHICS_EXTRACTOR"
			//- collapseButton.extractRenderState(graphics, mouseX, mouseY, tickDelta);
			//# else
			//- collapseButton.render(graphics, mouseX, mouseY, tickDelta);
			//# end
		}

		CoatUtil.setButtonPosition(nameButton, indent, y);
		nameButton.setWidth(innerWidth);
		//# if RENDERING == "GUI_GRAPHICS_EXTRACTOR_PURE"
		nameButton.extractRenderState(graphics);
		//# elif RENDERING == "GUI_GRAPHICS_EXTRACTOR"
		//- nameButton.extractRenderState(graphics, mouseX, mouseY, tickDelta);
		//# else
		//- nameButton.render(graphics, mouseX, mouseY, tickDelta);
		//# end

		if (expanded) {
			int curY = y + getBaseHeight();
			for (ConfigTreeEntry entry : subTrees) {
				//# if RENDERING == "GUI_GRAPHICS_EXTRACTOR_PURE"
				if (!hoverFound && graphics.mouseY() > curY) {
					hoverFound = true;
					entry.render(graphics, indent, curY, innerWidth, entryHeight, true);
				} else {
					entry.render(graphics, indent, curY, innerWidth, entryHeight, false);
				}
				//# else
				//- if (!hoverFound && mouseY > curY) {
				//- 	hoverFound = true;
				//- 	entry.render(graphics, indent, curY, innerWidth, entryHeight, mouseX, mouseY, true, tickDelta);
				//- } else {
				//- 	entry.render(graphics, indent, curY, innerWidth, entryHeight, mouseX, mouseY, false, tickDelta);
				//- }
				//# end
				curY += entry.getHeight();
			}
		}
	}

	/**
	 * Sets the status of whether this category is opened right now.
	 *
	 * @param open The status to set
	 */
	public void setOpen(boolean open) {
		if (this.open != open) {
			if (open) {
				nameButton.setMessage(
						nameButton.getOriginalMessage().copy().withStyle(style -> nameButton.getOriginalMessage().getStyle().withItalic(true))
				);
				//# if MC_VERSION_NUMBER >= 11700
				nameButton.setNarrationMessage(
						//# if MC_VERSION_NUMBER >= 11900
						Component.translatable(CATEGORY_OPEN_NARRATION_TEXT_KEY, nameButton.getOriginalMessage())
						//# else
						//- new TranslatableComponent(CATEGORY_OPEN_NARRATION_TEXT_KEY, nameButton.getOriginalMessage())
						//# end
				);
				//# end
				setExpanded(true);
			} else {
				nameButton.setMessage(
						nameButton.getOriginalMessage().copy().withStyle(style -> nameButton.getOriginalMessage().getStyle().withItalic(false))
				);
				//# if MC_VERSION_NUMBER >= 11700
				nameButton.setNarrationMessage(
						//# if MC_VERSION_NUMBER >= 11900
						Component.translatable(CATEGORY_NARRATION_TEXT_KEY, nameButton.getOriginalMessage())
						//# else
						//- new TranslatableComponent(CATEGORY_NARRATION_TEXT_KEY, nameButton.getOriginalMessage())
						//# end
				);
				//# end
			}
		}
		this.open = open;
	}

	/**
	 * Sets whether the subtrees are visible - opens the collapse.
	 *
	 * @param expanded Whether the subtrees are visible
	 */
	public void setExpanded(boolean expanded) {
		this.expanded = expanded;
		if (parent != null) {
			parent.entryHeightChanged(this);
		}
		if (expanded) {
			collapseButton.setMessage(COLLAPSE_TEXT);
		} else {
			collapseButton.setMessage(EXPAND_TEXT);
		}
		//# if MC_VERSION_NUMBER >= 11700
		updateCollapseButtonNarrationMessage();
		//# end
	}

	//# if MC_VERSION_NUMBER >= 11700
	private void updateCollapseButtonNarrationMessage() {
		if (expanded) {
			//# if MC_VERSION_NUMBER >= 11900
			collapseButton.setNarrationMessage(Component.translatable(
			//# else
			//- collapseButton.setNarrationMessage(new TranslatableComponent(
			//# end
					COLLAPSE_NARRATION_TEXT_KEY,
					nameButton.getMessage()
			));
		} else {
			//# if MC_VERSION_NUMBER >= 11900
			collapseButton.setNarrationMessage(Component.translatable(
			//# else
			//- collapseButton.setNarrationMessage(new TranslatableComponent(
			//# end
					EXPAND_NARRATION_TEXT_KEY,
					nameButton.getMessage()
			));
		}
	}
	//# end

	/**
	 * {@inheritDoc}
	 */
	@Override
	public int getHeight() {
		if (expanded) {
			return getBaseHeight() + getExpansionHeight();
		} else {
			return getBaseHeight();
		}
	}

	/**
	 * Gets the height of the unexpanded part of the entry.
	 *
	 * @return The base height
	 */
	public int getBaseHeight() {
		return CoatUtil.DOUBLE_MARGIN + nameButton.getHeight();
	}

	/**
	 * Gets the height of the subtrees.
	 *
	 * @return The expansion height
	 */
	public int getExpansionHeight() {
		int height = 0;
		for (ConfigTreeEntry child : subTrees) {
			height += child.getHeight();
		}
		return height;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public int getEntryWidth() {
		return parent.getEntryWidth() - 8 - CoatUtil.MARGIN;
	}
	/**
	 * {@inheritDoc}
	 */
	@Override
	public Collection<Message> getMessages() {
		List<Message> messages = subTrees.stream().flatMap(entry -> entry.getMessages().stream()).collect(Collectors.toList());
		messages.addAll(contentWidget.getMessages());
		return messages;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public List<GuiEventListener> children() {
		ArrayList<GuiEventListener> children = new ArrayList<>(subTrees.size() + 2);
		if (!subTrees.isEmpty()) {
			children.add(collapseButton);
		}
		children.add(nameButton);
		if (expanded) {
			children.addAll(subTrees);
		}
		return children;
	}

	public void addTemporaryTree(ConfigTreeEntry temporaryTreeEntry) {
		temporaryTreeEntry.setParent(this);
		subTrees.add(temporaryTreeEntry);
		parent.entryHeightChanged(this);
	}

	public boolean removeTemporaryTrees() {
		boolean changed = false;
		for (Iterator<ConfigTreeEntry> iterator = subTrees.iterator(); iterator.hasNext(); ) {
			ConfigTreeEntry subTree = iterator.next();
			if (subTree.isTemporary()) {
				iterator.remove();
			} else {
				changed |= subTree.removeTemporaryTrees();
			}
		}
		return changed;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void tick() {
		for (ConfigTreeEntry subTree : subTrees) {
			subTree.tick();
		}
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void focusLost() {
		setFocused(null);
	}

	//# if MC_VERSION_NUMBER >= 12104
	@Override
	public NarrationPriority narrationPriority(
			/*# if MC_VERSION_NUMBER >= 260400 */NarrationTrigger narrationTrigger/*# end */
	) {
		return NarrationPriority.NONE;
	}

	@Override
	public Collection<? extends NarratableEntry> getNarratables() {
		ArrayList<NarratableEntry> narratables = new ArrayList<>(subTrees.size() + 2);
		if (!subTrees.isEmpty()) {
			narratables.addAll(collapseButton.getNarratables());
		}
		narratables.addAll(nameButton.getNarratables());
		if (expanded) {
			subTrees.forEach(subTree -> narratables.addAll(subTree.getNarratables()));
		}
		return narratables;
	}

	@Override
	public void updateNarration(NarrationElementOutput output) {

	}
	//# elif MC_VERSION_NUMBER >= 11700
	//- @Override
	//- public NarrationPriority narrationPriority() {
	//- 	return CoatNarrationUtils.containerNarrationPriority(this);
	//- }

	//- @Override
	//- public void updateNarration(NarrationElementOutput output) {
	//- 	CoatNarrationUtils.containerUpdateNarration(this, output);
	//- }
	//# end
}
