package com.trim.music

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.fnmusic.tv.MainActivity as FnMainActivity

/**
 * 兼容官方 飞牛音乐 的 com.trim.music.MainActivity 组件名：
 * 部分车机桌面/语音助手会显式拉起该 Activity，转发到真实主界面。
 */
class MainActivity : Activity() {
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
