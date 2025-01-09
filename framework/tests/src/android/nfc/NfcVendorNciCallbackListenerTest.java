package android.nfc;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.concurrent.Executor;

public class NfcVendorNciCallbackListenerTest {
    @Mock
    private INfcAdapter mINfcAdapter;
    @Mock
    private NfcAdapter.NfcVendorNciCallback mCallback;
    @Mock
    private Executor mExecutor;
    private NfcVendorNciCallbackListener mListener;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mListener = new NfcVendorNciCallbackListener(mINfcAdapter);
    }

    @Test
    public void testRegisterSingleCallback() throws RemoteException {
        mListener.register(mExecutor, mCallback);
        verify(mINfcAdapter).registerVendorExtensionCallback(mListener);
    }

    @Test
    public void testRegisterMultipleCallbacks() throws RemoteException {
        NfcAdapter.NfcVendorNciCallback anotherCallback = mock(
                NfcAdapter.NfcVendorNciCallback.class);
        Executor anotherExecutor = mock(Executor.class);
        mListener.register(mExecutor, mCallback);
        mListener.register(anotherExecutor, anotherCallback);

        verify(mINfcAdapter, times(1)).registerVendorExtensionCallback(mListener);
    }

    @Test
    public void testUnregisterSingleCallback() throws RemoteException {
        mListener.register(mExecutor, mCallback);
        mListener.unregister(mCallback);

        verify(mINfcAdapter).unregisterVendorExtensionCallback(mListener);
    }

    @Test
    public void testUnregisterOneOfMultipleCallbacks() throws RemoteException {
        NfcAdapter.NfcVendorNciCallback anotherCallback = mock(
                NfcAdapter.NfcVendorNciCallback.class);
        Executor anotherExecutor = mock(Executor.class);
        mListener.register(mExecutor, mCallback);
        mListener.register(anotherExecutor, anotherCallback);
        mListener.unregister(mCallback);

        verify(mINfcAdapter, never()).unregisterVendorExtensionCallback(mListener);
    }

    @Test
    public void testOnVendorResponseReceived() throws RemoteException {
        mListener.register(mExecutor, mCallback);
        byte[] payload = new byte[]{0x01, 0x02, 0x03};
        mListener.onVendorResponseReceived(1, 2, payload);

        ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
        verify(mExecutor).execute(runnableCaptor.capture());
        runnableCaptor.getValue().run();
        verify(mCallback).onVendorNciResponse(1, 2, payload);
    }

    @Test
    public void testOnVendorNotificationReceived() throws RemoteException {
        mListener.register(mExecutor, mCallback);
        byte[] payload = new byte[]{0x04, 0x05, 0x06};
        mListener.onVendorNotificationReceived(3, 4, payload);

        ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
        verify(mExecutor).execute(runnableCaptor.capture());
        runnableCaptor.getValue().run();
        verify(mCallback).onVendorNciNotification(3, 4, payload);
    }
}
