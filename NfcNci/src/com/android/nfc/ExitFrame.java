package com.android.nfc;

import java.util.Arrays;
import android.util.Log;
import java.util.HexFormat;

/** Class representing an exit frame for firmware autotransactions. */
public class ExitFrame {
    private final byte[] mData;
    private final boolean mAllowPrefixMatching;

    private final int mNfcTech;
    private final int mPowerState;
    private final byte[] mDataMask;

    public ExitFrame(String pollingLoopFilter) {
        Log.e("johnrjohn", "making exit frame for " + pollingLoopFilter);
        // Don't allow ?, otherwise the length is ambiguous
        if (pollingLoopFilter.contains("?")) {
            throw new IllegalArgumentException("Firmware exit frames don't support '?' in pattern.");
        }
        // If * is the last character, we can use this as a prefix
        if (pollingLoopFilter.indexOf('*') == pollingLoopFilter.length() - 1) {
            mAllowPrefixMatching = true;
            // Remove the * from the filter
            pollingLoopFilter = pollingLoopFilter.substring(0, pollingLoopFilter.length() - 1);

            // If we have an odd number of characters, append a . to match any character in this nibble
            if (pollingLoopFilter.length() % 2 != 0) {
                pollingLoopFilter += '.';
            }
        } else if (pollingLoopFilter.contains("*")) {
            throw new IllegalArgumentException("Firmware exit frames don't support '*' in middle of pattern.");
        } else {
            mAllowPrefixMatching = false;
        }

        if (pollingLoopFilter.length() % 2 != 0) {
            throw new IllegalArgumentException("Firmware exit frames must have an even number of characters,");
        }

        // Replace all '.' with 0 in the filter and mask. Otherwise set mask to F.
        char[] filterChars = pollingLoopFilter.toCharArray();
        char[] maskChars = new char[filterChars.length];
        for (int i = 0; i < filterChars.length; ++i) {
            if (filterChars[i] == '.') {
                filterChars[i] = '0';
                maskChars[i] = '0';
            } else {
                maskChars[i] = 'F';
            }
        }
        mData = HexFormat.of().parseHex(String.valueOf(filterChars));
        mDataMask = HexFormat.of().parseHex(String.valueOf(maskChars));

        mNfcTech = 0b00;
        mPowerState = 0b00111011;
    }

    public byte[] getData() {
        return mData;
    }

    public boolean isPrefixMatchingAllowed() {
        return mAllowPrefixMatching;
    }

    public int getNfcTech() {
        return mNfcTech;
    }

    public int getPowerState() {
        return mPowerState;
    }

    public byte[] getDataMask() {
        return mDataMask;
    }
}
