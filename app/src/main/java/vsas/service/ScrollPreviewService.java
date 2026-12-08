package vsas.service;

import vsas.model.Scroll;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ScrollPreviewService {
    private static final int TEXT_CHARS = 300;
    private static final int HEX_BYTES = 32;

    public String preview(Scroll scroll) {
        StringBuilder sb = new StringBuilder();
        sb.append("Name: ").append(scroll.getName()).append('\n');
        sb.append("ID: ").append(scroll.getScrollId()).append('\n');
        sb.append("Uploader: ").append(scroll.getUploaderId()).append('\n');
        sb.append("Upload date: ").append(scroll.getUploadDate()).append('\n');
        sb.append("Downloads: ").append(scroll.getDownloadCount()).append('\n');

        Path file = Path.of(scroll.getFilePath());
        if (!Files.isRegularFile(file)) {
            sb.append("Scroll file not found.");
            return sb.toString();
        }

        try {
            long size = Files.size(file);
            sb.append("Size: ").append(size).append(" bytes\n");
            byte[] bytes = readStart(file, TEXT_CHARS);

            if (isText(bytes)) {
                sb.append('\n').append(new String(bytes, StandardCharsets.UTF_8));
                if (size > TEXT_CHARS) {
                    sb.append("\n... (preview truncated)");
                }
            } else {
                int shown = Math.min(bytes.length, HEX_BYTES);
                sb.append("\nBinary content (first ").append(shown).append(" bytes):\n");
                for (int i = 0; i < shown; i++) {
                    sb.append(String.format("%02X ", bytes[i]));
                }
            }
        } catch (IOException e) {
            sb.append("Unable to read scroll file.");
        }
        return sb.toString();
    }

    private byte[] readStart(Path file, int max) throws IOException {
        try (InputStream in = Files.newInputStream(file)) {
            return in.readNBytes(max);
        }
    }

    boolean isText(byte[] bytes) {
        for (byte b : bytes) {
            int c = b & 0xFF;
            if (c < 0x09 || (c > 0x0D && c < 0x20)) {
                return false;
            }
        }
        return true;
    }
}