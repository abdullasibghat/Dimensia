package com.memorelle.app.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.memorelle.app.domain.model.BehaviourLog
import com.memorelle.app.domain.model.BehaviourType
import com.memorelle.app.domain.model.CaregiverRole
import com.memorelle.app.domain.model.CoCaregiver
import com.memorelle.app.domain.model.ConsentRecord
import com.memorelle.app.domain.model.EstimatedStage
import com.memorelle.app.domain.model.GameSession
import com.memorelle.app.domain.model.GameType
import com.memorelle.app.domain.model.PatientProfile
import com.memorelle.app.domain.model.RoutineCategory
import com.memorelle.app.domain.model.RoutineItem
import com.memorelle.app.domain.model.SafeZoneConfig
import com.memorelle.app.domain.model.SafeZoneEvent

/**
 * Offline-first SQLite storage for Memorelle.
 * Stores patient profile, consent records, routines, game sessions,
 * multilingual behaviour logs, co-caregivers, and safe-zone alert events.
 */
class MemorelleDbHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS patient_profile (
                id INTEGER PRIMARY KEY,
                name TEXT NOT NULL,
                age INTEGER NOT NULL,
                estimated_stage TEXT NOT NULL,
                stage_confirmed INTEGER NOT NULL,
                abilities_limits TEXT NOT NULL,
                medications TEXT NOT NULL,
                emergency_name TEXT NOT NULL,
                emergency_phone TEXT NOT NULL,
                patient_pin TEXT NOT NULL,
                last_assessment_date TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS consent_records (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                version TEXT NOT NULL,
                timestamp TEXT NOT NULL,
                photos INTEGER NOT NULL,
                voice INTEGER NOT NULL,
                location INTEGER NOT NULL,
                ai_processing INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS co_caregivers (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                relation TEXT NOT NULL,
                role TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS routine_items (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                time_slot TEXT NOT NULL,
                title_en TEXT NOT NULL,
                title_ru TEXT NOT NULL,
                title_ur TEXT NOT NULL,
                category TEXT NOT NULL,
                has_voice INTEGER NOT NULL,
                voice_label TEXT NOT NULL,
                completed_today INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS game_sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                timestamp TEXT NOT NULL,
                game_type TEXT NOT NULL,
                difficulty_level INTEGER NOT NULL,
                accuracy_pct REAL NOT NULL,
                avg_response_sec REAL NOT NULL,
                distress_flagged INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS behaviour_logs (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                timestamp TEXT NOT NULL,
                raw_note TEXT NOT NULL,
                detected_language TEXT NOT NULL,
                behaviour_type TEXT NOT NULL,
                time_of_day TEXT NOT NULL,
                possible_context TEXT NOT NULL,
                trigger_tags TEXT NOT NULL,
                severity INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS safe_zone_config (
                id INTEGER PRIMARY KEY,
                center_lat REAL NOT NULL,
                center_lng REAL NOT NULL,
                radius_meters INTEGER NOT NULL,
                location_name TEXT NOT NULL,
                is_active INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS safe_zone_events (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                timestamp TEXT NOT NULL,
                distance_meters REAL NOT NULL,
                radius_meters INTEGER NOT NULL,
                is_outside INTEGER NOT NULL,
                alert_delay_ms INTEGER NOT NULL,
                battery_pct INTEGER NOT NULL,
                note TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS patient_profile")
        db.execSQL("DROP TABLE IF EXISTS consent_records")
        db.execSQL("DROP TABLE IF EXISTS co_caregivers")
        db.execSQL("DROP TABLE IF EXISTS routine_items")
        db.execSQL("DROP TABLE IF EXISTS game_sessions")
        db.execSQL("DROP TABLE IF EXISTS behaviour_logs")
        db.execSQL("DROP TABLE IF EXISTS safe_zone_config")
        db.execSQL("DROP TABLE IF EXISTS safe_zone_events")
        onCreate(db)
    }

    fun savePatientProfile(profile: PatientProfile) {
        val cv = ContentValues().apply {
            put("id", profile.id)
            put("name", profile.name)
            put("age", profile.age)
            put("estimated_stage", profile.estimatedStage.name)
            put("stage_confirmed", if (profile.stageConfirmedByCaregiver) 1 else 0)
            put("abilities_limits", profile.abilitiesAndLimits)
            put("medications", profile.medications)
            put("emergency_name", profile.emergencyContactName)
            put("emergency_phone", profile.emergencyContactPhone)
            put("patient_pin", profile.patientModePin)
            put("last_assessment_date", profile.lastAssessmentDate)
        }
        writableDatabase.insertWithOnConflict("patient_profile", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getPatientProfile(): PatientProfile? {
        readableDatabase.rawQuery("SELECT * FROM patient_profile LIMIT 1", null).use { c ->
            if (!c.moveToFirst()) return null
            return PatientProfile(
                id = c.getLong(c.getColumnIndexOrThrow("id")),
                name = c.getString(c.getColumnIndexOrThrow("name")),
                age = c.getInt(c.getColumnIndexOrThrow("age")),
                estimatedStage = EstimatedStage.valueOf(c.getString(c.getColumnIndexOrThrow("estimated_stage"))),
                stageConfirmedByCaregiver = c.getInt(c.getColumnIndexOrThrow("stage_confirmed")) == 1,
                abilitiesAndLimits = c.getString(c.getColumnIndexOrThrow("abilities_limits")),
                medications = c.getString(c.getColumnIndexOrThrow("medications")),
                emergencyContactName = c.getString(c.getColumnIndexOrThrow("emergency_name")),
                emergencyContactPhone = c.getString(c.getColumnIndexOrThrow("emergency_phone")),
                patientModePin = c.getString(c.getColumnIndexOrThrow("patient_pin")),
                lastAssessmentDate = c.getString(c.getColumnIndexOrThrow("last_assessment_date"))
            )
        }
    }

    fun saveConsent(consent: ConsentRecord) {
        val cv = ContentValues().apply {
            put("version", consent.version)
            put("timestamp", consent.timestamp)
            put("photos", if (consent.photosConsent) 1 else 0)
            put("voice", if (consent.voiceConsent) 1 else 0)
            put("location", if (consent.locationConsent) 1 else 0)
            put("ai_processing", if (consent.aiProcessingConsent) 1 else 0)
        }
        writableDatabase.insert("consent_records", null, cv)
    }

    fun getLatestConsent(): ConsentRecord? {
        readableDatabase.rawQuery("SELECT * FROM consent_records ORDER BY id DESC LIMIT 1", null).use { c ->
            if (!c.moveToFirst()) return null
            return ConsentRecord(
                version = c.getString(c.getColumnIndexOrThrow("version")),
                timestamp = c.getString(c.getColumnIndexOrThrow("timestamp")),
                photosConsent = c.getInt(c.getColumnIndexOrThrow("photos")) == 1,
                voiceConsent = c.getInt(c.getColumnIndexOrThrow("voice")) == 1,
                locationConsent = c.getInt(c.getColumnIndexOrThrow("location")) == 1,
                aiProcessingConsent = c.getInt(c.getColumnIndexOrThrow("ai_processing")) == 1
            )
        }
    }

    fun insertCoCaregiver(member: CoCaregiver) {
        val cv = ContentValues().apply {
            put("name", member.name)
            put("relation", member.relation)
            put("role", member.role.name)
        }
        writableDatabase.insert("co_caregivers", null, cv)
    }

    fun getCoCaregivers(): List<CoCaregiver> {
        val list = mutableListOf<CoCaregiver>()
        readableDatabase.rawQuery("SELECT * FROM co_caregivers ORDER BY id ASC", null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    CoCaregiver(
                        id = c.getLong(c.getColumnIndexOrThrow("id")),
                        name = c.getString(c.getColumnIndexOrThrow("name")),
                        relation = c.getString(c.getColumnIndexOrThrow("relation")),
                        role = CaregiverRole.valueOf(c.getString(c.getColumnIndexOrThrow("role")))
                    )
                )
            }
        }
        return list
    }

    fun insertRoutineItem(item: RoutineItem): Long {
        val cv = ContentValues().apply {
            put("time_slot", item.timeSlot)
            put("title_en", item.titleEn)
            put("title_ru", item.titleRu)
            put("title_ur", item.titleUr)
            put("category", item.category.name)
            put("has_voice", if (item.hasFamiliarVoiceNote) 1 else 0)
            put("voice_label", item.voiceNoteLabel)
            put("completed_today", if (item.completedToday) 1 else 0)
        }
        return writableDatabase.insert("routine_items", null, cv)
    }

    fun updateRoutineCompleted(id: Long, completed: Boolean) {
        val cv = ContentValues().apply { put("completed_today", if (completed) 1 else 0) }
        writableDatabase.update("routine_items", cv, "id = ?", arrayOf(id.toString()))
    }

    fun getRoutineItems(): List<RoutineItem> {
        val list = mutableListOf<RoutineItem>()
        readableDatabase.rawQuery("SELECT * FROM routine_items ORDER BY id ASC", null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    RoutineItem(
                        id = c.getLong(c.getColumnIndexOrThrow("id")),
                        timeSlot = c.getString(c.getColumnIndexOrThrow("time_slot")),
                        titleEn = c.getString(c.getColumnIndexOrThrow("title_en")),
                        titleRu = c.getString(c.getColumnIndexOrThrow("title_ru")),
                        titleUr = c.getString(c.getColumnIndexOrThrow("title_ur")),
                        category = RoutineCategory.valueOf(c.getString(c.getColumnIndexOrThrow("category"))),
                        hasFamiliarVoiceNote = c.getInt(c.getColumnIndexOrThrow("has_voice")) == 1,
                        voiceNoteLabel = c.getString(c.getColumnIndexOrThrow("voice_label")),
                        completedToday = c.getInt(c.getColumnIndexOrThrow("completed_today")) == 1
                    )
                )
            }
        }
        return list
    }

    fun insertGameSession(session: GameSession): Long {
        val cv = ContentValues().apply {
            put("timestamp", session.timestamp)
            put("game_type", session.gameType.name)
            put("difficulty_level", session.difficultyLevel)
            put("accuracy_pct", session.accuracyPct)
            put("avg_response_sec", session.avgResponseTimeSec)
            put("distress_flagged", if (session.distressFlagged) 1 else 0)
        }
        return writableDatabase.insert("game_sessions", null, cv)
    }

    fun getGameSessions(): List<GameSession> {
        val list = mutableListOf<GameSession>()
        readableDatabase.rawQuery("SELECT * FROM game_sessions ORDER BY id DESC", null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    GameSession(
                        id = c.getLong(c.getColumnIndexOrThrow("id")),
                        timestamp = c.getString(c.getColumnIndexOrThrow("timestamp")),
                        gameType = GameType.valueOf(c.getString(c.getColumnIndexOrThrow("game_type"))),
                        difficultyLevel = c.getInt(c.getColumnIndexOrThrow("difficulty_level")),
                        accuracyPct = c.getDouble(c.getColumnIndexOrThrow("accuracy_pct")),
                        avgResponseTimeSec = c.getDouble(c.getColumnIndexOrThrow("avg_response_sec")),
                        distressFlagged = c.getInt(c.getColumnIndexOrThrow("distress_flagged")) == 1
                    )
                )
            }
        }
        return list
    }

    fun insertBehaviourLog(log: BehaviourLog): Long {
        val cv = ContentValues().apply {
            put("timestamp", log.timestamp)
            put("raw_note", log.rawNote)
            put("detected_language", log.detectedLanguage)
            put("behaviour_type", log.behaviourType.name)
            put("time_of_day", log.timeOfDay)
            put("possible_context", log.possibleContext)
            put("trigger_tags", log.triggerTags.joinToString(","))
            put("severity", log.severity)
        }
        return writableDatabase.insert("behaviour_logs", null, cv)
    }

    fun getBehaviourLogs(): List<BehaviourLog> {
        val list = mutableListOf<BehaviourLog>()
        readableDatabase.rawQuery("SELECT * FROM behaviour_logs ORDER BY id DESC", null).use { c ->
            while (c.moveToNext()) {
                val rawTags = c.getString(c.getColumnIndexOrThrow("trigger_tags"))
                list.add(
                    BehaviourLog(
                        id = c.getLong(c.getColumnIndexOrThrow("id")),
                        timestamp = c.getString(c.getColumnIndexOrThrow("timestamp")),
                        rawNote = c.getString(c.getColumnIndexOrThrow("raw_note")),
                        detectedLanguage = c.getString(c.getColumnIndexOrThrow("detected_language")),
                        behaviourType = BehaviourType.valueOf(c.getString(c.getColumnIndexOrThrow("behaviour_type"))),
                        timeOfDay = c.getString(c.getColumnIndexOrThrow("time_of_day")),
                        possibleContext = c.getString(c.getColumnIndexOrThrow("possible_context")),
                        triggerTags = rawTags.split(",").filter { it.isNotBlank() },
                        severity = c.getInt(c.getColumnIndexOrThrow("severity"))
                    )
                )
            }
        }
        return list
    }

    fun saveSafeZoneConfig(cfg: SafeZoneConfig) {
        val cv = ContentValues().apply {
            put("id", 1)
            put("center_lat", cfg.centerLat)
            put("center_lng", cfg.centerLng)
            put("radius_meters", cfg.radiusMeters)
            put("location_name", cfg.locationName)
            put("is_active", if (cfg.isActive) 1 else 0)
        }
        writableDatabase.insertWithOnConflict("safe_zone_config", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getSafeZoneConfig(): SafeZoneConfig {
        readableDatabase.rawQuery("SELECT * FROM safe_zone_config LIMIT 1", null).use { c ->
            if (!c.moveToFirst()) return SafeZoneConfig()
            return SafeZoneConfig(
                centerLat = c.getDouble(c.getColumnIndexOrThrow("center_lat")),
                centerLng = c.getDouble(c.getColumnIndexOrThrow("center_lng")),
                radiusMeters = c.getInt(c.getColumnIndexOrThrow("radius_meters")),
                locationName = c.getString(c.getColumnIndexOrThrow("location_name")),
                isActive = c.getInt(c.getColumnIndexOrThrow("is_active")) == 1
            )
        }
    }

    fun insertSafeZoneEvent(event: SafeZoneEvent): Long {
        val cv = ContentValues().apply {
            put("timestamp", event.timestamp)
            put("distance_meters", event.distanceMeters)
            put("radius_meters", event.radiusMeters)
            put("is_outside", if (event.isOutside) 1 else 0)
            put("alert_delay_ms", event.alertDelayMs)
            put("battery_pct", event.batteryLevelPct)
            put("note", event.note)
        }
        return writableDatabase.insert("safe_zone_events", null, cv)
    }

    fun getSafeZoneEvents(): List<SafeZoneEvent> {
        val list = mutableListOf<SafeZoneEvent>()
        readableDatabase.rawQuery("SELECT * FROM safe_zone_events ORDER BY id DESC", null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    SafeZoneEvent(
                        id = c.getLong(c.getColumnIndexOrThrow("id")),
                        timestamp = c.getString(c.getColumnIndexOrThrow("timestamp")),
                        distanceMeters = c.getDouble(c.getColumnIndexOrThrow("distance_meters")),
                        radiusMeters = c.getInt(c.getColumnIndexOrThrow("radius_meters")),
                        isOutside = c.getInt(c.getColumnIndexOrThrow("is_outside")) == 1,
                        alertDelayMs = c.getLong(c.getColumnIndexOrThrow("alert_delay_ms")),
                        batteryLevelPct = c.getInt(c.getColumnIndexOrThrow("battery_pct")),
                        note = c.getString(c.getColumnIndexOrThrow("note"))
                    )
                )
            }
        }
        return list
    }

    companion object {
        private const val DB_NAME = "memorelle_care.db"
        private const val DB_VERSION = 1
    }
}
