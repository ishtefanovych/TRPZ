package com.lab.text_editor.client;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;

/**
 * Визначення кодування текстового файлу: BOM (UTF-8, UTF-16), суворе декодування UTF-8,
 * інакше - windows-1251. Файл з нульовими байтами вважається нетекстовим.
 */
public final class EncodingDetector {
    private static final Charset WINDOWS_1251 = Charset.forName("windows-1251");

    private EncodingDetector() {
    }

    /** Результат: визначене кодування та розкодований текст. */
    public record Result(Charset charset, String text) {
    }

    /** Файл не є текстовим (виняток №1 сценарію «Відкрити текстовий файл»). */
    public static class NotTextFileException extends Exception {
        public NotTextFileException() {
            super("Файл не є текстовим");
        }
    }

    public static Result decode(byte[] data) throws NotTextFileException {
        if (startsWith(data, 0xEF, 0xBB, 0xBF)) {
            return new Result(StandardCharsets.UTF_8,
                    new String(data, 3, data.length - 3, StandardCharsets.UTF_8));
        }
        if (startsWith(data, 0xFF, 0xFE)) {
            return new Result(StandardCharsets.UTF_16LE,
                    new String(data, 2, data.length - 2, StandardCharsets.UTF_16LE));
        }
        if (startsWith(data, 0xFE, 0xFF)) {
            return new Result(StandardCharsets.UTF_16BE,
                    new String(data, 2, data.length - 2, StandardCharsets.UTF_16BE));
        }
        for (byte b : data) {
            if (b == 0) {
                throw new NotTextFileException();
            }
        }
        try {
            String text = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(data))
                    .toString();
            return new Result(StandardCharsets.UTF_8, text);
        } catch (CharacterCodingException e) {
            return new Result(WINDOWS_1251, new String(data, WINDOWS_1251));
        }
    }

    private static boolean startsWith(byte[] data, int... prefix) {
        if (data.length < prefix.length) {
            return false;
        }
        for (int i = 0; i < prefix.length; i++) {
            if ((data[i] & 0xFF) != prefix[i]) {
                return false;
            }
        }
        return true;
    }
}
