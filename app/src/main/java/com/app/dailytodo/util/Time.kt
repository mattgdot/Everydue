package com.app.dailytodo.util

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Locale


object Time {
    fun getCurrentLocale(context: Context): Locale {
        return context.resources.configuration.getLocales().get(0)
    }

    fun Long.toTimeDateString(context: Context): String {
        val dateTime = java.util.Date(this)
        val format = SimpleDateFormat("HH:mm:ss dd/MM/yyyy",getCurrentLocale(context))
        return format.format(dateTime)
    }

}