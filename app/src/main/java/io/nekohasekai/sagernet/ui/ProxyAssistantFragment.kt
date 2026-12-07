package io.nekohasekai.sagernet.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.aidl.ISagerNetService
import io.nekohasekai.sagernet.bg.BaseService
import io.nekohasekai.sagernet.bg.SagerConnection
import io.nekohasekai.sagernet.databinding.LayoutProxyAssistantBinding
import io.nekohasekai.sagernet.ktx.app

class ProxyAssistantFragment : NamedFragment(R.layout.layout_proxy_assistant) {

    private var binding: LayoutProxyAssistantBinding? = null
    private var proxyAddress: String? = null
    private var proxyMessage: String? = null

    private val connection = SagerConnection(
        SagerConnection.CONNECTION_ID_SHORTCUT
    )

    private val serviceCallback = object : SagerConnection.Callback {

        override fun stateChanged(
            state: BaseService.State,
            profileName: String?,
            msg: String?
        ) {
        }

        override fun onServiceConnected(service: ISagerNetService) {
        }

        override fun proxyAssistantChanged(
            active: Boolean,
            address: String?,
            port: Int,
            message: String?
        ) {
            proxyAddress = if (active) address else null
            proxyMessage = if (active) {
                "Alamat hotspot terdeteksi; listener HTTP 9090 dan SOCKS 9050 belum diverifikasi."
            } else {
                message
            }
            updateProxyAssistantUi()
        }
    }

    override fun name0() = app.getString(R.string.proxy_assistant)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val currentBinding = LayoutProxyAssistantBinding.bind(view)
        binding = currentBinding

        currentBinding.proxyHttpPort.text = "9090"
        currentBinding.proxySocksPort.text = "9050"
        currentBinding.proxyServerAddress.text =
            getString(R.string.proxy_assistant_not_ready)
        currentBinding.proxyInterfaceInfo.text =
            getString(R.string.proxy_checking_hotspot)

        currentBinding.proxyCopyAddress.setOnClickListener {
            val address = proxyAddress
            if (address != null) {
                copyText(getString(R.string.proxy_server_address) + " DonghuaBox", address)
            } else {
                Toast.makeText(
                    requireContext(),
                    R.string.proxy_assistant_not_ready,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        currentBinding.proxyCopyHttpPort.setOnClickListener {
            copyText("HTTP Proxy DonghuaBox", "9090")
        }

        currentBinding.proxyCopySocksPort.setOnClickListener {
            copyText("SOCKS Proxy DonghuaBox", "9050")
        }

        currentBinding.proxyGuideAndroid.setOnClickListener {
            showGuide(
                R.string.proxy_guide_android,
                getString(R.string.proxy_guide_android_message)
            )
        }

        currentBinding.proxyGuideIos.setOnClickListener {
            showGuide(
                R.string.proxy_guide_ios,
                getString(R.string.proxy_guide_ios_message)
            )
        }

        currentBinding.proxyGuideWindows.setOnClickListener {
            showGuide(
                R.string.proxy_guide_windows,
                getString(R.string.proxy_guide_windows_message)
            )
        }

        updateProxyAssistantUi()
    }

    override fun onStart() {
        super.onStart()
        connection.connect(requireContext(), serviceCallback)
    }

    override fun onStop() {
        connection.disconnect(requireContext())
        super.onStop()
    }

    override fun onDestroyView() {
        binding = null
        super.onDestroyView()
    }

    private fun updateProxyAssistantUi() {
        val currentBinding = binding ?: return
        val address = proxyAddress

        currentBinding.proxyServerAddress.text =
            address ?: getString(R.string.proxy_assistant_not_ready)
        currentBinding.proxyHttpPort.text = "9090"
        currentBinding.proxySocksPort.text = "9050"
        currentBinding.proxyCopyAddress.isEnabled = address != null
        currentBinding.proxyInterfaceInfo.text =
            proxyMessage?.takeIf { it.isNotBlank() }
                ?: if (address != null) {
                    "Alamat hotspot terdeteksi; listener HTTP 9090 dan SOCKS 9050 belum diverifikasi."
                } else {
                    "Alamat hotspot belum terdeteksi. Pastikan hotspot menyala."
                }
    }

    private fun copyText(label: String, value: String) {
        val clipboard = requireContext()
            .getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
        Toast.makeText(
            requireContext(),
            R.string.copy_success,
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun showGuide(title: Int, message: String) {
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }
}
