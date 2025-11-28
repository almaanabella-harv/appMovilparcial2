package com.example.parcial2;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * DBHelper es nuestra clase que gestiona toda la base de datos SQLite.
 * Piensa en ella como el "administrador" de tu base de datos: crea las tablas,
 * inserta datos, consulta información y mantiene todo organizado.
 */
public class DBHelper extends SQLiteOpenHelper {

    // Nombre del archivo de base de datos que se creará en el dispositivo
    private static final String DATABASE_NAME = "AppParcial.db";

    // Versión de la base de datos. Si cambias la estructura de las tablas en el futuro,
    // incrementa este número y el método onUpgrade se ejecutará automáticamente
    private static final int DATABASE_VERSION = 2; // Incrementamos de 1 a 2 para agregar columna favorito

    // ===== TABLA DE USUARIOS =====
    // Esta tabla almacenará los usuarios que pueden hacer login
    private static final String TABLE_USERS = "usuarios";
    private static final String COLUMN_USER_ID = "id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_PASSWORD = "password";

    // ===== TABLA DE REGISTROS =====
    // Esta tabla guardará los registros que el usuario cree en la pantalla principal
    private static final String TABLE_RECORDS = "registros";
    private static final String COLUMN_RECORD_ID = "id";
    private static final String COLUMN_RECORD_TEXT = "texto";
    private static final String COLUMN_RECORD_DATE = "fecha";
    private static final String COLUMN_RECORD_FAVORITE = "favorito"; // Nueva columna para marcar favoritos

    /**
     * Constructor del DBHelper.
     * Cuando creas una instancia de DBHelper, Android automáticamente verifica
     * si la base de datos existe. Si no existe, llama a onCreate(). Si existe pero
     * la versión es diferente, llama a onUpgrade().
     */
    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * onCreate se ejecuta SOLO la primera vez que se crea la base de datos.
     * Aquí es donde defines la estructura de tus tablas usando sentencias SQL.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Crear tabla de usuarios
        // PRIMARY KEY hace que el id sea único y AUTOINCREMENT lo incrementa automáticamente
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USERNAME + " TEXT NOT NULL, " +
                COLUMN_PASSWORD + " TEXT NOT NULL)";
        db.execSQL(createUsersTable);

        // Crear tabla de registros
        // DATETIME('now','localtime') guarda automáticamente la fecha y hora actual
        // favorito es 0 (false) o 1 (true) por defecto 0
        String createRecordsTable = "CREATE TABLE " + TABLE_RECORDS + " (" +
                COLUMN_RECORD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_RECORD_TEXT + " TEXT NOT NULL, " +
                COLUMN_RECORD_DATE + " DATETIME DEFAULT (DATETIME('now','localtime')), " +
                COLUMN_RECORD_FAVORITE + " INTEGER DEFAULT 0)";
        db.execSQL(createRecordsTable);

