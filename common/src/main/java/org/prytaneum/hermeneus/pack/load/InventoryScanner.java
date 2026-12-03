package org.prytaneum.hermeneus.pack.load;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.TreeMap;
import java.util.stream.Stream;

import org.prytaneum.hermeneus.pack.PackInventory;

final class InventoryScanner {

    private InventoryScanner() {
    }

    static PackInventory scan(Path root) throws IOException {
        var counts = new TreeMap<String, Integer>();

        try (Stream<Path> files = Files.walk(root)) {
            files.filter(Files::isRegularFile)
                .map(root::relativize)
                .filter(relative -> relative.getNameCount() > 1)
                .forEach(relative -> counts.merge(relative.getName(0).toString(), 1, Integer::sum));
        }

        return new PackInventory(counts);
    }
}
