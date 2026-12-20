

// Copyright 2026 Oğuzhan Topaloğlu
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.


package com.twistral.tephrium.tests.colors;


import com.twistral.tephrium.*;
import com.twistral.tephrium.colors.*;
import com.twistral.tephrium.prng.*;
import com.twistral.tephrium.strings.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;


public class PaletteExporterTest {


    @Test
    @DisplayName("exportGPLTestExceptions")
    void exportGPLTestExceptions() {
        // exceptions wont be thrown, empty str will be returned
        assertDoesNotThrow(() -> {
            PaletteExporter.generateGPLFileContent();
            PaletteExporter.generateGPLFileContent(null);
        });
        assertEquals(PaletteExporter.generateGPLFileContent(), "");
        assertEquals(PaletteExporter.generateGPLFileContent(null), "");
        assertEquals(PaletteExporter.generateGPLFileContent(1), "");
        assertEquals(PaletteExporter.generateGPLFileContent(1, 2), "");
        assertEquals(PaletteExporter.generateGPLFileContent(1, 2, 3), "");
        assertEquals(PaletteExporter.generateGPLFileContent(1, 2, 3, 4), "");
        assertEquals(PaletteExporter.generateGPLFileContent(1, 2, 3, 4, 5), "");
        assertNotEquals(PaletteExporter.generateGPLFileContent(1, 2, 3, 4, 5, 6), "");

        // extra incomplete rgb values will be ignored
        assertEquals(
            PaletteExporter.generateGPLFileContent(20, 30, 50, 60, 81, 90),
            PaletteExporter.generateGPLFileContent(20, 30, 50, 60, 81, 90, 99)
        );
        assertEquals(
            PaletteExporter.generateGPLFileContent(20, 30, 50, 60, 81, 90),
            PaletteExporter.generateGPLFileContent(20, 30, 50, 60, 81, 90, 99, 72)
        );
        assertEquals(
            PaletteExporter.generateGPLFileContent(20, 30, 50, 1, 2, 3, 60, 81, 90),
            PaletteExporter.generateGPLFileContent(20, 30, 50, 1, 2, 3, 60, 81, 90, 99, 72)
        );
    }


    @Test
    @DisplayName("exportGPLTestContent")
    void exportGPLTestContent() {
        final SplitMix64Random rng = new SplitMix64Random();

        final int ITER_COUNT = 20;
        for (int unused = 0; unused < ITER_COUNT; unused++) {
            int r1 = rng.nextInt(0, 256), r2 = rng.nextInt(0, 256);
            int g1 = rng.nextInt(0, 256), g2 = rng.nextInt(0, 256);
            int b1 = rng.nextInt(0, 256), b2 = rng.nextInt(0, 256);

            String hex1 = TStringUtils.parseIntAsString(r1, 16)
                    + TStringUtils.parseIntAsString(g1, 16)
                    + TStringUtils.parseIntAsString(b1, 16);
            String hex2 = TStringUtils.parseIntAsString(r2, 16)
                    + TStringUtils.parseIntAsString(g2, 16)
                    + TStringUtils.parseIntAsString(b2, 16);

            String actual = PaletteExporter.generateGPLFileContent(r1, g1, b1, r2, g2, b2);
            String expected = "GIMP Palette\n" + "#Palette Name: ?\n" +
                    "#Description: Exported from Tephrium.\n" + "#Colors: 2 \n" +
                    r1 + "\t" + g1 + "\t" + b1 + "\t" + hex1 + "\n" +
                    r2 + "\t" + g2 + "\t" + b2 + "\t" + hex2;

            assertEquals(expected, actual);
            assertFalse(actual.endsWith("\n"));
        }
    }


    @Test
    @DisplayName("exportPDNTestExceptions")
    void exportPDNTestExceptions() {
        // exceptions wont be thrown, empty str will be returned
        assertDoesNotThrow(() -> {
            PaletteExporter.generatePDNFileContent();
            PaletteExporter.generatePDNFileContent(null);
        });
        assertEquals(PaletteExporter.generatePDNFileContent(), "");
        assertEquals(PaletteExporter.generatePDNFileContent(null), "");
        assertEquals(PaletteExporter.generatePDNFileContent(1), "");
        assertEquals(PaletteExporter.generatePDNFileContent(1, 2), "");
        assertEquals(PaletteExporter.generatePDNFileContent(1, 2, 3), "");
        assertEquals(PaletteExporter.generatePDNFileContent(1, 2, 3, 4), "");
        assertEquals(PaletteExporter.generatePDNFileContent(1, 2, 3, 4, 5), "");
        assertEquals(PaletteExporter.generatePDNFileContent(1, 2, 3, 4, 5, 6), "");
        assertEquals(PaletteExporter.generatePDNFileContent(1, 2, 3, 4, 5, 6, 7), "");
        assertNotEquals(PaletteExporter.generatePDNFileContent(1, 2, 3, 4, 5, 6, 7, 8), "");

        // extra incomplete rgba values will be ignored
        assertEquals(
            PaletteExporter.generatePDNFileContent(20, 30, 50, 51, 60, 81, 90, 91),
            PaletteExporter.generatePDNFileContent(20, 30, 50, 51, 60, 81, 90, 91, 99)
        );
        assertEquals(
            PaletteExporter.generatePDNFileContent(20, 30, 50, 51, 60, 81, 90, 91),
            PaletteExporter.generatePDNFileContent(20, 30, 50, 51, 60, 81, 90, 91, 99, 72)
        );
        assertEquals(
            PaletteExporter.generatePDNFileContent(20, 30, 50, 51, 1, 2, 3, 4, 60, 81, 90, 91),
            PaletteExporter.generatePDNFileContent(20, 30, 50, 51, 1, 2, 3, 4, 60, 81, 90, 91, 99, 72)
        );
    }


    @Test
    @DisplayName("exportPDNTestContent")
    void exportPDNTestContent() {
        final SplitMix64Random rng = new SplitMix64Random();

        final int ITER_COUNT = 20;
        for (int unused = 0; unused < ITER_COUNT; unused++) {
            int r1 = rng.nextInt(0, 256), r2 = rng.nextInt(0, 256);
            int g1 = rng.nextInt(0, 256), g2 = rng.nextInt(0, 256);
            int b1 = rng.nextInt(0, 256), b2 = rng.nextInt(0, 256);
            int a1 = rng.nextInt(0, 256), a2 = rng.nextInt(0, 256);

            String hex1 = TStringUtils.parseIntAsString(a1, 16)
                        + TStringUtils.parseIntAsString(r1, 16)
                        + TStringUtils.parseIntAsString(g1, 16)
                        + TStringUtils.parseIntAsString(b1, 16);
            String hex2 = TStringUtils.parseIntAsString(a2, 16)
                        + TStringUtils.parseIntAsString(r2, 16)
                        + TStringUtils.parseIntAsString(g2, 16)
                        + TStringUtils.parseIntAsString(b2, 16);

            String actual = PaletteExporter.generatePDNFileContent(r1, g1, b1, a1, r2, g2, b2, a2);
            String expected = "; paint.net Palette File\n" + hex1 + "\n" + hex2;

            assertEquals(expected, actual);
            assertFalse(actual.endsWith("\n"));
        }
    }


}

