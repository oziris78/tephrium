
// Copyright 2024-2026 Oğuzhan Topaloğlu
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



package com.twistral.tephrium.__tests;


import com.twistral.tephrium.fwg.ChunkifiedFWG;
import com.twistral.tephrium.fwg.FrommatFWG;
import com.twistral.tephrium.prng.JavaSplittableRandom;
import com.twistral.tephrium.prng.SplitMix64Random;
import com.twistral.tephrium.strings.TStringUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;


public class FWGTests {


    @Test
    @DisplayName("englishCorpusTest")
    void englishCorpusTest() {
        SplitMix64Random rand = new SplitMix64Random();
        final char[] chrarr = TStringUtils.CS_ASCII_LOWER.toCharArray();
        for (char c : chrarr)
            for (int i = 0; i < 100_000; i++)
                assertEquals(TStringUtils.randomWord(c, rand).charAt(0), c);

        for (int i = 0; i < 100_000; i++)
            assertDoesNotThrow(() -> TStringUtils.randomWord(rand));

    }


    @Test
    @DisplayName("chunkifiedFWGTest")
    void chunkifiedFwgTest() {
        ChunkifiedFWG fwg = new ChunkifiedFWG();
        SplitMix64Random rand = new SplitMix64Random();

        for (int i = 0; i < 500_000; i++) {
            final int len = rand.nextInt(3, 30);
            String fw = fwg.generateFakeWord(len);
            // The default corpus must always be large enough!
            assertNotEquals(fw, null);
            // The given length must be correct
            assertEquals(fw.length(), len);
        }

        final char[] chrarr = TStringUtils.CS_ASCII_LOWER.toCharArray();
        for(char c : chrarr) {
            for (int i = 0; i < 20_000; i++) {
                final int len = rand.nextInt(3, 30);
                assertTrue(fwg.generateFakeWord(len, c).startsWith(String.valueOf(c)));
            }
        }
    }


    @Test
    @DisplayName("chunkifiedFWGTest2")
    void chunkifiedFwgTest2() {
        String[] words = new String[] {
                "aXbc", "aexa", "akgx", "akex", "aaax", "  alkdfghklandf", " addefkoe"
        };

        String bookContent = "aXbc aexa akgx akex !!aaax!! alkdfghklandf addefkoe 168484651651123651126531###@!!'";

        ChunkifiedFWG fwg1 = new ChunkifiedFWG().fillFrequenciesFromWords(words);
        ChunkifiedFWG fwg2 = new ChunkifiedFWG(new JavaSplittableRandom())
                .fillFrequenciesFromString(bookContent);

        for (int i = 0; i < 100_000; i++) {
            // The letter 'u' doesnt exist in either one of them
            assertEquals(fwg1.generateFakeWord(20, 'u'), null);
            assertEquals(fwg2.generateFakeWord(20, 'u'), null);
        }
    }


    @Test
    @DisplayName("frommatFWGTest")
    void frommatFWGTest() {
        FrommatFWG fwg = new FrommatFWG("!!![!][aa][al][au][vl][vu]");
        for (int i = 0; i < 100_000; i++) {
            String fw = fwg.generateFakeWord();
            assertEquals(fw.charAt(0), '!');
            assertEquals(fw.charAt(1), '[');
            assertEquals(fw.charAt(2), ']');

            assertEquals(fw.length(), 8);
        }
    }


    @Test
    @DisplayName("gibberishFWGTest")
    void gibberishFWGTest() {
        SplitMix64Random rand = new SplitMix64Random();

        for (int i = 0; i < 100_000; i++) {
            // Length test
            final int len = rand.nextInt(1, 1000);
            assertEquals(TStringUtils.gibberish(len).length(), len);

            // All lowercase
            String s1 = TStringUtils.gibberish(50, 0f);
            assertEquals(s1, s1.toLowerCase());

            // All uppercase
            String s2 = TStringUtils.gibberish(50, 1f);
            assertEquals(s2, s2.toUpperCase());
        }

    }


}
