package com.elan.app.data

import android.content.Context
import org.json.JSONArray
import java.time.LocalDate

data class Habit(val id: String, val title: String, val category: String, val minutes: Int)

class ElanStore(context: Context) {
    private val prefs = context.getSharedPreferences("elan_local", Context.MODE_PRIVATE)

    val habits = listOf(
        Habit("water", "Boire suffisamment d'eau", "Santé", 2),
        Habit("skincare", "Routine visage matin/soir", "Apparence", 5),
        Habit("hygiene", "Hygiène et soin personnel", "Apparence", 10),
        Habit("movement", "Bouger ou s'entraîner", "Corps", 30),
        Habit("food", "Faire un choix alimentaire équilibré", "Santé", 5),
        Habit("reading", "Lire ou apprendre quelque chose", "Esprit", 20),
        Habit("focus", "Avancer sur une priorité personnelle", "Discipline", 25),
        Habit("sleep", "Préparer une bonne nuit de sommeil", "Récupération", 5)
    )

    private fun key(date: String) = "done_$date"
    fun completed(date: String = LocalDate.now().toString()): Set<String> {
        val arr = prefs.getString(key(date), "[]") ?: "[]"
        val json = JSONArray(arr)
        return (0 until json.length()).map { json.getString(it) }.toSet()
    }
    fun setCompleted(id: String, checked: Boolean, date: String = LocalDate.now().toString()) {
        val set = completed(date).toMutableSet()
        if (checked) set.add(id) else set.remove(id)
        val arr = JSONArray()
        set.forEach { arr.put(it) }
        prefs.edit().putString(key(date), arr.toString()).apply()
        if (checked) prefs.edit().putString("last_activity_date", date).apply()
    }
    fun daysSinceLastActivity(): Long {
        val last = prefs.getString("last_activity_date", null) ?: return 999L
        return try {
            java.time.temporal.ChronoUnit.DAYS.between(LocalDate.parse(last), LocalDate.now()).coerceAtLeast(0)
        } catch (_: Exception) { 999L }
    }
    fun streak(): Int {
        var day = LocalDate.now()
        var count = 0
        while (completed(day.toString()).isNotEmpty()) {
            count++
            day = day.minusDays(1)
            if (count > 365) break
        }
        return count
    }
    fun displayName(): String = prefs.getString("display_name", "") ?: ""
    fun setDisplayName(name: String) { prefs.edit().putString("display_name", name.trim()).apply() }
    fun reminderEnabled(): Boolean = prefs.getBoolean("reminder_enabled", true)
    fun setReminderEnabled(v: Boolean) { prefs.edit().putBoolean("reminder_enabled", v).apply() }
}
