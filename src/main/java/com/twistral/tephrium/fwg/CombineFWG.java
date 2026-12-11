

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


import com.twistral.tephrium.*;
import com.twistral.tephrium.prng.*;
import java.util.*;
import static com.twistral.tephrium.strings.TStringUtils.*;


/**
 * An FWG (fake word generator) designed to generate portmanteau (blend word) type words such
 * as brunch (breakfast + lunch), anklet (ankle + bracelet), cosplay (costume + roleplay) etc.
 */
public class CombineFWG {

    private final TRandomGenerator random;

    public CombineFWG(TRandomGenerator random) {
        this.random = Objects.requireNonNull(random, "random cant be null");
    }

    public CombineFWG() {
        this(new SplitMix64Random());
    }


    /*/////////////////////////////////////////////////////////////////*/
    /*///////////////////////////  METHODS  ///////////////////////////*/
    /*/////////////////////////////////////////////////////////////////*/


    /**
     * Generates a portmanteau word by taking the first pn characters of
     * prefixStr and the last sn characters of suffixStr. <br><br>
     *
     * Example inputs and outputs: <br>
     * - <b>"breakfast", 2, "lunch", 4</b> generates "brunch" <br>
     * - <b>"ankle", 3, "bracelet", 3</b> generates "anklet" <br>
     * - <b>"costume", 3, "roleplay", 4</b> generates "cosplay"
     *
     * @param prefixStr prefix string providing the leading segment
     * @param pn number of chars to take from prefixStr, must be in range [1, prefixStr.length()]
     * @param suffixStr suffix string providing the trailing segment
     * @param sn number of chars to take from suffixStr, must be in range [1, suffixStr.length()]
     * @return a combined portmanteau string of length "pn + sn"
     */
    public String generateFakeWord(String prefixStr, int pn, String suffixStr, int sn) {
        Objects.requireNonNull(prefixStr, "prefixStr cant be null");
        Objects.requireNonNull(suffixStr, "suffixStr cant be null");

        final int pLen = prefixStr.length(), sLen = suffixStr.length();

        if (pn <= 0 || pn > pLen) throw new TephriumException("Invalid pn value: %d", pn);
        if (sn <= 0 || sn > sLen) throw new TephriumException("Invalid sn value: %d", sn);

        final StringBuilder sb = new StringBuilder(pn + sn);
        sb.append(prefixStr, 0, pn);             // pn letters: prefixStr[0:pn]
        sb.append(suffixStr, sLen - sn, sLen);   // sn letters: suffixStr[end-sn:end]
        return sb.toString();
    }


    /**
     * Generates a portmanteau word by taking a random substring of prefixStr and suffixStr.
     *
     * @param prefixStr prefix string providing the leading segment
     * @param suffixStr suffix string providing the trailing segment
     * @return a combined portmanteau string
     */
    public String generateFakeWord(String prefixStr, String suffixStr) {
        Objects.requireNonNull(prefixStr, "prefixStr cant be null");
        Objects.requireNonNull(suffixStr, "suffixStr cant be null");

        int pn = this.random.nextInt(1, prefixStr.length() + 1);
        int sn = this.random.nextInt(1, suffixStr.length() + 1);
        return generateFakeWord(prefixStr, pn, suffixStr, sn);
    }


    /**
     * Picks two random words from the English corpus and generates a portmanteau word with them.
     *
     * @return a combined portmanteau string
     */
    public String generateFakeWord() {
        return generateFakeWord(randomWord(this.random), randomWord(this.random));
    }


    /**
     * Generates all possible portmanteau word combinations of prefixStr and suffixStr.
     *
     * @param prefixStr prefix string providing the leading segment
     * @param suffixStr suffix string providing the trailing segment
     * @return list of all portmanteau combinations
     */
    public List<String> generateAllCombinations(String prefixStr, String suffixStr) {
        Objects.requireNonNull(prefixStr, "prefixStr cant be null");
        Objects.requireNonNull(suffixStr, "suffixStr cant be null");

        final int pLen = prefixStr.length(), sLen = suffixStr.length();
        final List<String> result = new ArrayList<>(pLen * sLen);

        for (int pn = 1; pn <= pLen; pn++) {
            for (int sn = 1; sn <= sLen; sn++) {
                result.add(generateFakeWord(prefixStr, pn, suffixStr, sn));
            }
        }

        return result;
    }


}

