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

package android.nfc.cardemulation;

import static android.nfc.cardemulation.HostApduService.KEY_DATA;
import static android.nfc.cardemulation.HostApduService.KEY_POLLING_LOOP_FRAMES_BUNDLE;
import static android.nfc.cardemulation.HostApduService.MSG_COMMAND_APDU;
import static android.nfc.cardemulation.HostApduService.MSG_COMMAND_APDU_ACK;
import static android.nfc.cardemulation.HostApduService.MSG_DEACTIVATED;
import static android.nfc.cardemulation.HostApduService.MSG_POLLING_LOOP;
import static android.nfc.cardemulation.HostApduService.MSG_POLLING_LOOP_ACK;
import static android.nfc.cardemulation.HostApduService.MSG_RESPONSE_APDU;
import static android.nfc.cardemulation.HostApduService.MSG_RESPONSE_APDU_ACK;
import static android.nfc.cardemulation.HostApduService.MSG_UNHANDLED;

import android.annotation.Nullable;
import android.compat.annotation.UnsupportedAppUsage;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.os.Trace;
import android.util.Log;

import com.android.nfc.module.flags.Flags;

import java.util.ArrayList;

/**
 * @hide
 */
public final class HostApduServiceMsgHandler extends Handler {
    /**
     * @hide
     */
    private static final String TAG = "HostApduServMsgHandler";
    /**
     * @hide
     */
    private static final String EVENT_HCE_RESPONSE_APDU = "hce_response_apdu";
    /**
     * @hide
     */
    private HostApduService mHostApduService;

    /**
     * @hide
     */
    public HostApduServiceMsgHandler(HostApduService hostApduService) {
        this.mHostApduService = hostApduService;
    }

    @Override
    @UnsupportedAppUsage
    public void handleMessage(@Nullable Message msg) {
        switch (msg.what) {
            case MSG_COMMAND_APDU:
                Bundle dataBundle = msg.getData();
                if (dataBundle == null) {
                    return;
                }
                if (mHostApduService.getNfcService() == null) {
                    mHostApduService.setNfcService(
                            msg.replyTo);
                }

                byte[] apdu = dataBundle.getByteArray(KEY_DATA);
                if (apdu != null) {
                    byte[] responseApdu = mHostApduService.processCommandApdu(apdu, null);

                    if (Flags.nfcHceLatencyEvents()) {
                        try {
                            Message ackMsg = Message.obtain(null, MSG_COMMAND_APDU_ACK);
                            ackMsg.arg1 = msg.arg1;
                            ackMsg.replyTo = mHostApduService.getMessenger();
                            msg.replyTo.send(ackMsg);
                        } catch (RemoteException e) {
                            Log.e(TAG, "Failed to acknowledge MSG_COMMAND_APDU", e);
                        }
                    }

                    if (responseApdu != null) {
                        if (mHostApduService.getNfcService() == null) {
                            Log.e(TAG, "Response not sent; service was deactivated.");
                            return;
                        }

                        Message responseMsg = Message.obtain(null, MSG_RESPONSE_APDU);

                        int ackCookie = 0;
                        if (Flags.nfcHceLatencyEvents()) {
                            ackCookie = mHostApduService.generateApduAckCookie();
                            msg.arg1 = ackCookie;
                            Trace.beginAsyncSection(EVENT_HCE_RESPONSE_APDU, ackCookie);
                        }

                        Bundle responseBundle = new Bundle();
                        responseBundle.putByteArray(KEY_DATA, responseApdu);
                        responseMsg.setData(responseBundle);
                        responseMsg.replyTo = mHostApduService.getMessenger();
                        try {
                            mHostApduService.getNfcService().send(responseMsg);
                        } catch (RemoteException e) {
                            if (Flags.nfcHceLatencyEvents()) {
                                Trace.endAsyncSection(EVENT_HCE_RESPONSE_APDU, ackCookie);
                            }
                            Log.e(TAG, "Response not sent; RemoteException calling into " +
                                    "NfcService.");
                        }
                    }
                } else {
                    Log.e(TAG, "Received MSG_COMMAND_APDU without data.");
                }
                break;
            case MSG_RESPONSE_APDU:
                if (mHostApduService.getNfcService() == null) {
                    Log.e(TAG, "Response not sent; service was deactivated.");
                    return;
                }

                try {
                    msg.replyTo = mHostApduService.getMessenger();
                    mHostApduService.getNfcService().send(msg);
                } catch (RemoteException e) {
                    Log.e(TAG, "RemoteException calling into NfcService.");
                }
                break;
            case MSG_RESPONSE_APDU_ACK:
                Trace.endAsyncSection(EVENT_HCE_RESPONSE_APDU, msg.arg1);
                Log.e(TAG, "Received response apdu ack for " + msg.arg1);
                break;
            case MSG_DEACTIVATED:
                // Make sure we won't call into NfcService again
                mHostApduService.setNfcService(null);
                mHostApduService.onDeactivated(msg.arg1);
                break;
            case MSG_UNHANDLED:
                if (mHostApduService.getNfcService() == null) {
                    Log.e(TAG, "notifyUnhandled not sent; service was deactivated.");
                    return;
                }
                try {
                    msg.replyTo = mHostApduService.getMessenger();
                    mHostApduService.getNfcService().send(msg);
                } catch (RemoteException e) {
                    Log.e(TAG, "RemoteException calling into NfcService.");
                }
                break;
            case MSG_POLLING_LOOP:
                if (android.nfc.Flags.nfcReadPollingLoop()) {
                    ArrayList<PollingFrame> pollingFrames =
                            msg.getData().getParcelableArrayList(
                                    KEY_POLLING_LOOP_FRAMES_BUNDLE, PollingFrame.class);
                    mHostApduService.processPollingFrames(pollingFrames);

                    if (Flags.nfcHceLatencyEvents()) {
                        try {
                            Message ackMsg = Message.obtain(null, MSG_POLLING_LOOP_ACK);
                            ackMsg.arg1 = msg.arg1;
                            ackMsg.replyTo = mHostApduService.getMessenger();
                            msg.replyTo.send(ackMsg);
                        } catch (RemoteException e) {
                            Log.e(TAG, "Failed to acknowledge MSG_POLLING_LOOP", e);
                        }
                    }
                }
                break;
            default:
                super.handleMessage(msg);
        }
    }
}
