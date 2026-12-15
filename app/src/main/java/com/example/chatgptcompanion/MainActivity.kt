package com.example.chatgptcompanion

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }

        layout.addView(TextView(this).apply {
            text = "ChatGPT Companion\n\nアバターを他のアプリの上に表示します。\nドラッグで移動、タップで表情切り替え。"
            textSize = 18f
        })

        layout.addView(Button(this).apply {
            text = "オーバーレイ権限を設定"
            setOnClickListener {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
            }
        })

        layout.addView(Button(this).apply {
            text = "アバターを表示"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    Toast.makeText(
                        this@MainActivity,
                        "先にオーバーレイ権限を許可してください",
                        Toast.LENGTH_LONG
                    ).show()
                    return@setOnClickListener
                }
                val intent = Intent(this@MainActivity, AvatarOverlayService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(intent)
                } else {
                    startService(intent)
                }
            }
        })

        layout.addView(Button(this).apply {
            text = "アバターを非表示"
            setOnClickListener {
                stopService(Intent(this@MainActivity, AvatarOverlayService::class.java))
            }
        })

        setContentView(layout)
    }
}