        // Insertar un usuario por defecto para que puedas hacer login sin crear registro
        // Usuario: admin, Contraseña: admin123
        insertDefaultUser(db);
    }

    /**
     * Inserta un usuario por defecto en la base de datos.
     * Esto se ejecuta solo cuando se crea la base de datos por primera vez.
     */
    private void insertDefaultUser(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, "admin");
        values.put(COLUMN_PASSWORD, "admin123");
        db.insert(TABLE_USERS, null, values);
    }

    /**
     * onUpgrade se ejecuta cuando cambias DATABASE_VERSION a un número mayor.
     * Por ahora, simplemente borra las tablas viejas y crea nuevas.
     * En una app real, migrarías los datos cuidadosamente.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECORDS);
        onCreate(db);
    }

    // ========== MÉTODOS PARA USUARIOS ==========

    /**
     * Verifica si un usuario existe con el username y password proporcionados.
     * Este método se usará en la pantalla de Login.
     *
     * @param username El nombre de usuario ingresado
     * @param password La contraseña ingresada
     * @return true si las credenciales son correctas, false si no
     */
    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        // Cursor es como un "puntero" que recorre los resultados de una consulta SQL
        // Esta consulta busca usuarios que coincidan con el username Y password dados
        Cursor cursor = db.query(
                TABLE_USERS,  // Tabla donde buscar
                new String[]{COLUMN_USER_ID},  // Columnas a devolver (solo necesitamos saber si existe)
                COLUMN_USERNAME + "=? AND " + COLUMN_PASSWORD + "=?",  // Condición WHERE
                new String[]{username, password},  // Valores que reemplazan los ? (protege contra SQL injection)
                null, null, null
        );

        // Si el cursor tiene al menos una fila, significa que encontró un usuario válido
        boolean userExists = cursor.getCount() > 0;
        cursor.close();
        db.close();

        return userExists;
    }

    /**
     * Método opcional para agregar nuevos usuarios programáticamente.
     * No es necesario para el parcial, pero puede ser útil.
     */
    public boolean addUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);

        // insert() devuelve -1 si falla, o el ID de la fila insertada si tiene éxito
        long result = db.insert(TABLE_USERS, null, values);
        db.close();

        return result != -1;
    }

    // ========== MÉTODOS PARA REGISTROS ==========

    /**
     * Guarda un nuevo registro en la base de datos.
     * Este método se usará en la pantalla principal cuando el usuario quiera guardar algo.
     *
     * @param text El texto del registro a guardar
     * @return true si se guardó correctamente, false si hubo error
     */
    public boolean addRecord(String text) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_RECORD_TEXT, text);
        // No necesitamos poner la fecha porque la tabla tiene DEFAULT (DATETIME('now','localtime'))

        long result = db.insert(TABLE_RECORDS, null, values);
        db.close();

        return result != -1;
    }

    /**
     * Obtiene todos los registros guardados en la base de datos.
     * Devuelve un Cursor que puedes recorrer para leer cada registro.
     * Este método es útil para mostrar los registros en la pantalla principal.
     *
     * @return Cursor con todos los registros, ordenados del más reciente al más antiguo
     */
    public Cursor getAllRecords() {
        SQLiteDatabase db = this.getReadableDatabase();

        // Esta consulta obtiene TODOS los registros y los ordena por fecha descendente
        // (los más nuevos primero)
        return db.query(
                TABLE_RECORDS,
                new String[]{COLUMN_RECORD_ID, COLUMN_RECORD_TEXT, COLUMN_RECORD_DATE},
                null, null, null, null,
                COLUMN_RECORD_DATE + " DESC"  // Ordenar por fecha, descendente
        );
    }

    /**
     * Cuenta cuántos registros hay en total.
     * Útil para verificar que los datos se están guardando correctamente.
     */
    public int getRecordCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_RECORDS, null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        db.close();
        return count;
    }

    /**
     * Método opcional para eliminar un registro específico por su ID.
     * No es necesario para el parcial pero puede ser útil.
     */
    public boolean deleteRecord(int recordId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_RECORDS,
                COLUMN_RECORD_ID + "=?",
                new String[]{String.valueOf(recordId)});
        db.close();

        return result > 0;
    }

    // ========== MÉTODOS NUEVOS PARA EL FINAL ==========

    /**
     * Registra un nuevo usuario en la base de datos.
     * Verifica que el usuario no exista antes de crearlo.
     *
     * @param username El nombre de usuario
     * @param email El email del usuario (opcional, puede ser vacío)
     * @param password La contraseña del usuario
     * @return true si el usuario se registró exitosamente, false si ya existe o hubo error
     */
    public boolean registerUser(String username, String email, String password) {
        // Primero verificar si el usuario ya existe
        if (checkUserExists(username)) {
            return false; // El usuario ya existe
        }

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);
        // Si quisieras agregar email a la tabla de usuarios, aquí lo pondrías

        long result = db.insert(TABLE_USERS, null, values);
        db.close();

        return result != -1;
    }

    /**
     * Verifica si un usuario ya existe en la base de datos.
     * Útil para evitar duplicados al registrarse.
     *
     * @param username El nombre de usuario a verificar
     * @return true si el usuario existe, false si no
     */
    public boolean checkUserExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COLUMN_USER_ID},
                COLUMN_USERNAME + "=?",
                new String[]{username},
                null, null, null
        );

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();

        return exists;
    }

    /**
     * Actualiza el texto de un registro existente.
     * Este método se usará en la pantalla de gestión cuando se edite una nota.
     *
     * @param recordId El ID del registro a actualizar
     * @param newText El nuevo texto de la nota
     * @return true si se actualizó correctamente, false si hubo error
     */
    public boolean updateRecord(int recordId, String newText) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_RECORD_TEXT, newText);

        int rowsAffected = db.update(
                TABLE_RECORDS,
                values,
                COLUMN_RECORD_ID + "=?",
                new String[]{String.valueOf(recordId)}
        );

        db.close();
        return rowsAffected > 0;
    }

    /**
     * Marca o desmarca un registro como favorito.
     * Alterna el estado: si estaba marcado lo desmarca, si no estaba lo marca.
     *
     * @param recordId El ID del registro
     * @return true si se actualizó correctamente, false si hubo error
     */
    public boolean toggleFavorite(int recordId) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Primero obtener el estado actual del favorito
        Cursor cursor = db.query(
                TABLE_RECORDS,
                new String[]{COLUMN_RECORD_FAVORITE},
                COLUMN_RECORD_ID + "=?",
                new String[]{String.valueOf(recordId)},
                null, null, null
        );

        boolean success = false;
        if (cursor.moveToFirst()) {
            int currentFavorite = cursor.getInt(0);
            int newFavorite = (currentFavorite == 1) ? 0 : 1; // Alternar: si es 1 → 0, si es 0 → 1

            ContentValues values = new ContentValues();
            values.put(COLUMN_RECORD_FAVORITE, newFavorite);

            int rowsAffected = db.update(
                    TABLE_RECORDS,
                    values,
                    COLUMN_RECORD_ID + "=?",
                    new String[]{String.valueOf(recordId)}
            );

            success = rowsAffected > 0;
        }

        cursor.close();
        db.close();
        return success;
    }

    /**
     * Obtiene todos los registros con información de si son favoritos o no.
     * Devuelve un Cursor con todas las columnas incluyendo la de favorito.
     *
     * @return Cursor con todos los registros ordenados por fecha descendente
     */
    public Cursor getAllRecordsWithFavorites() {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_RECORDS,
                new String[]{COLUMN_RECORD_ID, COLUMN_RECORD_TEXT, COLUMN_RECORD_DATE, COLUMN_RECORD_FAVORITE},
                null, null, null, null,
                COLUMN_RECORD_DATE + " DESC"
        );
    }

    /**
     * Obtiene solo los registros marcados como favoritos.
     * Útil si quieres mostrar una lista filtrada de favoritos.
     *
     * @return Cursor con los registros favoritos ordenados por fecha
     */
    public Cursor getFavoriteRecords() {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_RECORDS,
                new String[]{COLUMN_RECORD_ID, COLUMN_RECORD_TEXT, COLUMN_RECORD_DATE, COLUMN_RECORD_FAVORITE},
                COLUMN_RECORD_FAVORITE + "=1",
                null, null, null,
                COLUMN_RECORD_DATE + " DESC"
        );
    }
}