package com.soraya.fthangouts.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.soraya.fthangouts.data.HangoutsContract.ContactEntry;
import com.soraya.fthangouts.data.HangoutsContract.MessageEntry;

/**
 * Crea y abre la base de datos SQLite propia de la app.
 * No se usa la agenda del sistema: los contactos viven solo aquí.
 */
public final class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "hangouts.db";
    private static final int DB_VERSION = 1;

    private static final String SQL_CREATE_CONTACTS =
            "CREATE TABLE " + ContactEntry.TABLE + " ("
                    + ContactEntry.ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + ContactEntry.FIRST_NAME + " TEXT NOT NULL, "
                    + ContactEntry.LAST_NAME + " TEXT, "
                    + ContactEntry.PHONE + " TEXT NOT NULL, "
                    + ContactEntry.EMAIL + " TEXT, "
                    + ContactEntry.ADDRESS + " TEXT, "
                    + ContactEntry.NOTES + " TEXT, "
                    + ContactEntry.PHOTO_PATH + " TEXT)";

    // Al borrar un contacto se borra también su conversación (ON DELETE CASCADE)
    private static final String SQL_CREATE_MESSAGES =
            "CREATE TABLE " + MessageEntry.TABLE + " ("
                    + MessageEntry.ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + MessageEntry.CONTACT_ID + " INTEGER NOT NULL, "
                    + MessageEntry.BODY + " TEXT NOT NULL, "
                    + MessageEntry.DATE + " INTEGER NOT NULL, "
                    + MessageEntry.OUTGOING + " INTEGER NOT NULL, "
                    + "FOREIGN KEY (" + MessageEntry.CONTACT_ID + ") REFERENCES "
                    + ContactEntry.TABLE + "(" + ContactEntry.ID + ") ON DELETE CASCADE)";

    private static DatabaseHelper instance;

    /** Una sola instancia para toda la app, así no se abren conexiones de más. */
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // SQLite no activa las claves foráneas por defecto
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_CONTACTS);
        db.execSQL(SQL_CREATE_MESSAGES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + MessageEntry.TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + ContactEntry.TABLE);
        onCreate(db);
    }
}
