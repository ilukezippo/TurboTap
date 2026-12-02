package com.ilukezippo.turbotap

import android.app.Activity
import android.app.AlertDialog
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var tvServiceStatus: TextView
    private lateinit var btnAccessibility: Button
    private lateinit var tvRestricted: TextView
    private lateinit var btnAppInfo: Button
    private lateinit var btnShow: Button
    private lateinit var tvUpdate: TextView
    private var loading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvServiceStatus = findViewById(R.id.tvServiceStatus)
        btnAccessibility = findViewById(R.id.btnAccessibility)
        tvRestricted = findViewById(R.id.tvRestricted)
        btnAppInfo = findViewById(R.id.btnAppInfo)
        btnShow = findViewById(R.id.btnShow)
        tvUpdate = findViewById(R.id.tvUpdate)

        val sbCps = findViewById<SeekBar>(R.id.sbCps)
        val tvCps = findViewById<TextView>(R.id.tvCps)
        val sbSpread = findViewById<SeekBar>(R.id.sbSpread)
        val tvSpread = findViewById<TextView>(R.id.tvSpread)
        val swRandomTiming = findViewById<Switch>(R.id.swRandomTiming)
        val swStop = findViewById<Switch>(R.id.swStopEnabled)
        val rowStop = findViewById<View>(R.id.rowStop)
        val etStop = findViewById<EditText>(R.id.etStopValue)
        val rgUnit = findViewById<RadioGroup>(R.id.rgStopUnit)
        val swVolume = findViewById<Switch>(R.id.swVolumeStop)

        // ---- load settings
        loading = true
        val s = Prefs.snapshot(this)
        sbCps.progress = s.tapsPerSecond - 1
        sbSpread.progress = s.spreadDp
        swRandomTiming.isChecked = s.randomTiming
        swStop.isChecked = s.stopEnabled
        etStop.setText(s.stopValue.toString())
        rgUnit.check(if (s.stopUnitMinutes) R.id.rbMinutes else R.id.rbTaps)
        swVolume.isChecked = Prefs.volumeStop(this)
        loading = false

        fun refreshLabels() {
            tvCps.text = "${sbCps.progress + 1} / sec"
            tvSpread.text = when (val v = sbSpread.progress) {
                0 -> "exact spot"
                in 1..8 -> "small ($v dp)"
                in 9..20 -> "medium ($v dp)"
                else -> "large ($v dp)"
            }
            rowStop.alpha = if (swStop.isChecked) 1f else 0.4f
        }

        fun save() {
            if (loading) return
            Prefs.save(
                this, Prefs.Snapshot(
                    tapsPerSecond = sbCps.progress + 1,
                    spreadDp = sbSpread.progress,
                    randomTiming = swRandomTiming.isChecked,
                    stopEnabled = swStop.isChecked,
                    stopValue = etStop.text.toString().toIntOrNull()?.coerceAtLeast(1) ?: 1000,
                    stopUnitMinutes = rgUnit.checkedRadioButtonId == R.id.rbMinutes,
                )
            )
            Prefs.setVolumeStop(this, swVolume.isChecked)
            refreshLabels()
        }

        val seekListener = object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, p: Int, fromUser: Boolean) = save()
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        }
        sbCps.setOnSeekBarChangeListener(seekListener)
        sbSpread.setOnSeekBarChangeListener(seekListener)
        listOf(swRandomTiming, swStop, swVolume).forEach { it.setOnCheckedChangeListener { _, _ -> save() } }
        rgUnit.setOnCheckedChangeListener { _, _ -> save() }
        etStop.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(e: Editable?) = save()
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })
        refreshLabels()

        // ---- buttons
        btnAccessibility.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            Toast.makeText(this, "Find 'TurboTap auto-tapper' and turn it on", Toast.LENGTH_LONG).show()
        }
        btnAppInfo.setOnClickListener {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        }
        btnShow.setOnClickListener { toggleControls() }
        findViewById<Button>(R.id.btnGithub).setOnClickListener { openUrl(UpdateChecker.REPO_URL) }
        findViewById<Button>(R.id.btnUpdate).setOnClickListener { checkUpdates(manual = true) }
        findViewById<TextView>(R.id.tvVersion).text = "TurboTap for Android, version ${UpdateChecker.currentVersion(this)}"

        if (Prefs.autoUpdateCheck(this)) checkUpdates(manual = false)
    }

    override fun onResume() {
        super.onResume()
        TapService.onStateChanged = { runOnUiThread { refreshState() } }
        refreshState()
    }

    override fun onPause() {
        TapService.onStateChanged = null
        super.onPause()
    }

    private fun serviceEnabled(): Boolean {
        if (TapService.instance != null) return true
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        val me = ComponentName(this, TapService::class.java).flattenToString()
        return enabled.split(':').any { it.equals(me, ignoreCase = true) }
    }

    private fun refreshState() {
        val on = serviceEnabled()
        tvServiceStatus.text = if (on) "✓  TurboTap is on" else "●  Off - turn it on to start"
        tvServiceStatus.setTextColor(getColor(if (on) R.color.green else R.color.orange))
        btnAccessibility.visibility = if (on) View.GONE else View.VISIBLE
        tvRestricted.visibility = if (on) View.GONE else View.VISIBLE
        btnAppInfo.visibility = if (on) View.GONE else View.VISIBLE
        btnShow.text = if (TapService.instance?.controlsShown == true) "Hide floating controls" else "Show floating controls"
    }

    private fun toggleControls() {
        val svc = TapService.instance
        if (svc == null) {
            AlertDialog.Builder(this)
                .setTitle("Turn on TurboTap first")
                .setMessage("Open Accessibility settings, find 'TurboTap auto-tapper' (sometimes under 'Installed apps' or 'Downloaded apps') and switch it on.")
                .setPositiveButton("Open settings") { _, _ -> startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
                .setNegativeButton("Cancel", null)
                .show()
            return
        }
        if (svc.controlsShown) {
            svc.hideControls()
        } else {
            svc.showControls()
            Toast.makeText(this, "Open your app, place the target and press ▶", Toast.LENGTH_LONG).show()
            moveTaskToBack(true)
        }
        refreshState()
    }

    private fun checkUpdates(manual: Boolean) {
        tvUpdate.text = "Checking for updates..."
        UpdateChecker.check(this) { result ->
            runOnUiThread {
                when (result) {
                    is UpdateChecker.Result.Newer -> {
                        tvUpdate.text = "Version ${result.version} is available."
                        tvUpdate.setTextColor(getColor(R.color.green))
                        AlertDialog.Builder(this)
                            .setTitle("Update available")
                            .setMessage("TurboTap ${result.version} is available. You have ${UpdateChecker.currentVersion(this)}.")
                            .setPositiveButton("Download") { _, _ -> openUrl(result.url) }
                            .setNegativeButton("Later", null)
                            .show()
                    }
                    is UpdateChecker.Result.UpToDate -> {
                        tvUpdate.text = "You have the latest version."
                        tvUpdate.setTextColor(getColor(R.color.green))
                        if (manual) Toast.makeText(this, "You have the latest version", Toast.LENGTH_SHORT).show()
                    }
                    is UpdateChecker.Result.Failed -> {
                        tvUpdate.text = if (manual) "Couldn't check for updates (${result.reason})." else ""
                        tvUpdate.setTextColor(getColor(R.color.muted))
                    }
                }
            }
        }
    }

    private fun openUrl(url: String) {
        runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }
}
