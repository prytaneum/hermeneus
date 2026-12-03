package org.prytaneum.hermeneus.client.render;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.Identifier;
import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.pack.load.PackStack;

/**
 * Uploads Bedrock PNG textures on first use, keyed by their pack path without the extension. Render thread only.
 */
public final class BedrockTextures implements AutoCloseable {

    private static final int MAX_FILE_BYTES = 16 * 1024 * 1024;
    private static final int MAX_DIMENSION = 8192;
    private static final int PNG_IHDR_WIDTH_OFFSET = 16;
    private static final int PNG_IHDR_END = 24;
    private static final String NAMESPACE_PATH = "bedrock/";

    private final PackStack stack;
    private final Map<String, Identifier> loaded = new HashMap<>();

    public BedrockTextures(PackStack stack) {
        this.stack = stack;
    }

    public Identifier get(String path) {
        Identifier id = loaded.get(path);

        if (id == null) {
            id = upload(path);
            loaded.put(path, id);
        }

        return id;
    }

    @Override
    public void close() {
        var textures = Minecraft.getInstance().getTextureManager();

        for (Identifier id : loaded.values()) {
            if (!id.equals(MissingTextureAtlasSprite.getLocation())) {
                textures.release(id);
            }
        }

        loaded.clear();
    }

    private Identifier upload(String path) {
        Identifier id = Identifier.tryBuild(Constants.MOD_ID, NAMESPACE_PATH + path);

        if (id == null) {
            Constants.LOG.warn("Bedrock texture path '{}' is not a valid identifier, using the missing texture", path);
            return MissingTextureAtlasSprite.getLocation();
        }

        try {
            NativeImage image = read(path);
            Minecraft.getInstance().getTextureManager()
                .register(id, new DynamicTexture(id::toString, image));
            return id;
        } catch (IOException | RuntimeException e) {
            Constants.LOG.warn("Could not load Bedrock texture '{}', using the missing texture", path, e);
            return MissingTextureAtlasSprite.getLocation();
        }
    }

    private NativeImage read(String path) throws IOException {
        Path file = stack.find(path, List.of("png"))
            .orElseThrow(() -> new IOException("no PNG file in the selected packs"));

        if (Files.size(file) > MAX_FILE_BYTES) {
            throw new IOException("file is larger than " + MAX_FILE_BYTES + " bytes");
        }

        byte[] bytes = Files.readAllBytes(file);

        if (bytes.length < PNG_IHDR_END) {
            throw new IOException("not a PNG file");
        }

        var header = ByteBuffer.wrap(bytes);
        int width = header.getInt(PNG_IHDR_WIDTH_OFFSET);
        int height = header.getInt(PNG_IHDR_WIDTH_OFFSET + Integer.BYTES);

        if (width < 1 || height < 1 || width > MAX_DIMENSION || height > MAX_DIMENSION) {
            throw new IOException("unsupported image size " + width + "x" + height);
        }

        return NativeImage.read(bytes);
    }
}
