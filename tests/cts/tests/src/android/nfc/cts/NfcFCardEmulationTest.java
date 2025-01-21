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

import java.util.ArrayList;
import java.util.List;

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
    private static final String SYSTEM_CODE_FROM_SERVICE = "System Code";
    private static final String SYSTEM_CODE_TO_REGISTER = "4000";
    private static final String TEST_NFC_ID_2 = "02FE000000000000";

    private INfcFCardEmulation mOldService;
    private TestNfcFCardEmulationService mEmulation;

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
        mEmulation = new TestNfcFCardEmulationService();
    }

    @After
    public void tearDown() throws Exception {
        if (!supportsHardware()) return;
        NfcFCardEmulation instance = NfcFCardEmulation.getInstance(mAdapter);
        FieldSetter.setField(instance,
                instance.getClass().getDeclaredField("sService"), mOldService);
    }

    final class TestNfcFCardEmulationService extends INfcFCardEmulation.Stub {
        private String systemCode = SYSTEM_CODE_FROM_SERVICE;
        private String nfcid2 = TEST_NFC_ID_2;

        @Override
        public String getSystemCodeForService(int userHandle, ComponentName service) {
            return systemCode;
        }

        @Override
        public boolean registerSystemCodeForService(int userHandle, ComponentName service,
            String systemCode) {
            this.systemCode = systemCode;
            return true;
        }

        @Override
        public boolean removeSystemCodeForService(int userHandle, ComponentName service) {
            systemCode = "";
            return true;
        }

        @Override
        public String getNfcid2ForService(int userHandle, ComponentName service) {
            return nfcid2;
        }

        @Override
        public boolean setNfcid2ForService(int userHandle, ComponentName service, String nfcid2) {
            this.nfcid2 = nfcid2;
            return true;
        }

        @Override
        public boolean enableNfcFForegroundService(ComponentName service) {
            return true;
        }

        @Override
        public boolean disableNfcFForegroundService() {
            return true;
        }

        @Override
        public List<NfcFServiceInfo> getNfcFServices(int userHandle) {
            return new ArrayList<NfcFServiceInfo>();
        }

        @Override
        public int getMaxNumOfRegisterableSystemCodes() {
            return 0;
        }
    }

    @Test
    public void getNonNullInstance() {
        NfcFCardEmulation instance = NfcFCardEmulation.getInstance(mAdapter);
        Assert.assertNotNull(instance);
    }

    @Test
    public void testGetSystemCodeForService() throws NoSuchFieldException, RemoteException {
        NfcFCardEmulation instance = createInstance();
        String result = instance.getSystemCodeForService(mService);
        Assert.assertEquals(result, SYSTEM_CODE_FROM_SERVICE);
    }

    @Test
    public void testRegisterCodeForService() throws NoSuchFieldException, RemoteException {
        NfcFCardEmulation instance = createInstance();
        boolean result = instance.registerSystemCodeForService(mService, SYSTEM_CODE_TO_REGISTER);
        Assert.assertTrue(result);
    }

    @Test
    public void testUnregisterSystemCodeForService() throws NoSuchFieldException, RemoteException {
        NfcFCardEmulation instance = createInstance();
        boolean result = instance.unregisterSystemCodeForService(mService);
        Assert.assertTrue(result);
    }

    @Test
    public void testGetNfcid2ForService() throws NoSuchFieldException, RemoteException {
        NfcFCardEmulation instance = createInstance();
        String result = instance.getNfcid2ForService(mService);
        Assert.assertEquals(result, TEST_NFC_ID_2);
    }

    @Test
    public void testSetNfcid2ForService() throws NoSuchFieldException, RemoteException {
        NfcFCardEmulation instance = createInstance();
        boolean result = instance.setNfcid2ForService(mService, TEST_NFC_ID_2);
        Assert.assertTrue(result);
    }

    @Test
    public void testEnableService() throws NoSuchFieldException, RemoteException {
        NfcFCardEmulation instance = createInstance();
        Activity activity = createAndResumeActivity();
        boolean result = instance.enableService(activity, mService);
        Assert.assertTrue(result);
    }

    @Test
    public void testDisableService() throws NoSuchFieldException, RemoteException {
        NfcFCardEmulation instance = createInstance();
        Activity activity = createAndResumeActivity();
        boolean result = instance.disableService(activity);
        Assert.assertTrue(result);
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

    private NfcFCardEmulation createInstance() throws NoSuchFieldException {
        NfcFCardEmulation instance = NfcFCardEmulation.getInstance(mAdapter);
        FieldSetter.setField(instance, instance.getClass().getDeclaredField("sService"),
            mEmulation);
        return instance;
    }
}
