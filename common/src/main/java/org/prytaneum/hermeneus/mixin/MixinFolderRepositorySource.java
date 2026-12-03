package org.prytaneum.hermeneus.mixin;

import java.nio.file.Path;
import java.util.function.Consumer;

import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.minecraft.server.packs.repository.Pack;
import org.prytaneum.hermeneus.pack.repository.BedrockRepositorySource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FolderRepositorySource.class)
public class MixinFolderRepositorySource {

    @Shadow
    @Final
    private Path folder;

    @Shadow
    @Final
    private PackType packType;

    @Inject(method = "loadPacks", at = @At("TAIL"))
    private void hermeneus$loadBedrockPacks(Consumer<Pack> result, CallbackInfo info) {
        if (packType == PackType.CLIENT_RESOURCES) {
            new BedrockRepositorySource(folder).loadPacks(result);
        }
    }
}
