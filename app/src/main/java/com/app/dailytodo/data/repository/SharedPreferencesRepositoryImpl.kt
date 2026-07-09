package com.app.dailytodo.data.repository

import android.content.SharedPreferences
import com.app.dailytodo.domain.repository.SharedPreferencesRepository
import com.app.dailytodo.utils.Constants.FIRST_LAUNCH
import com.app.dailytodo.utils.Constants.HAS_PURCHASED
import com.app.dailytodo.utils.Constants.THEME_MODE
import com.app.dailytodo.utils.Constants.USER_ID
import com.app.dailytodo.utils.Constants.VOICE_LOCALE
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SharedPreferencesRepositoryImpl @Inject constructor(
    private val sharedPreferences: SharedPreferences
) : SharedPreferencesRepository {

    override fun setFirstLaunch() {
        sharedPreferences.edit().apply {
            putBoolean(FIRST_LAUNCH, false)
            apply()
        }
    }

    override fun isFirstLaunch(): Boolean {
        return sharedPreferences.getBoolean(FIRST_LAUNCH, true)
    }

    override fun setUserId(userId:String) {
        sharedPreferences.edit().apply {
            putString(USER_ID, userId)
            apply()
        }
    }

    override fun getUserId(): String? {
        return sharedPreferences.getString(USER_ID, "")
    }

    override fun setThemeMode(themeMode: Int) {
        sharedPreferences.edit().apply {
            putInt(THEME_MODE, themeMode)
            apply()
        }
    }

    override fun getThemeMode(): Int {
        return sharedPreferences.getInt(THEME_MODE, 0)
    }

    override fun setVoiceLocale(locale: String) {
        sharedPreferences.edit().apply {
            putString(VOICE_LOCALE, locale)
            apply()
        }
    }

    override fun getVoiceLocale(): String {
        return sharedPreferences.getString(VOICE_LOCALE, "").toString()
    }

    override fun setHasPurchased(hasPurchased: Boolean) {
        sharedPreferences.edit().apply {
            putBoolean(HAS_PURCHASED, hasPurchased)
            apply()
        }
    }

    override fun getHasPurchased(): Boolean {
        return sharedPreferences.getBoolean(HAS_PURCHASED,true)
    }

}