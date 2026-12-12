package de.siphalor.coat.list.entry;

import com.google.common.collect.ImmutableList;
//- import com.mojang.blaze3d.systems.RenderSystem;
//- import com.mojang.blaze3d.vertex.PoseStack;
import de.siphalor.coat.Coat;
import de.siphalor.coat.handler.Message;
import de.siphalor.coat.input.ConfigInput;
import de.siphalor.coat.list.complex.ConfigListWidget;
//- import de.siphalor.coat.util.CoatNarrationUtils;
import de.siphalor.coat.util.CoatUtil;
import lombok.Getter;
import lombok.Setter;
//- import net.minecraft.client.gui.GuiGraphics;
//- import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
//- import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationTrigger;
//- import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
//- import net.minecraft.network.chat.TextComponent;
import net.minecraft.resources.Identifier;
//- import net.minecraft.network.chat.TranslatableComponent;
//- import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class ConfigListEntry<V> extends ConfigContainerCompoundEntry {
	//# if MC_VERSION_NUMBER >= 12111
	private static final Identifier HANDLE_TEXTURE = Identifier.parse("container/creative_inventory/scroller");
	//# elif MC_VERSION_NUMBER >= 12100
	//- private static final ResourceLocation HANDLE_TEXTURE = ResourceLocation.parse("container/creative_inventory/scroller");
	//# elif MC_VERSION_NUMBER >= 12002
	//- private static final ResourceLocation HANDLE_TEXTURE = new ResourceLocation("container/creative_inventory/scroller");
	//# else
	//- private static final ResourceLocation HANDLE_TEXTURE = new ResourceLocation("textures/gui/container/creative_inventory/tabs.png");
	//# end
	//# if MC_VERSION_NUMBER >= 11900
	private static final Component DELETE_BUTTON_TEXT = Component.literal("x");
	private static final String DELETE_NARRATION_TEXT_KEY = Coat.MOD_ID + ".list.delete.narration";
	private static final Component DELETE_NARRATION_TEXT = Component.translatable(DELETE_NARRATION_TEXT_KEY);
	//# else
	//- private static final Component DELETE_BUTTON_TEXT = new TextComponent("x");
	//- private static final String DELETE_NARRATION_TEXT_KEY = Coat.MOD_ID + ".list.delete.narration";
	//- private static final Component DELETE_NARRATION_TEXT = new TranslatableComponent(DELETE_NARRATION_TEXT_KEY);
	//# end

	private final ConfigInput<V> input;
	private final Button deleteWidget;
	@Setter
	@Getter
	private boolean dragFollow;
	private boolean hovered;

	public ConfigListEntry(ConfigInput<V> input) {
		this.input = input;
		//# if MC_VERSION_NUMBER >= 11903
		deleteWidget = Button.builder(DELETE_BUTTON_TEXT, button -> this.deleteClicked())
				.createNarration(defaultNarration -> Component.translatable("gui.narrate.button", DELETE_NARRATION_TEXT))
				.size(20, 20).build();
		//# else
		//- deleteWidget = new Button(0, 0, 20, 20, DELETE_BUTTON_TEXT, button -> this.deleteClicked());
		//# end
	}

	private void deleteClicked() {
		if (parent instanceof ConfigListWidget) {
			//noinspection unchecked
			((ConfigListWidget<V>) parent).removeEntry(this);
		}
	}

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
	//# else
	//- public void render(PoseStack graphics, int x, int y, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta) {
	//- 	super.render(graphics, x, y, entryWidth, entryHeight, mouseX, mouseY, hovered, tickDelta);
	//# end
		this.hovered = hovered;

		//# if RENDERING == "GUI_GRAPHICS_EXTRACTOR_PURE"
		if (isDragFollow()) {
			y = graphics.mouseY() - entryHeight / 2;
		}
		//# elif RENDERING == "GUI_GRAPHICS_EXTRACTOR"
		//- if (isDragFollow()) {
		//- 	y = mouseY - entryHeight / 2;
		//- }
		//# elif RENDERING == "GUI_GRAPHICS"
		//- if (isDragFollow()) {
		//- 	y = mouseY - entryHeight / 2;
		//- }
		//# else
		//- if (isDragFollow()) {
		//- 	y = mouseY - entryHeight / 2;
		//- }
		//# end

		//# if RENDERING == "GUI_GRAPHICS"
		//- //# if MC_VERSION_NUMBER < 12002
		//- CoatUtil.drawTexture(graphics, HANDLE_TEXTURE, x, y + 2, 232, 0, 12, 15);
		//- //# else
		//- CoatUtil.drawTexture(graphics, HANDLE_TEXTURE, x, y + 2, 12, 15);
		//- //# end
		//# elif RENDERING == "POSE_STACK"
		//- CoatUtil.setShaderTexture(HANDLE_TEXTURE);
		//- blit(graphics, x, y + 2, 232, 0, 12, 15);
		//# end
		//# if RENDERING == "GUI_GRAPHICS_EXTRACTOR_PURE"
		input.render(graphics, x + 12 + CoatUtil.MARGIN, y, entryWidth - 32 - CoatUtil.DOUBLE_MARGIN, entryHeight, hovered);
		//# else
		//- input.render(graphics, x + 12 + CoatUtil.MARGIN, y, entryWidth - 32 - CoatUtil.DOUBLE_MARGIN, entryHeight, mouseX, mouseY, hovered, tickDelta);
		//# end
		//# if MC_VERSION_NUMBER >= 11903
		deleteWidget.setPosition(x + entryWidth - 20, y);
		//# else
		//- deleteWidget.x = x + entryWidth - 20;
		//- deleteWidget.y = y;
		//# end

		//# if RENDERING == "GUI_GRAPHICS_EXTRACTOR_PURE"
		deleteWidget.extractRenderState(graphics);
		//# elif RENDERING == "GUI_GRAPHICS_EXTRACTOR"
		//- deleteWidget.extractRenderState(graphics, mouseX, mouseY, tickDelta);
		//# else
		//- deleteWidget.render(graphics, mouseX, mouseY, tickDelta);
		//# end
	}

	@Override
	public int getHeight() {
		return input.getHeight() + CoatUtil.DOUBLE_MARGIN;
	}

	@Override
	public void tick() {
		input.tickConfigInput();
	}

	public V getValue() {
		return input.getValue();
	}

	@Override
	public Collection<Message> getMessages() {
		return Collections.emptyList();
	}

	@Override
	public int getEntryWidth() {
		return parent.getEntryWidth();
	}

	@Override
	public List<? extends GuiEventListener> children() {
		return ImmutableList.of(input, deleteWidget);
	}

	//# if MC_VERSION_NUMBER >= 12104
	@Override
	public Collection<? extends NarratableEntry> getNarratables() {
		List<NarratableEntry> narratables = new ArrayList<>();
		narratables.add(this);
		narratables.addAll(input.getNarratables());
		narratables.addAll(deleteWidget.getNarratables());
		return narratables;
	}

	//# if MC_VERSION_NUMBER >= 260400
	@Override
	public NarrationPriority narrationPriority(NarrationTrigger narrationTrigger) {
		return NarrationPriority.of(false, hovered, narrationTrigger);
	}
	//# else
	//- @Override
	//- public NarrationPriority narrationPriority() {
	//- 	return hovered ? NarrationPriority.HOVERED : NarrationPriority.NONE;
	//- }
	//# end
	//# elif MC_VERSION_NUMBER >= 11700
	//- @Override
	//- public NarrationPriority narrationPriority() {
		//- NarrationPriority priority = CoatNarrationUtils.containerNarrationPriority(this);
		//- if (priority != NarrationPriority.NONE) {
		//- 	return priority;
		//- }
		//- return hovered ? NarrationPriority.HOVERED : NarrationPriority.NONE;
	//- }

	//- @Override
	//- public void updateNarration(NarrationElementOutput output) {
		//- if (CoatNarrationUtils.containerUpdateNarration(this, output)) {
		//- 	return;
		//- }
		//- super.updateNarration(output);
	//- }
	//# end
}
