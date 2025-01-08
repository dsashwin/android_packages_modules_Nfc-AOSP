/*
 * Copyright (C) 2024 The Android Open Source Project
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
package com.android.nfc.emulator;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.nfc.cardemulation.HostNfcFService;
import android.nfc.cardemulation.PollingFrame;
import android.os.Bundle;
import android.util.Log;

import com.android.nfc.service.HceFService;
import com.android.nfc.service.PollingLoopService;

import java.util.List;

public class ObserveModeAndHceFEmulatorActivity extends PollingFrameEmulatorActivity {
    private static final String TAG = "ObserveModeAndHceFEmulatorActivity";


    @Override
    protected void onResume() {
        super.onResume();
        boolean result;

        result = mNfcFCardEmulation.setNfcid2ForService(
            HceFService.COMPONENT,
            "02FE010203040506"
        );
        Log.d(TAG, "mNfcFCardEmulation.registerSystemCodeForService " + result);
        
        result = mNfcFCardEmulation.registerSystemCodeForService(
            HceFService.COMPONENT,
            "4000"
        );
        Log.d(TAG, "mNfcFCardEmulation.setNfcid2ForService " + result);

        result = mNfcFCardEmulation.enableService(
            this,
            HceFService.COMPONENT
        );
        Log.d(TAG, "mNfcFCardEmulation.enableService " + result);
    }

    @Override
    public void onPause() {
        super.onPause();
        unregisterReceiver(mFieldStateReceiver);
        mNfcFCardEmulation.disableService(this);
    }
}
