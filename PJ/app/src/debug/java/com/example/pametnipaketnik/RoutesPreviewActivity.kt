package com.example.pametnipaketnik

import android.os.Bundle
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import com.example.pametnipaketnik.ui.routes.RoutesFragment

/** Isolated route screen for automated tests, excluded from release builds. */
class RoutesPreviewActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val host = FrameLayout(this)
        host.id = android.R.id.content
        setContentView(host)
        if (savedInstanceState == null)
            supportFragmentManager
                .beginTransaction()
                .replace(android.R.id.content, RoutesFragment())
                .commitNow()
    }
}
