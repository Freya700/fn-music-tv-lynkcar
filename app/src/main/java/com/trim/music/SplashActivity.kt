package com.trim.music

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.fnmusic.tv.MainActivity as FnMainActivity

/**
 * 小八桌面「飞牛音乐」音源插件会按官方包（com.trim.music）的组件名拉起应用，
 * 例如 com.trim.music/.SplashActivity。这里提供一个无界面跳板，转发到真实主界面。
 */
class SplashActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startActivity(
            Intent(this, FnMainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                intent?.extras?.let { putExtras(it) }
            },
        )
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
    }
}
