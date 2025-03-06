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

package android.nfc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.RemoteException;

import com.android.dx.mockito.inline.extended.ExtendedMockito;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

public class T4tNdefNfceeTest {
    @Mock
    private IT4tNdefNfcee mIT4tNdefNfcee;
    private T4tNdefNfcee mT4tNdefNfcee;
    private MockitoSession mStaticMockSession;

    @Before
    public void setUp() {
        mStaticMockSession = ExtendedMockito.mockitoSession()
                .mockStatic(Flags.class)
                .mockStatic(NfcAdapter.class)
                .strictness(Strictness.LENIENT)
                .startMocking();
        MockitoAnnotations.initMocks(this);
        when(NfcAdapter.getNdefNfceeService()).thenReturn(mIT4tNdefNfcee);
        mT4tNdefNfcee = T4tNdefNfcee.getInstance();
    }

    @After
    public void tearDown() {
        mStaticMockSession.finishMocking();
    }

    @Test
    public void testWriteData() throws RemoteException {
        int fileId = 1;
        byte[] data = "data".getBytes();
        when(NfcAdapter.getNdefNfceeService()).thenReturn(mIT4tNdefNfcee);
        when(mIT4tNdefNfcee.writeData(fileId, data)).thenReturn(1);

        mT4tNdefNfcee.writeData(fileId, data);
        verify(mIT4tNdefNfcee).writeData(fileId, data);
    }

    @Test
    public void testClearData() throws RemoteException {
        when(NfcAdapter.getNdefNfceeService()).thenReturn(mIT4tNdefNfcee);
        when(mIT4tNdefNfcee.clearNdefData()).thenReturn(1);

        mT4tNdefNfcee.clearData();
        verify(mIT4tNdefNfcee).clearNdefData();
    }
}
