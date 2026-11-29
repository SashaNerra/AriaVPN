package com.example.localvpn
import android.content.Intent; import android.net.VpnService; import android.os.ParcelFileDescriptor; import android.util.Log; import java.io.FileInputStream; import java.nio.ByteBuffer
class LocalVpnService : VpnService() {
    companion object { const val ACTION_DISCONNECT = "com.example.localvpn.DISCONNECT"; private const val TAG = "LocalVpnService" }
    private var vpnInterface: ParcelFileDescriptor? = null; private var vpnThread: Thread? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_DISCONNECT) { stopVpn(); return START_NOT_STICKY }
        if (vpnThread == null) vpnThread = Thread(::runVpn, "LocalVpnThread").apply { start() }
        return START_STICKY
    }
    private fun runVpn() {
        try {
            val builder = Builder().setSession("AriaVPN").addAddress("10.0.0.2", 32).addRoute("0.0.0.0", 0).addDnsServer("8.8.8.8").setMtu(1500)
            vpnInterface = builder.establish() ?: return
            val inputStream = FileInputStream(vpnInterface!!.fileDescriptor); val packet = ByteBuffer.allocate(32767)
            while (!Thread.interrupted()) { val length = inputStream.read(packet.array()); if (length > 0) { packet.limit(length); packet.clear() } }
        } catch (_: Exception) {} finally { stopVpn() }
    }
    private fun stopVpn() { vpnThread?.interrupt(); vpnThread = null; try { vpnInterface?.close() } catch (_: Exception) {}; vpnInterface = null; stopSelf() }
    override fun onDestroy() { stopVpn(); super.onDestroy() }
}
