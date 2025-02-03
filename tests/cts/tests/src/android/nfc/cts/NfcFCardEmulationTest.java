package android.nfc.cts;

import static org.junit.Assume.assumeTrue;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.nfc.INfcFCardEmulation;
import android.nfc.NfcAdapter;
import android.nfc.cardemulation.*;
import android.os.RemoteException;

import androidx.test.InstrumentationRegistry;
import androidx.test.core.app.ApplicationProvider;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.mockito.internal.util.reflection.FieldReader;
import org.mockito.internal.util.reflection.FieldSetter;

@RunWith(JUnit4.class)
public class NfcFCardEmulationTest {
    private NfcAdapter mAdapter;
    private static final ComponentName mService =
        new ComponentName("android.nfc.cts", "android.nfc.cts.CtsMyHostApduService");

    private INfcFCardEmulation mOldService;

    private boolean supportsHardware() {
        final PackageManager pm = InstrumentationRegistry.getContext().getPackageManager();
        return pm.hasSystemFeature(PackageManager.FEATURE_NFC_HOST_CARD_EMULATION_NFCF);
    }

    @Before
    public void setUp() throws NoSuchFieldException, RemoteException {
        assumeTrue(supportsHardware());
        Context mContext = InstrumentationRegistry.getContext();
        mAdapter = NfcAdapter.getDefaultAdapter(mContext);
        Assert.assertNotNull(mAdapter);

        NfcFCardEmulation instance = NfcFCardEmulation.getInstance(mAdapter);
        FieldReader serviceField = new FieldReader(instance,
                instance.getClass().getDeclaredField("sService"));
        mOldService = (INfcFCardEmulation) serviceField.read();
    }

    @After
    public void tearDown() throws Exception {
        if (!supportsHardware()) return;
        NfcFCardEmulation instance = NfcFCardEmulation.getInstance(mAdapter);
        FieldSetter.setField(instance,
                instance.getClass().getDeclaredField("sService"), mOldService);
    }

    @Test
    public void getNonNullInstance() {
        NfcFCardEmulation instance = NfcFCardEmulation.getInstance(mAdapter);
        Assert.assertNotNull(instance);
    }

    @Test
    public void testRegisterAndUnregisterSystemCodeForService() throws RemoteException {
        NfcFCardEmulation instance = getInstance();
        String code = "System Code";

        // Register system code
        Assert.assertTrue(instance.registerSystemCodeForService(mService, code));
        Assert.assertEquals(instance.getSystemCodeForService(mService), code);

        // Unregister system code
        Assert.assertTrue(instance.unregisterSystemCodeForService(mService));
        Assert.assertNull(instance.getSystemCodeForService(mService));
    }

    @Test
    public void testSetAndGetNfcid2ForService() throws RemoteException {
        NfcFCardEmulation instance = getInstance();
        String testNfcid2 = "02FE000000000000";

        Assert.assertTrue(instance.setNfcid2ForService(mService, testNfcid2));
        Assert.assertEquals(instance.getNfcid2ForService(mService), testNfcid2);
    }

    @Test
    public void testEnableAndDisableService() throws RemoteException {
        NfcFCardEmulation instance = getInstance();
        Activity activity = createAndResumeActivity();

        Assert.assertTrue(instance.enableService(activity, mService));
        Assert.assertTrue(instance.disableService(activity));
    }

    private Activity createAndResumeActivity() {
        Intent intent
            = new Intent(ApplicationProvider.getApplicationContext(),
                NfcFCardEmulationActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Activity activity = InstrumentationRegistry.getInstrumentation().startActivitySync(intent);
        InstrumentationRegistry.getInstrumentation().callActivityOnResume(activity);
        return activity;
    }

    private NfcFCardEmulation getInstance() {
        return NfcFCardEmulation.getInstance(mAdapter);
    }
}
