package com.example.sparrowbrowser.ui.browser

import android.graphics.Bitmap
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.example.sparrowbrowser.data.model.Tab
import com.example.sparrowbrowser.data.repository.TabRepository
import com.example.sparrowbrowser.util.UrlUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class BrowserViewModel @Inject constructor(
    private val tabRepository: TabRepository
) : ViewModel() {

    val tabs: LiveData<List<Tab>> = tabRepository.tabsLiveData
    val activeTab: LiveData<Tab> = tabRepository.activeTabLiveData

    fun getActiveTab(): Tab? = tabRepository.getActiveTab()

    fun getActiveTabId(): Long = tabRepository.activeTabId

    fun getTab(tabId: Long): Tab? = tabRepository.getTab(tabId)

    fun createTab(): Tab = tabRepository.createTab()

    fun switchTab(tabId: Long) = tabRepository.switchTab(tabId)

    fun closeTab(tabId: Long) = tabRepository.closeTab(tabId)

    fun resetActiveTab() = tabRepository.resetTab(tabRepository.activeTabId)

    fun resolveUrl(input: String): String = UrlUtils.resolveInput(input)

    fun onTabUpdated(tab: Tab) = tabRepository.updateTab(tab)

    fun updateActiveTab(
        url: String? = null,
        title: String? = null,
        isLoading: Boolean? = null,
        loadProgress: Int? = null,
        hasError: Boolean? = null,
        favicon: Bitmap? = null,
        keepFavicon: Boolean = true
    ) {
        val tab = tabRepository.getActiveTab() ?: return
        url?.let { tab.url = it }
        title?.let { tab.title = it }
        isLoading?.let { tab.isLoading = it }
        loadProgress?.let { tab.loadProgress = it }
        hasError?.let { tab.hasError = it }
        if (favicon != null) {
            tab.favicon = favicon
        } else if (!keepFavicon && url != null) {
            tab.favicon = null
        }
        tabRepository.updateTab(tab)
    }

    fun tabCount(): Int = tabRepository.getTabs().size
}
