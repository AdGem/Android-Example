package com.adgem.example

import android.os.Bundle
import android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
import androidx.appcompat.app.AppCompatActivity
import androidx.preference.PreferenceManager
import com.adgem.android.AdGem
import com.adgem.android.BuildConfig
import com.adgem.android.PlayerMetadata
import com.adgem.example.databinding.ActivityAdgemBinding
import java.util.UUID

class AdGemActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdgemBinding
    private val player by lazy { buildPlayer() }

    override fun onCreate(savedInstanceState: Bundle?) {
        window.setFlags(FLAG_LAYOUT_NO_LIMITS, FLAG_LAYOUT_NO_LIMITS)
        super.onCreate(savedInstanceState)

        binding = ActivityAdgemBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.adGemSdkVersionTextView.text =
            getString(R.string.adgem_version, BuildConfig.VERSION_NAME)

        binding.showOfferWallButton.setOnClickListener {
            AdGem.showOfferwall(this, player)
        }

        AdGem.prepare(player)
    }

    private fun buildPlayer(): PlayerMetadata {
        val playerIdKey = "PLAYER_ID"
        val sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)

        var playerId = sharedPreferences.getString(playerIdKey, null)
        if (playerId == null) {
            playerId = "${UUID.randomUUID()}"
            sharedPreferences.edit().putString(playerIdKey, playerId).apply()
        }

        return PlayerMetadata.Builder(playerId)
            .age(32)
            .createdAt("2018-11-10 18:39:45")
            .gender(PlayerMetadata.Gender.FEMALE)
            .iapTotalUsd(123f)
            .level(100)
            .placement(1000)
            .customField1("custom_field_1")
            .customField2("custom_field_2")
            .customField3("custom_field_3")
            .customField4("custom_field_4")
            .customField5("custom_field_5")
            .build()
    }
}
