package ru.mobile.network.result

import android.util.Log

/**
 * Единый логгер библиотеки. Формат: [Тег]: Событие — Детали.
 * Дата создания: 16-12-2026
 * Участник - 4
 */
internal object AppLoger {
    // DEBUG: техническая информация (данные, вычисления)
    fun debug(tag: String, event: String, details: String = ""){
        Log.d(tag, "[$tag]: $event - $details")
    }
    // INFO: ключевые события (нажатия, жизненный цикл)
    fun info(tag: String, event: String, details: String = ""){
        Log.i(tag, "[$tag]: $event - $details")
    }
    // ERROR: сбои и исключения
    fun error(tag: String, event: String, details: String = ""){
        Log.e(tag, "[$tag]: $event - $details")
    }
}