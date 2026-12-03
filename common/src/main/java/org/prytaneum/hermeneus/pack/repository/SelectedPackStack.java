package org.prytaneum.hermeneus.pack.repository;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;

import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.pack.BedrockPack;
import org.prytaneum.hermeneus.pack.load.BedrockPackLoader;
import org.prytaneum.hermeneus.pack.load.PackStack;
import org.prytaneum.hermeneus.pack.vanilla.VanillaBase;
import org.prytaneum.hermeneus.pack.vanilla.VanillaRelease;
import org.prytaneum.hermeneus.settings.PackSettings;

public final class SelectedPackStack {

    private SelectedPackStack() {
    }

    public static PackStack open(Path gameDirectory, VanillaRelease release, Collection<String> selectedIds) {
        var selections = new ArrayList<PackStack.Selection>();

        vanillaBase(gameDirectory, release)
            .ifPresent(base -> selections.add(new PackStack.Selection(base, null)));

        selectedIds.stream()
            .map(BedrockPacks::find)
            .flatMap(Optional::stream)
            .forEach(pack -> selections.add(
                new PackStack.Selection(pack, PackSettings.load(gameDirectory, pack).subpack()))
            );

        Constants.LOG.info("Opening Bedrock pack stack, lowest first: {}", selections.stream()
            .map(SelectedPackStack::describe)
            .collect(Collectors.joining(", ")));

        return PackStack.open(selections);
    }

    private static Optional<BedrockPack> vanillaBase(Path gameDirectory, VanillaRelease release) {
        Optional<Path> folder = VanillaBase.installed(gameDirectory, release);

        if (folder.isEmpty()) {
            Constants.LOG.warn("Bedrock vanilla base {} isn't installed, packs will be incomplete", release.version());
            return Optional.empty();
        }

        try {
            Optional<BedrockPack> base = BedrockPackLoader.load(folder.get());

            if (base.isEmpty()) {
                Constants.LOG.warn("No Bedrock pack in vanilla base {}", folder.get());
            }

            return base;
        } catch (IOException | RuntimeException e) {
            Constants.LOG.warn("Failed to read Bedrock vanilla base {}", folder.get(), e);
            return Optional.empty();
        }
    }

    private static String describe(PackStack.Selection selection) {
        String subpack = selection.subpack();
        return subpack == null ? selection.pack().name() : selection.pack().name() + " [" + subpack + "]";
    }
}
