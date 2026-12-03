package com.discord.app

import android.os.Bundle
import android.widget.Toast
import com.discord.stores.StoreStream
import com.discord.widgets.tabs.NavigationTab

/**
 * Debug-only host for inspecting the real app shell without creating an account session.
 * Authentication remains logged out and the ordinary production route is unchanged.
 */
class LocalUiPreviewActivity : AppActivity() {
    override val localUiPreviewMode: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            // Start on a complete, account-independent screen where the tab bar is visible.
            StoreStream.getTabsNavigation().selectTab(NavigationTab.SETTINGS)
        }
        Toast.makeText(this, "Local UI preview — no account or backend session", Toast.LENGTH_LONG).show()
    }
}
