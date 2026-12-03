package com.msoula.hobbymatchmaker.core.common

import platform.Foundation.NSLocale
import platform.Foundation.countryCode
import platform.Foundation.currentLocale
import platform.Foundation.languageCode
import platform.Foundation.preferredLanguages

/**
 * Uses the iPhone's preferred language, like Compose resources do.
 * `NSLocale.currentLocale` can't be used for the language: it only returns
 * languages declared in the app bundle (just `en` here), so a French iPhone got "en".
 */
actual fun getDeviceLocale(): String {
    val preferred = NSLocale.preferredLanguages.firstOrNull() as? String
    val locale = preferred?.let { NSLocale(localeIdentifier = it) } ?: NSLocale.currentLocale
    val language = locale.languageCode
    val countryCode = locale.countryCode ?: NSLocale.currentLocale.countryCode
    return "$language-$countryCode"
}

actual fun isIosPlatform(): Boolean = true
