package ux.omni.vanillalib.api.network;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class VarInt {
    public static int read(InputStream input) throws IOException {
        int out = 0;
        int bytes = 0;
        int in;
        do {
            in = input.read();
            if (in == -1) throw new IOException("End of stream while reading VarInt");
            out |= (in & 127) << bytes++ * 7;
            if (bytes > 5) throw new RuntimeException("VarInt too big");
        } while ((in & 128) == 128);
        return out;
    }

    public static void write(OutputStream output, int value) throws IOException {
        while ((value & -128) != 0) {
            output.write(value & 127 | 128);
            value >>>= 7;
        }
        output.write(value);
    }
}
