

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


package com.twistral.tephrium.fwg;


import com.twistral.tephrium.prng.*;
import java.util.*;
import java.util.stream.*;
import static com.twistral.tephrium.strings.TStringUtils.*;


/**
 * Uses 3-grams ("chunks") to generate words. This FWG is one of the most reliable FWG's
 * out there as long as the frequency array is populated enough. <br>
 * <b>NOTE: A chunkified FWG's frequency array must be filled after object instantiation.</b><br>
 * <b>NOTE: this class is NOT thread safe since it uses an internal cache for candidate indices</b>
 */
public class ChunkifiedFWG {

    private final int[] frequencies;
    private final TRandomGenerator random;
    private final List<Integer> candidateIndexCache;

    public ChunkifiedFWG(TRandomGenerator random) {
        this.frequencies = new int[26*26*26]; // 26 letters * 3-gram chunks
        this.random = Objects.requireNonNull(random, "random cant be null");
        this.candidateIndexCache = new ArrayList<>(512);
    }

    public ChunkifiedFWG() {
        this(new SplitMix64Random());
    }


    /*//////////////////////////////////////////////////////////////////////*/
    /*///////////////////////////  FREQ FILLING  ///////////////////////////*/
    /*//////////////////////////////////////////////////////////////////////*/


    /**
     * Fills the internal frequency array using the English corpus.
     *
     * @return this for method chaining
     */
    public ChunkifiedFWG fillFrequenciesFromCorpus() {
        forEachCorpusWord(word -> recordWord3Grams(word));
        return this;
    }


    /**
     * Fills the internal frequency array with the given words.
     *
     * @param words a stream of words
     * @return this for method chaining
     */
    public ChunkifiedFWG fillFrequenciesFromWords(Stream<String> words) {
        words.forEach(word -> {
            if (word.length() >= 3) { // Word must be longer than 3 letters
                word = word.toLowerCase(Locale.ROOT);
                recordWord3Grams(word);
            }
        });

        return this;
    }


    /**
     * Fills the internal frequency array with the given words.
     *
     * @param words a list of words
     * @return this for method chaining
     */
    public ChunkifiedFWG fillFrequenciesFromWords(List<String> words) {
        words.forEach(word -> {
            if (word.length() >= 3) { // Word must be longer than 3 letters
                word = word.toLowerCase(Locale.ROOT);
                recordWord3Grams(word);
            }
        });

        return this;
    }


    /**
     * Fills the internal frequency array with the given words.
     *
     * @param words an array of words
     * @return this for method chaining
     */
    public ChunkifiedFWG fillFrequenciesFromWords(String[] words) {
        for (String word : words) {
            if (word.length() >= 3) { // Word must be longer than 3 letters
                word = word.toLowerCase(Locale.ROOT);
                recordWord3Grams(word);
            }
        }

        return this;
    }


    /**
     * Fills the internal frequency array with the given content string. This string is
     * expected to be extremely long and contain a lot of words inside it. Non-ascii and not
     * whitespace characters inside the String will be automatically ignored. So just get
     * some very long string from any source and pass it into this function. Ideally, this
     * string can be a public domain book content to generate words.
     *
     * @param content any string, preferably very long with a lot of words in it
     * @return this for method chaining
     */
    public ChunkifiedFWG fillFrequenciesFromString(String content) {
        final int contentLen = content.length();
        StringBuilder wordBuffer = new StringBuilder(64);

        for (int i = 0; i < contentLen; i++) {
            final char c = content.charAt(i);

            if (isAscii(c)) {
                wordBuffer.append(Character.toLowerCase(c));
            }
            else if (wordBuffer.length() > 0) {
                if (wordBuffer.length() >= 3) {
                    recordWord3Grams(wordBuffer.toString());
                }
                wordBuffer.setLength(0);
            }
        }

        if (wordBuffer.length() >= 3) {
            recordWord3Grams(wordBuffer.toString());
        }

        return this;
    }


    /**
     * Clears all previously recorded frequencies.
     *
     * @return this for method chaining
     */
    public ChunkifiedFWG clearFrequencies() {
        Arrays.fill(this.frequencies, 0);
        return this;
    }


    private void recordWord3Grams(String word) {
        // "hello" => "hel", "ell", "llo" 3-grams
        final int iterLimit = word.length() - 3;
        for (int i = 0; i <= iterLimit; i++) {
            final int ci = indexOfAsciiLower(word.charAt(i+0));
            final int cj = indexOfAsciiLower(word.charAt(i+1));
            final int ck = indexOfAsciiLower(word.charAt(i+2));
            if (ci == -1 || cj == -1 || ck == -1) continue; // skip non-ascii chars

            final int arri = (26*26) * ci + (26) * cj + ck;
            this.frequencies[arri] += 1;
        }
    }


