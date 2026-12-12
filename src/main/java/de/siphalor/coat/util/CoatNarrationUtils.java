package de.siphalor.coat.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
//- import net.minecraft.client.Minecraft;
//- import net.minecraft.client.gui.components.events.ContainerEventHandler;
//- import net.minecraft.client.gui.components.events.GuiEventListener;
//- import net.minecraft.client.gui.narration.NarratableEntry;
//- import net.minecraft.client.gui.narration.NarrationElementOutput;
import org.jetbrains.annotations.ApiStatus;

//- import java.util.Optional;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@ApiStatus.Internal
public class CoatNarrationUtils {
	//# if MC_VERSION_NUMBER >= 11700 && MC_VERSION_NUMBER <= 12103
	//- public static NarratableEntry.NarrationPriority containerNarrationPriority(ContainerEventHandler container) {
	//- 	Optional<GuiEventListener> hovered = container.getChildAt(getMouseX(), getMouseY());
	//- 	if (hovered.isPresent() && hovered.get() instanceof NarratableEntry) {
	//- 		return NarratableEntry.NarrationPriority.HOVERED;
	//- 	}
	//- 	GuiEventListener focused = container.getFocused();
	//- 	if (focused instanceof NarratableEntry) {
	//- 		return NarratableEntry.NarrationPriority.FOCUSED;
	//- 	}
	//- 	return NarratableEntry.NarrationPriority.NONE;
	//- }

	//- public static boolean containerUpdateNarration(
	//- 		ContainerEventHandler container,
	//- 		NarrationElementOutput narrationElementOutput
	//- ) {
	//- 	Optional<GuiEventListener> hovered = container.getChildAt(getMouseX(), getMouseY());
	//- 	if (hovered.isPresent() && hovered.get() instanceof NarratableEntry) {
	//- 		((NarratableEntry) hovered.get()).updateNarration(narrationElementOutput);
	//- 		return true;
	//- 	}
	//- 	GuiEventListener focused = container.getFocused();
	//- 	if (focused instanceof NarratableEntry) {
	//- 		((NarratableEntry) focused).updateNarration(narrationElementOutput);
	//- 		return true;
	//- 	}
	//- 	return false;
	//- }

	//- private static double getMouseX() {
	//- 	Minecraft minecraft = Minecraft.getInstance();
	//- 	return minecraft.mouseHandler.xpos() * minecraft.getWindow().getGuiScale();
	//- }

	//- private static double getMouseY() {
	//- 	Minecraft minecraft = Minecraft.getInstance();
	//- 	return minecraft.mouseHandler.ypos() * minecraft.getWindow().getGuiScale();
	//- }
	//# end
}
