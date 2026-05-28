package com.example.studentaccomodationapp.ui.theme

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ThemeManager {
    private val _isLightTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isLightTheme.asStateFlow()

    fun toggleTheme() {
        _isLightTheme.value = !_isLightTheme.value
    }

    fun isLight(): Boolean = _isLightTheme.value
}