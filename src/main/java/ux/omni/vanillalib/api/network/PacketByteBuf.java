package ux.omni.vanillalib.api.network;

import ux.omni.vanillalib.api.resources.Identifier;
import ux.omni.vanillalib.api.world.BlockPos;
import ux.omni.vanillalib.api.world.ChunkPos;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Modern-style PacketByteBuf inspired by FriendlyByteBuf from 1.20.5+
 * Adapted to work with BTA's DataStreams while maintaining a modern API.
 */
public class PacketByteBuf {
    private final DataInputStream input;
    private final DataOutputStream output;
    private final ByteArrayOutputStream byteStream;

    public PacketByteBuf(byte[] data) {
        this.input = new DataInputStream(new ByteArrayInputStream(data));
        this.output = null;
        this.byteStream = null;
    }

    private PacketByteBuf(ByteArrayOutputStream os) {
        this.input = null;
        this.byteStream = os;
        this.output = new DataOutputStream(os);
    }

    public static PacketByteBuf create() {
        return new PacketByteBuf(new ByteArrayOutputStream());
    }

    // Modern VarInt support
    public void writeVarInt(int i) {
        try { VarInt.write(output, i); } catch (IOException e) { throw new RuntimeException(e); }
    }

    public int readVarInt() {
        try { return VarInt.read(input); } catch (IOException e) { throw new RuntimeException(e); }
    }

    // Standard types
    public void writeInt(int i) { try { output.writeInt(i); } catch (IOException e) { throw new RuntimeException(e); } }
    public int readInt() { try { return input.readInt(); } catch (IOException e) { throw new RuntimeException(e); } }

    public void writeLong(long l) { try { output.writeLong(l); } catch (IOException e) { throw new RuntimeException(e); } }
    public long readLong() { try { return input.readLong(); } catch (IOException e) { throw new RuntimeException(e); } }

    public void writeFloat(float f) { try { output.writeFloat(f); } catch (IOException e) { throw new RuntimeException(e); } }
    public float readFloat() { try { return input.readFloat(); } catch (IOException e) { throw new RuntimeException(e); } }

    public void writeBoolean(boolean b) { try { output.writeBoolean(b); } catch (IOException e) { throw new RuntimeException(e); } }
    public boolean readBoolean() { try { return input.readBoolean(); } catch (IOException e) { throw new RuntimeException(e); } }

    // Strings (using VarInt for length like modern MC)
    public void writeUtf(String s) {
        try {
            byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
            writeVarInt(bytes.length);
            output.write(bytes);
        } catch (IOException e) { throw new RuntimeException(e); }
    }

    public String readUtf() {
        try {
            int len = readVarInt();
            byte[] bytes = new byte[len];
            input.readFully(bytes);
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (IOException e) { throw new RuntimeException(e); }
    }

    // Minecraft types
    public void writeIdentifier(Identifier id) {
        writeUtf(id.toString());
    }

    public Identifier readIdentifier() {
        return Identifier.of(readUtf());
    }

    public void writeBlockPos(BlockPos pos) {
        writeLong(pos.asLong());
    }

    public BlockPos readBlockPos() {
        return BlockPos.of(readLong());
    }

    public void writeChunkPos(ChunkPos pos) {
        writeLong(pos.pack());
    }

    public ChunkPos readChunkPos() {
        return ChunkPos.unpack(readLong());
    }

    public void writeUUID(UUID uuid) {
        writeLong(uuid.getMostSignificantBits());
        writeLong(uuid.getLeastSignificantBits());
    }

    public UUID readUUID() {
        return new UUID(readLong(), readLong());
    }

    public void writeVector3f(Vector3f vec) {
        writeFloat(vec.x());
        writeFloat(vec.y());
        writeFloat(vec.z());
    }

    public Vector3f readVector3f() {
        return new Vector3f(readFloat(), readFloat(), readFloat());
    }

    public void writeQuaternion(Quaternionf q) {
        writeFloat(q.x());
        writeFloat(q.y());
        writeFloat(q.z());
        writeFloat(q.w());
    }

    public Quaternionf readQuaternion() {
        return new Quaternionf(readFloat(), readFloat(), readFloat(), readFloat());
    }

    public byte[] array() {
        return byteStream != null ? byteStream.toByteArray() : new byte[0];
    }
}
