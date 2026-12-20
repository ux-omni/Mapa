package ux.omni.vanillalib.api.util;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * High-performance memory utilities inspired by Sodium.
 */
public class MemoryUtils {
    public static ByteBuffer allocate(int capacity) {
        return ByteBuffer.allocateDirect(capacity).order(ByteOrder.nativeOrder());
    }

    public static void copyMemory(ByteBuffer src, ByteBuffer dst) {
        src.flip();
        dst.put(src);
    }
}
