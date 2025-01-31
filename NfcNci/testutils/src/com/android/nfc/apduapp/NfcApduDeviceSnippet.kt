package com.android.nfc.apduapp

import android.app.Instrumentation
import android.content.Intent
import androidx.test.platform.app.InstrumentationRegistry
import com.android.nfc.utils.NfcSnippet
import com.google.android.mobly.snippet.rpc.Rpc;

class NfcApduDeviceSnippet : NfcSnippet() {
  private val mActivity: BaseEmulatorActivity;

  @Rpc(description = "Start activity")
  fun startActivity(json: String) {
    val intent = Intent(Intent.ACTION_MAIN)
    intent.setClassName(InstrumentationRegistry.getInstrumentation().getTargetContext(),
                        MainActivity.class.getName())
    intent.putExtra("snoop_file", json)
    mActivity
      = InstrumentationRegistry.getInstrumentation().startActivitySync(intent) as MainActivity
  }
}