package com.example.sparrowbrowser

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.sparrowbrowser.databinding.ActivityMainBinding
import com.example.sparrowbrowser.ui.browser.BrowserFragment
import com.example.sparrowbrowser.ui.tabs.TabSwitcherFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupStatusBar()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, BrowserFragment(), BROWSER_TAG)
                .commit()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    supportFragmentManager.backStackEntryCount > 0 -> {
                        supportFragmentManager.popBackStack()
                    }
                    getBrowserFragment()?.handleBackPress() == true -> Unit
                    else -> finish()
                }
            }
        })
    }

    fun openTabSwitcher() {
        val browser = getBrowserFragment() ?: return
        supportFragmentManager.beginTransaction()
            .hide(browser)
            .add(R.id.fragmentContainer, TabSwitcherFragment(), TAB_SWITCHER_TAG)
            .addToBackStack("tab_switcher")
            .commit()
    }

    fun closeTabSwitcher() {
        if (supportFragmentManager.backStackEntryCount > 0) {
            supportFragmentManager.popBackStack()
        }
    }

    fun getBrowserFragment(): BrowserFragment? {
        return supportFragmentManager.findFragmentByTag(BROWSER_TAG) as? BrowserFragment
    }

    private fun setupStatusBar() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = getColor(R.color.white)
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = true
    }

    companion object {
        private const val BROWSER_TAG = "browser"
        private const val TAB_SWITCHER_TAG = "tab_switcher"
    }
}
