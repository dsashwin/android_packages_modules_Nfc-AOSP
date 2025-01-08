/*
 * Copyright (C) 2025 The Android Open Source Project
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
import android.nfc.cardemulation.HostNfcFService;
import android.os.Bundle;
import android.util.Log;

import com.android.nfc.utils.HceUtils;

public abstract class HceFService extends HostNfcFService {
    private static final String TAG = "HceFService";
    public static final ComponentName COMPONENT =
            new ComponentName("com.android.nfc.emulator", HceFService.class.getName());

    public abstract ComponentName getComponent();

    /** Initializes the service */
    public HceFService() {}

    /** Called when service is deactivated */
    @Override
    public void onDeactivated(int arg0) {
        Log.d(TAG, "onDeactivated");
    }

    /**
     * Implementation of processNfcFPacket. Verifies correct packet command is received and sends
     * response. Triggers onPacketSequenceComplete if all packets are received.
     */
    @Override
    public byte[] processNfcFPacket(byte[] arg0, Bundle arg1) {
        Log.d(TAG, "processNfcFPacket called: " + HceUtils.getHexBytes("", arg0));
        return null;
    }
}
