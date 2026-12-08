package com.soraya.fthangouts.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.soraya.fthangouts.data.HangoutsContract.MessageEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * Guarda y lee el historial de mensajes de cada contacto.
 */
public class MessageRepository {

    private final DatabaseHelper helper;

    public MessageRepository(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    /** Conversación completa con un contacto, del mensaje más antiguo al más reciente. */
    public List<Message> getConversation(long contactId) {
        List<Message> messages = new ArrayList<>();
        try (Cursor cursor = helper.getReadableDatabase().query(
                MessageEntry.TABLE, null,
                MessageEntry.CONTACT_ID + " = ?", new String[]{String.valueOf(contactId)},
                null, null,
                MessageEntry.DATE + " ASC, " + MessageEntry.ID + " ASC")) {
            while (cursor.moveToNext()) {
                messages.add(new Message(
                        cursor.getLong(cursor.getColumnIndexOrThrow(MessageEntry.ID)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(MessageEntry.CONTACT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(MessageEntry.BODY)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(MessageEntry.DATE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(MessageEntry.OUTGOING)) == 1));
            }
        }
        return messages;
    }

    public long insert(long contactId, String body, boolean outgoing, long date) {
        ContentValues values = new ContentValues();
        values.put(MessageEntry.CONTACT_ID, contactId);
        values.put(MessageEntry.BODY, body);
        values.put(MessageEntry.DATE, date);
        values.put(MessageEntry.OUTGOING, outgoing ? 1 : 0);
        return helper.getWritableDatabase().insert(MessageEntry.TABLE, null, values);
    }
}
