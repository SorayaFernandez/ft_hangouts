package com.soraya.fthangouts.data;

/**
 * Nombres de tablas y columnas de la base de datos.
 * Tenerlos en un único sitio evita errores de escritura en las consultas.
 */
public final class HangoutsContract {

    private HangoutsContract() {
    }

    public static final class ContactEntry {
        public static final String TABLE = "contacts";
        public static final String ID = "_id";
        public static final String FIRST_NAME = "first_name";
        public static final String LAST_NAME = "last_name";
        public static final String PHONE = "phone";
        public static final String EMAIL = "email";
        public static final String ADDRESS = "address";
        public static final String NOTES = "notes";
        public static final String PHOTO_PATH = "photo_path";

        // Columna calculada en la consulta de la lista (no existe en la tabla)
        public static final String LAST_MESSAGE = "last_message";

        private ContactEntry() {
        }
    }

    public static final class MessageEntry {
        public static final String TABLE = "messages";
        public static final String ID = "_id";
        public static final String CONTACT_ID = "contact_id";
        public static final String BODY = "body";
        public static final String DATE = "date";
        public static final String OUTGOING = "outgoing";

        private MessageEntry() {
        }
    }
}
