
package com.dlink.m920manager

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import android.text.InputType
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebSettings

class MainActivity : Activity() {

    private val bg = Color.rgb(10, 20, 38)
    private val panel = Color.rgb(20, 35, 58)
    private val green = Color.rgb(0, 220, 130)
    private val white = Color.WHITE

    private lateinit var routerIp: EditText
    private lateinit var username: EditText
    private lateinit var password: EditText
    private lateinit var webView: WebView
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            setBackgroundColor(bg)
        }

        val title = TextView(this).apply {
            text = "D-LINK M920 MANAGER"
            textSize = 22f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(0, 18, 0, 18)
        }
        root.addView(title)

        status = TextView(this).apply {
            text = "● ROUTER NOT CONNECTED"
            textSize = 15f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(10, 15, 10, 15)
        }
        root.addView(status)

        routerIp = EditText(this).apply {
            hint = "Router IP (192.168.0.1)"
            setText("http://192.168.0.1")
            setTextColor(white)
            setHintTextColor(Color.GRAY)
            inputType = InputType.TYPE_TEXT_VARIATION_URI
        }
        root.addView(routerIp)

        username = EditText(this).apply {
            hint = "Router Username"
            setText("admin")
            setTextColor(white)
            setHintTextColor(Color.GRAY)
        }
        root.addView(username)

        password = EditText(this).apply {
            hint = "Router Password"
            setTextColor(white)
            setHintTextColor(Color.GRAY)
            inputType = InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        root.addView(password)

        val connect = Button(this).apply {
            text = "CONNECT TO ROUTER"
            setOnClickListener { connectRouter() }
        }
        root.addView(connect)

        val info = TextView(this).apply {
            text = "\nNETWORK INFORMATION\n\n" +
                "Router: D-Link DWR-M920\n" +
                "Hardware: A1\n" +
                "Firmware: Read from router\n\n" +
                "SIGNAL STRENGTH\n" +
                "Waiting for router data...\n\n" +
                "LTE BAND LOCK\n" +
                "Band support: Not verified\n\n" +
                "Connection settings are managed by router."
            textSize = 15f
            setTextColor(white)
            setPadding(12, 20, 12, 20)
            setBackgroundColor(panel)
        }
        root.addView(info)

        webView = WebView(this).apply {
            visibility = View.GONE
            webViewClient = WebViewClient()
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
        }
        root.addView(webView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 500
            )
        )

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun connectRouter() {
        var address = routerIp.text.toString().trim()
        if (address.isEmpty()) {
            Toast.makeText(this, "Enter router IP", Toast.LENGTH_SHORT).show()
            return
        }

        if (!address.startsWith("http://") &&
            !address.startsWith("https://")) {
            address = "http://$address"
        }

        status.text = "● CONNECTING..."
        status.setTextColor(Color.YELLOW)

        webView.visibility = View.VISIBLE
        webView.loadUrl(address)

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                status.text = "● ROUTER PAGE LOADED"
                status.setTextColor(green)
            }

            override fun onReceivedError(
                view: WebView?,
                request: android.webkit.WebResourceRequest?,
                error: android.webkit.WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    status.text = "● CONNECTION FAILED"
                    status.setTextColor(Color.RED)
                }
            }
        }
    }
}
