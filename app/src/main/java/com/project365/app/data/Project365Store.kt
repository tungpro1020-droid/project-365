package com.project365.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class Project365Store(context: Context) {
    private val prefs = context.getSharedPreferences("project_365_offline", Context.MODE_PRIVATE)
    private val keyState = "app_state_json_v1"

    fun load(): AppState {
        val raw = prefs.getString(keyState, null) ?: return AppState()
        return runCatching { decode(raw) }.getOrElse { AppState() }
    }

    fun save(state: AppState) {
        prefs.edit().putString(keyState, encode(state)).apply()
    }

    fun exportJson(state: AppState): String = encode(state)

    fun importJson(json: String): AppState = decode(json)

    fun reset(): AppState {
        val fresh = AppState()
        save(fresh)
        return fresh
    }

    private fun encode(state: AppState): String {
        val root = JSONObject()
        val sObj = JSONObject().apply {
            put("startDate", state.settings.startDate)
            put("goalWeightKg", state.settings.goalWeightKg.toDouble())
            put("goalHeightCm", state.settings.goalHeightCm.toDouble())
        }
        root.put("settings", sObj)

        val habitsArr = JSONArray()
        state.habits.forEach { h ->
            habitsArr.put(JSONObject().apply {
                put("id", h.id)
                put("label", h.label)
                put("category", h.category.name)
                put("isCustom", h.isCustom)
            })
        }
        root.put("habits", habitsArr)

        val habitLogsObj = JSONObject()
        state.habitLogs.forEach { (date, set) ->
            val arr = JSONArray()
            set.forEach { arr.put(it) }
            habitLogsObj.put(date, arr)
        }
        root.put("habitLogs", habitLogsObj)

        val bodyArr = JSONArray()
        state.bodyLogs.forEach { b ->
            bodyArr.put(JSONObject().apply {
                put("id", b.id)
                put("date", b.date)
                put("weightKg", b.weightKg.toDouble())
                b.heightCm?.let { put("heightCm", it.toDouble()) }
                b.shouldersCm?.let { put("shouldersCm", it.toDouble()) }
                b.waistCm?.let { put("waistCm", it.toDouble()) }
                put("notes", b.notes)
            })
        }
        root.put("bodyLogs", bodyArr)

        root.put("totalWorkoutsCompleted", state.totalWorkoutsCompleted)

        val checksObj = JSONObject()
        state.workoutChecks.forEach { (k, v) -> checksObj.put(k, v) }
        root.put("workoutChecks", checksObj)

        val notesObj = JSONObject()
        state.workoutNotes.forEach { (k, v) -> notesObj.put(k, v) }
        root.put("workoutNotes", notesObj)

        root.put("manifesto", state.manifesto)
        root.put("quoteIndex", state.quoteIndex)
        return root.toString(2)
    }

    private fun decode(raw: String): AppState {
        val root = JSONObject(raw)
        val sObj = root.optJSONObject("settings")
        val settings = if (sObj != null) {
            AppSettings(
                startDate = sObj.optString("startDate", AppSettings().startDate),
                goalWeightKg = sObj.optDouble("goalWeightKg", 65.0).toFloat(),
                goalHeightCm = sObj.optDouble("goalHeightCm", 173.0).toFloat()
            )
        } else AppSettings()

        val habits = mutableListOf<HabitItem>()
        val hArr = root.optJSONArray("habits")
        if (hArr != null && hArr.length() > 0) {
            for (i in 0 until hArr.length()) {
                val o = hArr.getJSONObject(i)
                val cat = runCatching { HabitCategory.valueOf(o.getString("category")) }
                    .getOrDefault(HabitCategory.NUTRITION)
                habits.add(
                    HabitItem(
                        id = o.getString("id"),
                        label = o.getString("label"),
                        category = cat,
                        isCustom = o.optBoolean("isCustom", false)
                    )
                )
            }
        } else {
            habits.addAll(DefaultData.defaultHabits)
        }

        val habitLogs = mutableMapOf<String, Set<String>>()
        val hlObj = root.optJSONObject("habitLogs")
        if (hlObj != null) {
            val keys = hlObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val arr = hlObj.optJSONArray(k) ?: continue
                val set = mutableSetOf<String>()
                for (i in 0 until arr.length()) set.add(arr.getString(i))
                habitLogs[k] = set
            }
        }

        val bodyLogs = mutableListOf<BodyLogEntry>()
        val bArr = root.optJSONArray("bodyLogs")
        if (bArr != null && bArr.length() > 0) {
            for (i in 0 until bArr.length()) {
                val o = bArr.getJSONObject(i)
                bodyLogs.add(
                    BodyLogEntry(
                        id = o.getString("id"),
                        date = o.getString("date"),
                        weightKg = o.getDouble("weightKg").toFloat(),
                        heightCm = if (o.has("heightCm") && !o.isNull("heightCm")) o.getDouble("heightCm").toFloat() else null,
                        shouldersCm = if (o.has("shouldersCm") && !o.isNull("shouldersCm")) o.getDouble("shouldersCm").toFloat() else null,
                        waistCm = if (o.has("waistCm") && !o.isNull("waistCm")) o.getDouble("waistCm").toFloat() else null,
                        notes = o.optString("notes", "")
                    )
                )
            }
        } else {
            bodyLogs.add(DefaultData.baselineBodyLog())
        }

        val checks = mutableMapOf<String, Boolean>()
        root.optJSONObject("workoutChecks")?.let { obj ->
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                checks[k] = obj.optBoolean(k, false)
            }
        }

        val notes = mutableMapOf<String, String>()
        root.optJSONObject("workoutNotes")?.let { obj ->
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                notes[k] = obj.optString(k, "")
            }
        }

        return AppState(
            settings = settings,
            habits = habits,
            habitLogs = habitLogs,
            bodyLogs = bodyLogs,
            totalWorkoutsCompleted = root.optInt("totalWorkoutsCompleted", 0),
            workoutChecks = checks,
            workoutNotes = notes,
            manifesto = root.optString("manifesto", AppState().manifesto),
            quoteIndex = root.optInt("quoteIndex", 0)
        )
    }
}
