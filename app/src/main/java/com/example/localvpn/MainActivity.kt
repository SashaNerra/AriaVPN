package com.example.localvpn
import android.app.Activity; import android.content.Intent; import android.net.VpnService; import android.os.Bundle; import android.widget.Button
import androidx.activity.result.contract.ActivityResultContracts; import androidx.appcompat.app.AppCompatActivity
class MainActivity : AppCompatActivity() {
    private var isRunning = false; private lateinit var btnToggle: Button
    private val vpnPermissionLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { if (it.resultCode == Activity.RESULT_OK) startVpnService() }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState); setContentView(R.layout.activity_main)
        btnToggle = findViewById(R.id.btnToggle); btnToggle.setOnClickListener { if (isRunning) stopVpnService() else prepareVpn() }
    }
    private fun prepareVpn() { val i = VpnService.prepare(this); if (i != null) vpnPermissionLauncher.launch(i) else startVpnService() }
    private fun startVpnService() { startService(Intent(this, LocalVpnService::class.java)); isRunning = true; btnToggle.text = "Остановить VPN" }
    private fun stopVpnService() { startService(Intent(this, LocalVpnService::class.java).apply { action = LocalVpnService.ACTION_DISCONNECT }); isRunning = false; btnToggle.text = "Запустить VPN" }
}
