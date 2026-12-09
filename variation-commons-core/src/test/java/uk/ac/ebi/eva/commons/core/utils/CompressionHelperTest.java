/*
 * Copyright 2026 EMBL - European Bioinformatics Institute
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package uk.ac.ebi.eva.commons.core.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.GZIPOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CompressionHelperTest {

    private static final String VCF_LINE = "20\t60343\trs527639301\tG\tA\t100\tPASS\tAC=1;AF=0.0002;AN=5008\tGT\t0|0\t0|1";

    @Test
    public void gzipThenGunzipReturnsOriginalText() throws IOException {
        assertEquals(VCF_LINE, CompressionHelper.gunzip(CompressionHelper.gzip(VCF_LINE)));
    }

    @Test
    public void gunzipEmptyText() throws IOException {
        assertEquals("", CompressionHelper.gunzip(CompressionHelper.gzip("")));
    }

    @Test
    public void gunzipTextLongerThanReadBuffer() throws IOException {
        String text = VCF_LINE.repeat(1000);
        assertEquals(text, CompressionHelper.gunzip(CompressionHelper.gzip(text)));
    }

    @Test
    public void gunzipMultiByteUtf8Text() throws IOException {
        // Odd number of single byte characters first so that 2 and 3 byte characters straddle every 1024 byte boundary
        String text = "x" + "é€ñ漢字".repeat(500);
        assertEquals(text, CompressionHelper.gunzip(CompressionHelper.gzip(text)));
        assertEquals(text, CompressionHelper.gunzip(gzipWithJdk(text)));
    }

    @Test
    public void uncompressFile(@TempDir Path tempDir) throws IOException {
        String text = VCF_LINE.repeat(1000);
        File compressed = tempDir.resolve("input.vcf.gz").toFile();
        try (FileOutputStream outputStream = new FileOutputStream(compressed)) {
            outputStream.write(gzipWithJdk(text));
        }
        File uncompressed = tempDir.resolve("output.vcf").toFile();

        CompressionHelper.uncompress(compressed.getAbsolutePath(), uncompressed);

        assertEquals(text, Files.readString(uncompressed.toPath(), StandardCharsets.UTF_8));
    }

    private static byte[] gzipWithJdk(String text) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try (GZIPOutputStream gzipOutputStream = new GZIPOutputStream(byteArrayOutputStream)) {
            gzipOutputStream.write(text.getBytes(StandardCharsets.UTF_8));
        }
        return byteArrayOutputStream.toByteArray();
    }
}
