package com.findmyphone.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.findmyphone.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // Ask for all the runtime-dangerous permissions together.
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { updatePermissionStatus() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.editCode.setText(Prefs.getCode(this))
        binding.switchArmed.isChecked = Prefs.isArmed(this)

        binding.btnSaveCode.setOnClickListener {
            val code = binding.editCode.text.toString().trim()
            if (code.isEmpty()) {
                Toast.makeText(this, R.string.toast_enter_code, Toast.LENGTH_SHORT).show()
            } else {
                Prefs.setCode(this, code)
                Toast.makeText(this, R.string.toast_code_saved, Toast.LENGTH_SHORT).show()
            }
        }

        binding.switchArmed.setOnCheckedChangeListener { _, isChecked ->
            Prefs.setArmed(this, isChecked)
        }

        binding.btnGrantPermissions.setOnClickListener { requestAllPermissions() }
        binding.btnBatteryOptimization.setOnClickListener { requestIgnoreBatteryOptimizations() }

        updatePermissionStatus()
    }

    override fun onResume() {
        super.onResume()
        updatePermissionStatus()
    }

    private fun requestAllPermissions() {
        val perms = mutableListOf(
            android.Manifest.permission.RECEIVE_SMS,
            android.Manifest.permission.SEND_SMS,
            android.Manifest.permission.ACCESS_FINE_LOCATION,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(android.Manifest.permission.POST_NOTIFICATIONS)
        }
        permissionLauncher.launch(perms.toTypedArray())

        // Background location must be requested separately on Android 10+,
        // and only after foreground location is already granted.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            permissionLauncher.launch(arrayOf(android.Manifest.permission.ACCESS_BACKGROUND_LOCATION))
        }
    }

    private fun requestIgnoreBatteryOptimizations() {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        if (!pm.isIgnoringBatteryOptimizations(packageName)) {
            try {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent)
            } catch (e: Exception) {
                // Some OEMs (Xiaomi/MIUI, Oppo, Vivo) block this intent; send user to the
                // general battery settings screen instead so they can whitelist manually.
                startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            }
        } else {
            Toast.makeText(this, R.string.toast_battery_already_ok, Toast.LENGTH_SHORT).show()
        }
        updatePermissionStatus()
    }

    private fun updatePermissionStatus() {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        val batteryOk = pm.isIgnoringBatteryOptimizations(packageName)
        val smsOk = hasPerm(android.Manifest.permission.RECEIVE_SMS) &&
                hasPerm(android.Manifest.permission.SEND_SMS)
        val locationOk = hasPerm(android.Manifest.permission.ACCESS_FINE_LOCATION)

        binding.textStatus.text = getString(
            R.string.status_template,
            yesNo(smsOk),
            yesNo(locationOk),
            yesNo(batteryOk)
        )
    }

    private fun hasPerm(perm: String): Boolean =
        androidx.core.content.ContextCompat.checkSelfPermission(this, perm) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED

    private fun yesNo(b: Boolean) = if (b) getString(R.string.yes) else getString(R.string.no)
}
