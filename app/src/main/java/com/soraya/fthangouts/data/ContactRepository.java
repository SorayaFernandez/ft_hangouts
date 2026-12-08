package com.soraya.fthangouts.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.soraya.fthangouts.data.HangoutsContract.ContactEntry;
import com.soraya.fthangouts.data.HangoutsContract.MessageEntry;
import com.soraya.fthangouts.util.PhoneUtils;
import com.soraya.fthangouts.util.PhotoStorage;

import java.util.ArrayList;
import java.util.List;

/**
 * Todas las operaciones sobre la tabla de contactos.
 */
public class ContactRepository {

    // Lista de contactos junto con su último mensaje, para el resumen de la pantalla principal
    private static final String SQL_ALL_WITH_LAST_MESSAGE =
            "SELECT c.*, (SELECT m." + MessageEntry.BODY
                    + " FROM " + MessageEntry.TABLE + " m"
                    + " WHERE m." + MessageEntry.CONTACT_ID + " = c." + ContactEntry.ID
                    + " ORDER BY m." + MessageEntry.DATE + " DESC, m." + MessageEntry.ID + " DESC"
                    + " LIMIT 1) AS " + ContactEntry.LAST_MESSAGE
                    + " FROM " + ContactEntry.TABLE + " c"
                    + " ORDER BY c." + ContactEntry.FIRST_NAME + " COLLATE NOCASE, c."
                    + ContactEntry.LAST_NAME + " COLLATE NOCASE";

    private final DatabaseHelper helper;

    public ContactRepository(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    public List<Contact> getAll() {
        List<Contact> contacts = new ArrayList<>();
        try (Cursor cursor = helper.getReadableDatabase().rawQuery(SQL_ALL_WITH_LAST_MESSAGE, null)) {
            while (cursor.moveToNext()) {
                contacts.add(fromCursor(cursor));
            }
        }
        return contacts;
    }

    /** Devuelve el contacto o null si ya no existe. */
    public Contact getById(long id) {
        try (Cursor cursor = helper.getReadableDatabase().query(
                ContactEntry.TABLE, null,
                ContactEntry.ID + " = ?", new String[]{String.valueOf(id)},
                null, null, null)) {
            return cursor.moveToFirst() ? fromCursor(cursor) : null;
        }
    }

    /**
     * Busca un contacto por número. Se comparan solo los dígitos finales,
     * así "+34 600 11 22 33" y "600112233" se consideran el mismo número.
     */
    public Contact findByPhone(String phone) {
        for (Contact contact : getAll()) {
            if (PhoneUtils.isSameNumber(contact.getPhone(), phone)) {
                return contact;
            }
        }
        return null;
    }

    public long insert(Contact contact) {
        long id = helper.getWritableDatabase().insert(ContactEntry.TABLE, null, toValues(contact));
        contact.setId(id);
        return id;
    }

    public void update(Contact contact) {
        helper.getWritableDatabase().update(
                ContactEntry.TABLE, toValues(contact),
                ContactEntry.ID + " = ?", new String[]{String.valueOf(contact.getId())});
    }

    /** Borra el contacto, sus mensajes (en cascada) y su foto. */
    public void delete(Contact contact) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.delete(ContactEntry.TABLE, ContactEntry.ID + " = ?",
                new String[]{String.valueOf(contact.getId())});
        PhotoStorage.delete(contact.getPhotoPath());
    }

    private static ContentValues toValues(Contact contact) {
        ContentValues values = new ContentValues();
        values.put(ContactEntry.FIRST_NAME, contact.getFirstName());
        values.put(ContactEntry.LAST_NAME, contact.getLastName());
        values.put(ContactEntry.PHONE, contact.getPhone());
        values.put(ContactEntry.EMAIL, contact.getEmail());
        values.put(ContactEntry.ADDRESS, contact.getAddress());
        values.put(ContactEntry.NOTES, contact.getNotes());
        values.put(ContactEntry.PHOTO_PATH, contact.getPhotoPath());
        return values;
    }

    private static Contact fromCursor(Cursor cursor) {
        Contact contact = new Contact();
        contact.setId(cursor.getLong(cursor.getColumnIndexOrThrow(ContactEntry.ID)));
        contact.setFirstName(cursor.getString(cursor.getColumnIndexOrThrow(ContactEntry.FIRST_NAME)));
        contact.setLastName(cursor.getString(cursor.getColumnIndexOrThrow(ContactEntry.LAST_NAME)));
        contact.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(ContactEntry.PHONE)));
        contact.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(ContactEntry.EMAIL)));
        contact.setAddress(cursor.getString(cursor.getColumnIndexOrThrow(ContactEntry.ADDRESS)));
        contact.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(ContactEntry.NOTES)));
        contact.setPhotoPath(cursor.getString(cursor.getColumnIndexOrThrow(ContactEntry.PHOTO_PATH)));

        // Solo existe en la consulta de la lista
        int lastMessageIndex = cursor.getColumnIndex(ContactEntry.LAST_MESSAGE);
        if (lastMessageIndex >= 0) {
            contact.setLastMessage(cursor.getString(lastMessageIndex));
        }
        return contact;
    }
}
