/*
 * Copyright (C) 2014 The Android Open Source Project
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
package com.android.nfc.service;

import android.content.ComponentName;
import android.content.Intent;
import android.nfc.cardemulation.HostNfcFService;
import android.os.Bundle;
import android.util.Log;

import com.android.nfc.utils.CommandApdu;
import com.android.nfc.utils.HceUtils;

import java.util.Arrays;

public abstract class HceFService extends HostNfcFService {
    private static final String TAG = "HceFService";
    public static final ComponentName COMPONENT =
            new ComponentName(
                    "com.android.nfc.emulator", HceFService.class.getName());

    // Intent action that's received when complete packet sequence is received from an HCE-F service.
    public static final String ACTION_PACKET_SEQUENCE_COMPLETE =
            "com.android.nfc.service.ACTION_PACKET_SEQUENCE_COMPLETE";
    public static final String EXTRA_COMPONENT = "component";
    public static final String EXTRA_DURATION = "duration";

    protected static final int STATE_IDLE = 0;
    protected static final int STATE_IN_PROGRESS = 1;
    protected static final int STATE_FAILED = 2;

    // Variables below only used on main thread
    CommandApdu[] mCommandPackets = null;
    String[] mResponsePackets = null;
    int mPacketIndex = 0;
    int mState = STATE_IDLE;
    long mStartTime;

    public abstract ComponentName getComponent();

    /**
     * Initializes the service
     *
     * @param commandPackets - list of expected command packets
     * @param responsePackets - corresponding list of response packets to send
     */
    public HceFService(CommandApdu[] commandPackets, String[] responsePackets) {
        mCommandPackets = commandPackets;
        mResponsePackets = responsePackets;
    }

    /** Called when service is deactivated */
    @Override
    public void onDeactivated(int arg0) {
        Log.d(TAG, "onDeactivated");
        mPacketIndex = 0;
        mState = STATE_IDLE;
    }

    /** Callback when entire apdu sequence is successfully completed. */
    public void onPacketSequenceComplete() {
        Intent completionIntent = new Intent(ACTION_PACKET_SEQUENCE_COMPLETE);
        completionIntent.putExtra(EXTRA_COMPONENT, getComponent());
        completionIntent.putExtra(EXTRA_DURATION, System.currentTimeMillis() - mStartTime);
        sendBroadcast(completionIntent);
        Log.d(TAG, "Successful packet sequence. Sent broadcast");
    }

    /**
     * Implementation of processNfcFPacket. Verifies correct packet command is received and sends
     * response. Triggers onPacketSequenceComplete if all packets are received.
     */
    @Override
    public byte[] processNfcFPacket(byte[] arg0, Bundle arg1) {
        Log.d(TAG, "processNfcFPacket called: " + HceUtils.getHexBytes("", arg0));
        if (mState == STATE_FAILED) {
            // Don't accept any more packets until deactivated
            return null;
        }

        if (mState == STATE_IDLE) {
            mState = STATE_IN_PROGRESS;
            mStartTime = System.currentTimeMillis();
        }

        if (mPacketIndex >= mCommandPackets.length) {
            // Skip all packets which aren't supposed to reach us
            return null;
        }

        do {
            if (!mCommandPackets[mPacketIndex].isReachable()) {
                mPacketIndex++;
            } else {
                break;
            }
        } while (mPacketIndex < mCommandPackets.length);

        if (mPacketIndex >= mCommandPackets.length) {
            Log.d(TAG, "Ignoring command packet; protocol complete.");
            // Ignore new packets after completion
            return null;
        } else {

            if (!Arrays.equals(
                    HceUtils.hexStringToBytes(mCommandPackets[mPacketIndex].getApdu()), arg0)) {
                Log.d(
                        TAG,
                        "Unexpected command packet. Got: "
                                + HceUtils.getHexBytes("", arg0)
                                + ", "
                                + "expected: "
                                + mCommandPackets[mPacketIndex].getApdu());
                return null;
            } else {
                // Send corresponding response packet
                byte[] responsePacket = HceUtils.hexStringToBytes(mResponsePackets[mPacketIndex]);
                mPacketIndex++;
                if (mPacketIndex == mCommandPackets.length) {
                    onPacketSequenceComplete();
                }
                return responsePacket;
            }
        }
    }
}
