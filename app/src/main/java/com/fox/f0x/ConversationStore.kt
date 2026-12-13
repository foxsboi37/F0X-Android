package com.fox.f0x

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteOpenHelper

internal const val MAX_MESSAGES_IN_MEMORY = 500

internal data class SavedMessage(
    val id: Long,
    val text: String,
    val fromUser: Boolean,
    val createdAt: Long
)

internal class ConversationStore(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION) {
    private val appContext = context.applicationContext

    override fun onCreate(database: SQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE $TABLE_MESSAGES (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TEXT TEXT NOT NULL,
                $COLUMN_FROM_USER INTEGER NOT NULL,
                $COLUMN_CREATED_AT INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(database: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        throw SQLiteException("No migration is defined from schema $oldVersion to $newVersion.")
    }

    fun historyEnabled(): Boolean = preferences().getBoolean(KEY_HISTORY_ENABLED, true)

    fun setHistoryEnabled(enabled: Boolean) {
        val saved = preferences().edit()
            .putBoolean(KEY_HISTORY_ENABLED, enabled)
            .commit()
        if (!saved) throw SQLiteException("Could not save the conversation history setting.")
    }

    fun loadMessages(): List<SavedMessage> {
        val messages = mutableListOf<SavedMessage>()
        readableDatabase.query(
            TABLE_MESSAGES,
            arrayOf(COLUMN_ID, COLUMN_TEXT, COLUMN_FROM_USER, COLUMN_CREATED_AT),
            null,
            null,
            null,
            null,
            "$COLUMN_CREATED_AT DESC, $COLUMN_ID DESC",
            MAX_MESSAGES_IN_MEMORY.toString()
        ).use { cursor ->
            while (cursor.moveToNext()) {
                messages += SavedMessage(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    text = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEXT)),
                    fromUser = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_FROM_USER)) != 0,
                    createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT))
                )
            }
        }
        messages.reverse()
        return messages
    }

    fun saveMessage(text: String, fromUser: Boolean, createdAt: Long) {
        val values = ContentValues().apply {
            put(COLUMN_TEXT, text)
            put(COLUMN_FROM_USER, if (fromUser) 1 else 0)
            put(COLUMN_CREATED_AT, createdAt)
        }
        writableDatabase.insertOrThrow(TABLE_MESSAGES, null, values)
    }

    fun clearMessages() {
        writableDatabase.delete(TABLE_MESSAGES, null, null)
    }

    private fun preferences() =
        appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val DATABASE_NAME = "f0x_conversations.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_MESSAGES = "conversation_messages"
        private const val COLUMN_ID = "id"
        private const val COLUMN_TEXT = "text"
        private const val COLUMN_FROM_USER = "from_user"
        private const val COLUMN_CREATED_AT = "created_at"
        private const val PREFERENCES_NAME = "f0x_preferences"
        private const val KEY_HISTORY_ENABLED = "conversation_history_enabled"
    }
}
