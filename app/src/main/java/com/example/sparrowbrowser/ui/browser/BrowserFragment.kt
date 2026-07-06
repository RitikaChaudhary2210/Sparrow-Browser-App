package com.example.sparrowbrowser.ui.browser

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Bundle
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.example.sparrowbrowser.MainActivity
import com.example.sparrowbrowser.R
import com.example.sparrowbrowser.data.model.Shortcut
import com.example.sparrowbrowser.data.model.Tab
import com.example.sparrowbrowser.databinding.FragmentBrowserBinding
import com.example.sparrowbrowser.databinding.LayoutErrorStateBinding
import com.example.sparrowbrowser.databinding.LayoutStartPageBinding
import com.example.sparrowbrowser.ui.start.ShortcutsAdapter
import com.example.sparrowbrowser.util.FaviconHelper
import com.example.sparrowbrowser.util.UrlUtils
import com.example.sparrowbrowser.util.WebViewHelper
import com.example.sparrowbrowser.util.WindowInsetsHelper
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class BrowserFragment : Fragment() {

    private var _binding: FragmentBrowserBinding? = null
    private val binding get() = _binding!!

    private lateinit var startPageBinding: LayoutStartPageBinding
    private lateinit var errorPageBinding: LayoutErrorStateBinding

    private val viewModel: BrowserViewModel by activityViewModels()
    private var isEditingAddressBar = false
    private var lastTabId: Long = -1
    private var clearHistoryOnNextFinish = false
    private var pendingLoadUrl: String? = null

    private val webView: WebView
        get() = binding.webView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: android.view.ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBrowserBinding.inflate(inflater, container, false)
        startPageBinding = LayoutStartPageBinding.bind(binding.startPage.root)
        errorPageBinding = LayoutErrorStateBinding.bind(binding.errorPage.root)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupWindowInsets()
        setupWebView()
        setupShortcuts()
        setupToolbar()
        setupBottomNav()
        setupErrorPage()
        observeViewModel()
        viewModel.getActiveTab()?.let { updateUi(it) }
    }

    private fun setupWindowInsets() {
        WindowInsetsHelper.applySystemBarPadding(binding.root)
    }

    private fun setupWebView() {
        WebViewHelper.configureWebView(webView)
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean = false

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                val tabId = viewModel.getActiveTabId()
                val tab = viewModel.getTab(tabId) ?: return

                if (isBlankPageUrl(url)) return

                // Ignore stale callbacks after a load failure
                if (tab.hasError) return

                updateTab(tabId) { t ->
                    t.url = url!!
                    t.isLoading = true
                    t.hasError = false
                    t.loadProgress = 0
                    favicon?.let { t.favicon = it }
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                val tabId = viewModel.getActiveTabId()
                val tab = viewModel.getTab(tabId) ?: return
                if (tab.hasError || isBlankPageUrl(url)) return

                updateTab(tabId) { t ->
                    t.title = view?.title?.takeIf { it.isNotBlank() } ?: t.title
                    t.isLoading = false
                    t.loadProgress = 100
                    t.hasError = false
                    t.url = url!!
                    t.thumbnail = view?.let { captureThumbnail(it) }
                }
                pendingLoadUrl = null
                if (clearHistoryOnNextFinish) {
                    view?.clearHistory()
                    clearHistoryOnNextFinish = false
                }
                view?.visibility = View.VISIBLE
                view?.requestLayout()
                view?.invalidate()
                viewModel.getActiveTab()?.let { updateNavButtons(it) }
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    reportLoadError(request.url?.toString())
                }
            }

            @Suppress("DEPRECATION")
            override fun onReceivedError(
                view: WebView?,
                errorCode: Int,
                description: String?,
                failingUrl: String?
            ) {
                if (failingUrl != null && failingUrl == pendingLoadUrl) {
                    reportLoadError(failingUrl)
                }
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                val tab = viewModel.getActiveTab() ?: return
                if (tab.hasError) return
                updateTab(viewModel.getActiveTabId()) { t ->
                    t.loadProgress = newProgress
                    if (newProgress >= 100) {
                        t.isLoading = false
                    }
                }
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                if (!title.isNullOrBlank()) {
                    updateTab(viewModel.getActiveTabId()) { tab ->
                        tab.title = title
                    }
                }
            }

            override fun onReceivedIcon(view: WebView?, icon: Bitmap?) {
                icon?.let {
                    updateTab(viewModel.getActiveTabId()) { tab ->
                        tab.favicon = it
                    }
                }
            }
        }
    }

    private fun setupShortcuts() {
        startPageBinding.shortcutsRecyclerView.layoutManager =
            GridLayoutManager(requireContext(), 3)
        val shortcuts = listOf(
            Shortcut("Wikipedia", "https://en.wikipedia.org", R.drawable.ic_shortcut_wikipedia),
            Shortcut("Daily News", "https://news.google.com", R.drawable.ic_shortcut_news),
            Shortcut("KotlinDocs", "https://kotlinlang.org/docs/home.html", R.drawable.ic_shortcut_kotlin)
        )
        startPageBinding.shortcutsRecyclerView.adapter = ShortcutsAdapter(shortcuts) { shortcut ->
            binding.addressBar.clearFocus()
            hideKeyboard()
            loadUrl(shortcut.url)
        }
        startPageBinding.centerSearchInput.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)
            ) {
                submitSearch(startPageBinding.centerSearchInput.text.toString())
                true
            } else {
                false
            }
        }
    }

    private fun setupToolbar() {
        binding.backButton.setOnClickListener {
            navigateBack()
            binding.root.postDelayed({
                viewModel.getActiveTab()?.let { updateUi(it) }
            }, 150)
        }
        binding.forwardButton.setOnClickListener {
            navigateForward()
            binding.root.postDelayed({
                viewModel.getActiveTab()?.let { updateUi(it) }
            }, 150)
        }

        binding.reloadButton.setOnClickListener {
            val tab = viewModel.getActiveTab() ?: return@setOnClickListener
            if (tab.isLoading) {
                webView.stopLoading()
                updateTab(tab.id) {
                    it.isLoading = false
                    it.loadProgress = 0
                }
            } else if (tab.hasError) {
                retryLoad()
            } else {
                webView.reload()
            }
        }

        binding.stopButton.setOnClickListener {
            val tab = viewModel.getActiveTab() ?: return@setOnClickListener
            webView.stopLoading()
            updateTab(tab.id) {
                it.isLoading = false
                it.loadProgress = 0
            }
        }

        binding.addressBar.setOnFocusChangeListener { _, hasFocus ->
            isEditingAddressBar = hasFocus
            if (hasFocus) {
                binding.addressBar.selectAll()
            } else {
                updateAddressBarText(viewModel.getActiveTab())
            }
        }

        binding.addressBar.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) {
                submitSearch(binding.addressBar.text.toString())
                binding.addressBar.clearFocus()
                true
            } else {
                false
            }
        }
    }

    private fun setupBottomNav() {
        binding.navHome.setOnClickListener { viewModel.resetActiveTab() }

        binding.navAction.setOnClickListener {
            viewModel.getActiveTab()?.let { tab ->
                if (!tab.isStartPage) saveWebViewState(tab)
            }
            viewModel.createTab()
        }

        binding.navTabCount.setOnClickListener {
            (activity as? MainActivity)?.openTabSwitcher()
        }

        binding.navMenu.setOnClickListener {
            // Placeholder for overflow menu
        }
    }

    private fun setupErrorPage() {
        errorPageBinding.retryButton.setOnClickListener { retryLoad() }
    }

    private fun observeViewModel() {
        viewModel.activeTab.observe(viewLifecycleOwner) { tab ->
            if (tab == null) return@observe

            val tabChanged = lastTabId != -1L && lastTabId != tab.id
            if (tabChanged) {
                viewModel.getTab(lastTabId)?.let { saveWebViewState(it) }
                restoreTabInWebView(tab)
            } else if (lastTabId == -1L) {
                lastTabId = tab.id
                updateUi(tab)
            } else {
                updateUi(tab)
            }

            lastTabId = tab.id

            if (tab.isStartPage) {
                webView.stopLoading()
                if (!tab.hasForwardPage) {
                    webView.loadUrl("about:blank")
                }
            }
        }

        viewModel.tabs.observe(viewLifecycleOwner) { tabs ->
            binding.navTabCount.text = tabs.size.toString()
        }
    }

    private fun restoreTabInWebView(tab: Tab) {
        if (tab.isStartPage) {
            webView.stopLoading()
            updateUi(tab)
            return
        }

        binding.webViewContainer.isVisible = true
        webView.onResume()
        webView.resumeTimers()

        val restored = tab.webViewState?.let { state ->
            webView.restoreState(state)
        }
        if (restored != null) {
            if (tab.scrollY > 0) {
                webView.post { webView.scrollTo(0, tab.scrollY) }
            }
            updateUi(tab)
            updateNavButtons(tab)
        } else if (tab.url.isNotBlank()) {
            updateUi(tab)
            WebViewHelper.loadUrlWhenReady(webView, binding.webViewContainer, tab.url)
        } else {
            updateUi(tab)
        }
    }

    private fun loadUrl(rawInput: String) {
        binding.addressBar.clearFocus()
        isEditingAddressBar = false
        hideKeyboard()
        val url = viewModel.resolveUrl(rawInput)
        if (url.isBlank()) return

        val tab = viewModel.getActiveTab() ?: return

        binding.startPage.root.isVisible = false
        binding.errorPage.root.isVisible = false
        binding.webViewContainer.isVisible = true

        webView.onResume()
        webView.resumeTimers()

        clearHistoryOnNextFinish = tab.isStartPage
        pendingLoadUrl = url

        updateTab(tab.id) {
            it.url = url
            it.hasError = false
            it.isLoading = true
            it.loadProgress = 5
            it.webViewState = null
            it.forwardUrl = ""
            it.forwardTitle = ""
            it.forwardFavicon = null
            it.forwardScrollY = 0
        }
        binding.addressBar.setText(url)

        WebViewHelper.loadUrlWhenReady(webView, binding.webViewContainer, url)

        UrlUtils.getDomain(url)?.let { domain ->
            FaviconHelper.loadFromDomain(domain) { bitmap ->
                activity?.runOnUiThread {
                    bitmap?.let {
                        updateTab(tab.id) { t -> t.favicon = it }
                    }
                }
            }
        }
    }

    private fun submitSearch(input: String) {
        if (input.isBlank()) return
        hideKeyboard()
        loadUrl(input)
        startPageBinding.centerSearchInput.text?.clear()
        binding.addressBar.clearFocus()
    }

    private fun hideKeyboard() {
        val imm = requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE)
                as android.view.inputmethod.InputMethodManager
        imm.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }

    private fun retryLoad() {
        val tab = viewModel.getActiveTab() ?: return
        if (tab.url.isBlank()) return

        pendingLoadUrl = tab.url

        binding.errorPage.root.isVisible = false
        binding.startPage.root.isVisible = false
        binding.webViewContainer.isVisible = true

        updateTab(tab.id) {
            it.hasError = false
            it.isLoading = true
            it.loadProgress = 0
        }

        WebViewHelper.loadUrlWhenReady(webView, binding.webViewContainer, tab.url)
    }

    private fun saveWebViewState(tab: Tab) {
        tab.scrollY = webView.scrollY
        tab.webViewState = Bundle().also { webView.saveState(it) }
        tab.thumbnail = captureThumbnail(webView)
        viewModel.onTabUpdated(tab)
    }

    private fun captureThumbnail(webView: WebView): Bitmap? {
        if (webView.width <= 0 || webView.height <= 0) return null
        return try {
            val bitmap = Bitmap.createBitmap(
                webView.width,
                webView.height,
                Bitmap.Config.RGB_565
            )
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.WHITE)
            webView.draw(canvas)
            bitmap
        } catch (_: Exception) {
            null
        }
    }

    private fun updateTab(tabId: Long, block: (Tab) -> Unit) {
        val tab = viewModel.getTab(tabId) ?: return
        block(tab)
        viewModel.onTabUpdated(tab)
        if (tabId == viewModel.getActiveTabId()) {
            updateUi(tab)
        }
    }

    private fun updateUi(tab: Tab) {
        updateAddressBarText(tab)
        updateNavButtons(tab)
        updateContentVisibility(tab)
        updateProgress(tab)
        updateAddressIcons(tab)
    }

    private fun updateAddressBarText(tab: Tab?) {
        if (tab == null || isEditingAddressBar) return

        val text = if (tab.isStartPage) "" else tab.displayUrl

        if (binding.addressBar.text.toString() != text) {
            binding.addressBar.setText(text)
        }
    }
    private fun updateNavButtons(tab: Tab) {
        val canGoBack = !tab.isStartPage
        val canGoForward = tab.hasForwardPage ||
                (!tab.isStartPage && webView.canGoForward())

        binding.backButton.isEnabled = canGoBack
        binding.forwardButton.isEnabled = canGoForward
        binding.backButton.alpha = if (canGoBack) 1f else 0.75f
        binding.forwardButton.alpha = if (canGoForward) 1f else 0.75f

        val disabledColor = ContextCompat.getColor(requireContext(), R.color.icon_disabled)
        val enabledColor = ContextCompat.getColor(requireContext(), R.color.text_primary)
        binding.backButton.setColorFilter(if (canGoBack) enabledColor else disabledColor)
        binding.forwardButton.setColorFilter(if (canGoForward) enabledColor else disabledColor)
    }

    private fun updateContentVisibility(tab: Tab) {
        val showStartPage = tab.isStartPage && !tab.isLoading
        val showError = tab.hasError
        val showShimmer = tab.isLoading && !tab.isStartPage && !tab.hasError
        val showWebView = !tab.isStartPage && !tab.hasError

        binding.startPage.root.isVisible = showStartPage
        binding.errorPage.root.isVisible = showError
        binding.loadingShimmer.root.isVisible = showShimmer
        binding.webViewContainer.isVisible = showWebView || showShimmer
        webView.isVisible = showWebView || showShimmer

        when {
            showShimmer -> binding.loadingShimmer.root.bringToFront()
            showError -> binding.errorPage.root.bringToFront()
            showStartPage -> binding.startPage.root.bringToFront()
            showWebView -> binding.webViewContainer.bringToFront()
        }
    }

    private fun updateProgress(tab: Tab) {
        binding.loadProgressBar.visibility = View.VISIBLE

        if (tab.isLoading && !tab.isStartPage && !tab.hasError) {
            // Blue loading progress
            binding.loadProgressBar.progressDrawable =
                ContextCompat.getDrawable(requireContext(), R.drawable.progress_bar_loading)

            binding.loadProgressBar.progress = tab.loadProgress

            binding.reloadButton.setImageResource(R.drawable.ic_stop)
            binding.reloadButton.contentDescription = getString(R.string.stop_loading)
        } else {
            // Grey idle line
            binding.loadProgressBar.progressDrawable =
                ContextCompat.getDrawable(requireContext(), R.drawable.progress_bar_idle)

            binding.loadProgressBar.progress = 100

            binding.reloadButton.setImageResource(R.drawable.ic_reload_icon)
            binding.reloadButton.contentDescription = getString(R.string.reload_page)
        }
    }

    private fun updateAddressIcons(tab: Tab) {
        binding.faviconView.isVisible = false
        binding.addressIcon.isVisible = true
        when {
            tab.isStartPage -> {
                binding.addressIcon.setImageResource(R.drawable.ic_sparrow_logo)
            }
            tab.hasError -> {
                binding.addressIcon.setImageResource(R.drawable.ic_globe)
            }
            tab.favicon != null && tab.isLoading -> {
                binding.addressIcon.setImageBitmap(tab.favicon)
            }
            tab.isLoading -> {
                binding.addressIcon.setImageResource(R.drawable.ic_globe)
            }
            UrlUtils.isSecure(tab.url) -> {
                binding.addressIcon.setImageResource(R.drawable.ic_lock)
            }
            else -> {
                binding.addressIcon.setImageResource(R.drawable.ic_globe)
            }
        }
    }

    fun handleBackPress(): Boolean = navigateBack()

    private fun navigateBack(): Boolean {
        val tab = viewModel.getActiveTab() ?: return false
        if (tab.isStartPage) return false

        if (webView.canGoBack()) {
            webView.goBack()
            return true
        }

        showStartPage(saveForwardState = true)
        return true
    }

    private fun navigateForward(): Boolean {
        val tab = viewModel.getActiveTab() ?: return false

        if (tab.isStartPage && tab.hasForwardPage) {
            restoreForwardPage(tab)
            return true
        }

        if (!tab.isStartPage && webView.canGoForward()) {
            webView.goForward()
            return true
        }

        return false
    }

    private fun restoreForwardPage(tab: Tab) {
        val url = tab.forwardUrl
        val title = tab.forwardTitle
        val favicon = tab.forwardFavicon
        val scrollY = tab.forwardScrollY

        binding.webViewContainer.isVisible = true
        webView.onResume()
        webView.resumeTimers()

        updateTab(tab.id) {
            it.url = url
            it.title = title.ifBlank { "New Tab" }
            it.favicon = favicon
            it.hasError = false
            it.isLoading = false
            it.loadProgress = 100
            it.forwardUrl = ""
            it.forwardTitle = ""
            it.forwardFavicon = null
            it.forwardScrollY = 0
        }

        // WebView still holds the page — just reveal it and restore scroll
        if (scrollY > 0) {
            webView.post { webView.scrollTo(0, scrollY) }
        }
    }

    private fun showStartPage(saveForwardState: Boolean = false) {
        val tab = viewModel.getActiveTab() ?: return

        if (saveForwardState && tab.url.isNotBlank()) {
            // Keep WebView loaded underneath — only swap the overlay to start page
            updateTab(tab.id) {
                it.forwardUrl = tab.url
                it.forwardTitle = tab.title
                it.forwardFavicon = tab.favicon
                it.forwardScrollY = webView.scrollY
                it.url = ""
                it.title = "New Tab"
                it.isLoading = false
                it.loadProgress = 0
                it.hasError = false
                it.favicon = null
                it.webViewState = null
            }
        } else {
            webView.stopLoading()
            webView.loadUrl("about:blank")
            updateTab(tab.id) {
                it.url = ""
                it.title = "New Tab"
                it.isLoading = false
                it.loadProgress = 0
                it.hasError = false
                it.favicon = null
                it.webViewState = null
                it.forwardUrl = ""
                it.forwardTitle = ""
                it.forwardFavicon = null
                it.forwardScrollY = 0
            }
        }
    }

    private fun isBlankPageUrl(url: String?): Boolean {
        return url.isNullOrBlank() || url == "about:blank"
    }

    private fun reportLoadError(failedUrl: String?) {
        val tabId = viewModel.getActiveTabId()
        val tab = viewModel.getTab(tabId) ?: return
        if (tab.hasError) return

        webView.stopLoading()
        pendingLoadUrl = null

        updateTab(tabId) { t ->
            if (!failedUrl.isNullOrBlank()) {
                t.url = failedUrl
            }
            t.isLoading = false
            t.loadProgress = 0
            t.hasError = true
        }
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
        webView.resumeTimers()
    }

    override fun onPause() {
        webView.onPause()
        viewModel.getActiveTab()?.let { saveWebViewState(it) }
        super.onPause()
    }

    override fun onDestroyView() {
        webView.stopLoading()
        webView.destroy()
        _binding = null
        super.onDestroyView()
    }
}
