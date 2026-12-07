package design.inherent.cooking_the_book;

import design.inherent.reform.minecraft.client.ClientEditingWorkflow;
import design.inherent.reform.minecraft.client.ClientForm;
import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Compile-only proof that the selected shared workflow accepts a real owned form. */
final class ConfigurationApiContract {
    static ClientEditingWorkflow open(Screen parent, ClientForm form) {
        return ClientEditingWorkflow.open(parent, Component.literal("Cooking: The Book"), List.of(form));
    }
}