    /*/////////////////////////////////////////////////////////////////*/
    /*///////////////////////////  METHODS  ///////////////////////////*/
    /*/////////////////////////////////////////////////////////////////*/


    /**
     * Generates and returns a fake word using the internal frequency array. Keep in mind
     * that if your frequency array is not big enough, this function can fail to generate
     * a fake word and simply return null. <br>
     *
     * For example, if you never use a word starting with the letter 's' to fill your frequency
     * array, your frequency array will have 0 frequency for all chunks that start with the
     * letter 's'. Later, if you try to generate a fake word starting with the letter 's', it
     * will try to generate it for rewindLimit amount of times, fail every single time and
     * at the end simply return null.
     *
     * @param length length of the generated fake word, returns empty string if less than 3
     * @param charStart the first character of the generated fake word
     * @param rewindLimit maximum number of generation attempts before giving up and returning null
     * @return the generated fake word, empty string if length is less than 3, or null if no
     *         valid word could be formed within rewindLimit amount of attempts
     */
    public String generateFakeWord(int length, char charStart, int rewindLimit) {
        if (length < 3) return "";

        if (!isAscii(charStart))
            charStart = getRandCharFrom(CS_ASCII_LOWER, this.random);

        if (isAsciiUpper(charStart))
            charStart = Character.toLowerCase(charStart);

        final char[] result = new char[length];
        final char[] outChunk = new char[3];
        final int iterCount = length - 3;

        int rewindCounter = 0;
        while (rewindCounter < rewindLimit) {
            if(!getRandomChunk(charStart, CNULL, outChunk)) {
                rewindCounter++;
                continue;
            }

            int resIndex = 0;
            result[resIndex++] = outChunk[0];
            result[resIndex++] = outChunk[1];
            result[resIndex++] = outChunk[2];

            boolean succeeded = true;
            for (int i = 0; i < iterCount; i++) {
                if(!getRandomChunk(outChunk[1], outChunk[2], outChunk)) {
                    rewindCounter++;
                    succeeded = false;
                    break;
                }
                result[resIndex++] = outChunk[2];
            }

            if (succeeded) {
                return new String(result);
            }
        }

        // Frequency table was insufficient, no word was generated
        return null;
    }


    public String generateFakeWord(int length, char charStart) {
        return generateFakeWord(length, charStart, 200);
    }


    public String generateFakeWord(int length) {
        return generateFakeWord(length, getRandCharFrom(CS_ASCII_LOWER, this.random), 200);
    }


    private boolean getRandomChunk(char c1, char c2, char[] outChunk) {
        this.candidateIndexCache.clear();
        int totalFreq = 0;

        final int fixedC1 = indexOfAsciiLower(c1);
        final int startI = (fixedC1 != -1) ? fixedC1 : 0;
        final int endI = (fixedC1 != -1) ? fixedC1 + 1 : 26;

        final int fixedC2 = indexOfAsciiLower(c2);
        final int startJ = (fixedC2 != -1) ? fixedC2 : 0;
        final int endJ = (fixedC2 != -1) ? fixedC2 + 1 : 26;

        for (int i = startI; i < endI; i++) {
            for (int j = startJ; j < endJ; j++) {
                for (int k = 0; k < 26; k++) {
                    final int arri = (26 * 26) * i + 26 * j + k;
                    final int freq = this.frequencies[arri];
                    if (freq > 0) {
                        totalFreq += freq;
                        this.candidateIndexCache.add(arri);
                    }
                }
            }
        }

        // No matching chunk was found
        if (totalFreq == 0)
            return false;

        int randFreq = random.nextInt(0, totalFreq);
        for (int curIndex : this.candidateIndexCache) {
            int curFreq = this.frequencies[curIndex];
            if (randFreq < curFreq) {
                // Matching chunk was found!
                outChunk[0] = CS_ASCII_LOWER.charAt(curIndex / (26 * 26));
                outChunk[1] = CS_ASCII_LOWER.charAt((curIndex / 26) % 26);
                outChunk[2] = CS_ASCII_LOWER.charAt(curIndex % 26);
                return true;
            }

            randFreq -= curFreq;
        }

        return false; // this line should be unreachable anyways
    }


}

