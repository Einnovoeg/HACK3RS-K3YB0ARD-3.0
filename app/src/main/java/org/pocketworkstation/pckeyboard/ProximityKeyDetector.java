/*
 * Copyright (C) 2010 Google Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */

package org.pocketworkstation.pckeyboard;

import org.pocketworkstation.pckeyboard.Keyboard.Key;

import java.util.Arrays;

/**
 * Finds the key under a tap, with near-miss help.
 *
 * A touch point may land in a gap, between two keys, or on the wrong key
 * when a finger slips. This detector first looks for a key that truly
 * contains the point. If none does, it falls back to the closest key
 * inside a small radius (the proximity threshold). That radius is owned
 * by Keyboard and is recomputed whenever key sizes change, so the
 * near-miss area always matches the current key geometry.
 *
 * The detector also builds the list of nearby codes, in nearest-first
 * order, which the IME uses for automatic correction. Only printable
 * keys (code &gt; 32) take part, so modifiers never win a correction.
 */
class ProximityKeyDetector extends KeyDetector {
    private static final int MAX_NEARBY_KEYS = 12;

    // working area
    private int[] mDistances = new int[MAX_NEARBY_KEYS];

    /**
     * Applies the "Tap precision" setting to the keyboard's near-miss radius.
     * 0 = only the key under the finger counts, 1 = the keyboard's own radius,
     * 2 = a wider radius that takes the nearest key for a shaky tap.
     */
    private static int toleranceThresholdSquare(int baseSquare) {
        final int tolerance = LatinIME.sKeyboardSettings == null
                ? 1 : LatinIME.sKeyboardSettings.tapTolerance;
        if (tolerance <= 0) return 0;
        if (tolerance == 1) return baseSquare;
        final int base = (int) Math.sqrt(baseSquare);
        final int wider = base * 8 / 5;
        return wider * wider;
    }

    @Override
    protected int getMaxNearbyKeys() {
        return MAX_NEARBY_KEYS;
    }

    @Override
    public int getKeyIndexAndNearbyCodes(int x, int y, int[] allKeys) {
        final Key[] keys = getKeys();
        final int touchX = getTouchX(x);
        final int touchY = getTouchY(y);
        int primaryIndex = LatinKeyboardBaseView.NOT_A_KEY;
        int closestKey = LatinKeyboardBaseView.NOT_A_KEY;
        final int thresholdSquare = toleranceThresholdSquare(
                mKeyboard.getProximityThresholdSquare());
        int closestKeyDist = thresholdSquare + 1;
        int[] distances = mDistances;
        Arrays.fill(distances, Integer.MAX_VALUE);
        int [] nearestKeyIndices = mKeyboard.getNearestKeys(touchX, touchY);
        final int keyCount = nearestKeyIndices.length;
        for (int i = 0; i < keyCount; i++) {
            final Key key = keys[nearestKeyIndices[i]];
            int dist = 0;
            boolean isInside = key.isInside(touchX, touchY);
            if (isInside) {
                primaryIndex = nearestKeyIndices[i];
            }

            if (((mProximityCorrectOn
                    && (dist = key.squaredDistanceFrom(touchX, touchY)) < thresholdSquare)
                    || isInside)
                    && key.codes[0] > 32) {
                // Find insertion point
                final int nCodes = key.codes.length;
                if (dist < closestKeyDist) {
                    closestKeyDist = dist;
                    closestKey = nearestKeyIndices[i];
                }

                if (allKeys == null) continue;

                for (int j = 0; j < distances.length; j++) {
                    if (distances[j] > dist) {
                        // Make space for nCodes codes
                        System.arraycopy(distances, j, distances, j + nCodes,
                                distances.length - j - nCodes);
                        System.arraycopy(allKeys, j, allKeys, j + nCodes,
                                allKeys.length - j - nCodes);
                        System.arraycopy(key.codes, 0, allKeys, j, nCodes);
                        Arrays.fill(distances, j, j + nCodes, dist);
                        break;
                    }
                }
            }
        }
        // If no key truly contains the point, fall back to the closest
        // nearby key. NOT_A_KEY after this means the touch is far from
        // every key and must be ignored.
        if (primaryIndex == LatinKeyboardBaseView.NOT_A_KEY) {
            primaryIndex = closestKey;
        }
        return primaryIndex;
    }
}
