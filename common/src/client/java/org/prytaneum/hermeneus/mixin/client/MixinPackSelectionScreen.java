package org.prytaneum.hermeneus.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.prytaneum.hermeneus.client.settings.PackSettingsScreen;
import org.prytaneum.hermeneus.pack.BedrockPack;
import org.prytaneum.hermeneus.pack.repository.BedrockPacks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PackSelectionScreen.class)
public abstract class MixinPackSelectionScreen extends Screen {

    @Unique
    private @Nullable Button hermeneus$button;

    @Unique
    private @Nullable BedrockPack hermeneus$pack;

    private MixinPackSelectionScreen(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/layouts/HeaderAndFooterLayout;visitWidgets(Ljava/util/function/Consumer;)V"))
    private void hermeneus$addButton(CallbackInfo info, @Local(ordinal = 1) LinearLayout footer) {
        hermeneus$button = footer.addChild(Button.builder(Component.literal("Pack Settings"),
            button -> {
                if (hermeneus$pack != null) {
                    minecraft.gui.setScreen(PackSettingsScreen.create(this, hermeneus$pack));
                }
            }).build());
        hermeneus$button.active = false;
        footer.visitWidgets(widget -> widget.setWidth(100));
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void hermeneus$updateButton(CallbackInfo info) {
        if (getFocused() instanceof TransferableSelectionList list
            && list.getSelected() instanceof TransferableSelectionList.PackEntry entry) {
            hermeneus$pack = BedrockPacks.find(entry.getPackId()).orElse(null);
        }
        if (hermeneus$button != null) {
            hermeneus$button.active = hermeneus$pack != null && hermeneus$pack.isConfigurable();
        }
    }
}
