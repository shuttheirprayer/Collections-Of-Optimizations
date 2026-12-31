package com.misanthropy.collections_of_optimizations.core;

import com.misanthropy.collections_of_optimizations.CoOConfig;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.zip.CRC32;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

public final class PixelPacker {

    public static final long LARGEST = 64L << 20;

    private static final Logger LOGGER = LogManager.getLogger("collections_of_optimizations");
    private static final boolean VERIFY = Boolean.getBoolean("coo.verifySpritePixels");
    private static final long SMALLEST = 4096L;
    private static final int CALM_TICKS = 400;
    private static final long KEEP_NANOS = 15_000_000_000L;
    private static final AtomicInteger READ_AGAIN = new AtomicInteger();
    private static final AtomicLong READ_AGAIN_BYTES = new AtomicLong();
    private static final ThreadLocal<byte[]> BUFFER = ThreadLocal.withInitial(() -> new byte[1 << 16]);

    private static volatile boolean loading = true;
    private static Thread worker;
    private static boolean done;
    private static int calm;
    private static int reported;

    private record Waiting(PackedPixels image, long address, long since) {
    }

    private PixelPacker() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(PixelPacker::onClientTick);
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getOverlay() != null) {
            loading = true;
            done = false;
            calm = 0;
            return;
        }
        loading = false;
        if (done || !CoOConfig.vanillaPackSpritePixels || ++calm < CALM_TICKS || worker != null && worker.isAlive()) {
            return;
        }
        done = true;
        List<TextureAtlas> atlases = new ArrayList<>();
        for (AbstractTexture texture : minecraft.getTextureManager().byPath.values()) {
            if (texture instanceof TextureAtlas atlas) {
                atlases.add(atlas);
            }
        }
        worker = new Thread(() -> packAll(atlases), "CoO sprite pixels");
        worker.setDaemon(true);
        worker.setPriority(Thread.MIN_PRIORITY);
        worker.start();
    }

    private static void packAll(List<TextureAtlas> atlases) {
        ArrayDeque<Waiting> waiting = new ArrayDeque<>();
        long begin = System.nanoTime();
        long before = 0L;
        long after = 0L;
        int count = 0;
        try {
            for (TextureAtlas atlas : atlases) {
                Collection<TextureAtlasSprite> sprites = atlas.texturesByName.values();
                for (TextureAtlasSprite sprite : sprites) {
                    SpriteContents contents = sprite.contents();
                    if (contents.animatedTexture != null) {
                        continue;
                    }
                    NativeImage[] levels = contents.byMipLevel;
                    for (int i = -1; i < levels.length; i++) {
                        NativeImage image = i < 0 ? contents.getOriginalImage() : levels[i];
                        if (loading || !CoOConfig.vanillaPackSpritePixels) {
                            return;
                        }
                        long size = (long) image.getWidth() * image.getHeight() * image.format().components();
                        if (size < SMALLEST) {
                            continue;
                        }
                        PackedPixels packed = (PackedPixels) (Object) image;
                        long address = packed.coo$pack();
                        if (address != 0L) {
                            waiting.add(new Waiting(packed, address, System.nanoTime()));
                            count++;
                            before += size;
                            after += packed.coo$packedLength();
                        }
                        release(waiting, false);
                    }
                }
            }
            LOGGER.info("Packed the pixels of {} sprites from {} MB to {} MB in {} ms", count, before >> 20, after >> 20, (System.nanoTime() - begin) / 1_000_000L);
        } catch (Throwable t) {
            LOGGER.error("Could not pack the sprite pixels", t);
        } finally {
            release(waiting, true);
        }
        int again = READ_AGAIN.get();
        if (again != reported) {
            reported = again;
            LOGGER.info("{} packed sprites were read again, {} MB", again, READ_AGAIN_BYTES.get() >> 20);
        }
    }

    private static void release(ArrayDeque<Waiting> waiting, boolean all) {
        while (!waiting.isEmpty()) {
            Waiting first = waiting.peek();
            long left = KEEP_NANOS - (System.nanoTime() - first.since());
            if (left > 0L) {
                if (!all) {
                    return;
                }
                try {
                    Thread.sleep(left / 1_000_000L + 1L);
                } catch (InterruptedException e) {
                    return;
                }
                continue;
            }
            waiting.remove();
            if (!first.image().coo$release(first.address())) {
                LOGGER.debug("A sprite was painted while it was packed, it stays unpacked");
            }
        }
    }

    public static void readAgain(long size) {
        READ_AGAIN.incrementAndGet();
        READ_AGAIN_BYTES.addAndGet(size);
    }

    public static void free(long address, boolean stb) {
        if (stb) {
            STBImage.nstbi_image_free(address);
        } else {
            MemoryUtil.nmemFree(address);
        }
    }

    public static int checksum(long address, int size) {
        CRC32 crc = new CRC32();
        crc.update(MemoryUtil.memByteBuffer(address, size));
        return (int) crc.getValue();
    }

    public static byte[] deflate(long address, int size, int checksum) {
        Deflater deflater = new Deflater(Deflater.BEST_SPEED, true);
        try {
            deflater.setInput(MemoryUtil.memByteBuffer(address, size));
            deflater.finish();
            byte[] buffer = BUFFER.get();
            int length = 0;
            while (!deflater.finished()) {
                if (length == buffer.length) {
                    buffer = java.util.Arrays.copyOf(buffer, buffer.length * 2);
                    BUFFER.set(buffer);
                }
                length += deflater.deflate(buffer, length, buffer.length - length);
                if (length > size / 4 * 3) {
                    return null;
                }
            }
            byte[] packed = java.util.Arrays.copyOf(buffer, length);
            if (VERIFY) {
                long copy = MemoryUtil.nmemAllocChecked(size);
                boolean same = inflate(packed, copy, size) && checksum(copy, size) == checksum;
                MemoryUtil.nmemFree(copy);
                if (!same) {
                    LOGGER.error("Packed sprite pixels differ, {} bytes", size);
                    return null;
                }
            }
            return packed;
        } finally {
            deflater.end();
        }
    }

    public static boolean inflate(byte[] packed, long address, int size) {
        Inflater inflater = new Inflater(true);
        try {
            inflater.setInput(packed);
            ByteBuffer target = MemoryUtil.memByteBuffer(address, size);
            while (target.hasRemaining()) {
                if (inflater.inflate(target) == 0) {
                    return false;
                }
            }
            return true;
        } catch (DataFormatException e) {
            return false;
        } finally {
            inflater.end();
        }
    }
}
