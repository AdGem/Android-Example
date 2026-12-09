package com.adgem.example

import android.app.Application
import android.util.Log
import android.widget.Toast
import com.adgem.android.AdGem
import com.adgem.android.AdGemEvent
import com.adgem.android.AdGemEventListener

class ExampleApplication : Application(), AdGemEventListener {
    override fun onCreate() {
        super.onCreate()
        AdGem.configure(this, APP_ID, this)
    }

    override fun onOfferwallEvent(event: AdGemEvent) {
        Log.i(TAG, event.toString())
        when (event) {
            is AdGemEvent.OfferwallClosed -> showMessage(getString(R.string.offer_wall_closed_hint))
            is AdGemEvent.OfferwallFailed -> showMessage(
                getString(R.string.offer_wall_failed, event.error.kind.name, event.error.message)
            )
            else -> Unit
        }
    }

    private fun showMessage(text: String) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val APP_ID = "282"
        private const val TAG = "AdGemExample"
    }
}
