package dev.matswuuu.wada.util;

import lombok.experimental.UtilityClass;
import lombok.val;
import ru.cristalix.core.GlobalSerializers;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

@UtilityClass
public class GzipUtils {

    public boolean isGzipCompressed(byte[] data) {
        return data != null && data.length >= 2 &&
                (data[0] == (byte) 0x1f && data[1] == (byte) 0x8b);
    }

    public byte[] compress(byte[] data) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (GZIPOutputStream gzipOut = new GZIPOutputStream(out)) {
            gzipOut.write(data);
        }
        return out.toByteArray();
    }

    public byte[] decompress(byte[] compressed) throws IOException {
        ByteArrayInputStream in = new ByteArrayInputStream(compressed);
        try (GZIPInputStream gzipIn = new GZIPInputStream(in);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int len;
            while ((len = gzipIn.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
            return out.toByteArray();
        }
    }

    public byte[] jsonCompress(Object object) throws IOException {
        String json = GlobalSerializers.toJson(object);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        return compress(bytes);
    }

}