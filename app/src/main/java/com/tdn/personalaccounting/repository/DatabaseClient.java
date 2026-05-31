package com.tdn.personalaccounting.repository;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.room.Room;

import com.tdn.personalaccounting.util.Constants;
import com.tdn.personalaccounting.util.SecurityUtils;

import net.zetetic.database.sqlcipher.SQLiteDatabase;
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory;

public class DatabaseClient {

    private static DatabaseClient mInstance;
    private AppDatabase appDatabase;
    private final Context context;
    private final MutableLiveData<AppDatabase> dbObservable = new MutableLiveData<>();

    private DatabaseClient(Context context) {
        this.context = context.getApplicationContext();
        initializeDatabase();
    }

    private void initializeDatabase() {
        System.loadLibrary("sqlcipher");
        String dbName = Constants.getDatabaseName(context);

        if (appDatabase != null) {
            appDatabase.close();
        }

        java.io.File dbFile = context.getDatabasePath(dbName);
        byte[] passphrase = SecurityUtils.getDatabasePassphrase(context);

        StringBuilder hexKeyBuilder = new StringBuilder();
        for (byte b : passphrase) {
            hexKeyBuilder.append(String.format("%02x", b));
        }
        String hexKey = hexKeyBuilder.toString();

        if (dbFile.exists()) {
            if (isPlainSQLite(dbFile)) {
                try {
                    // It's a plain SQLite database. Encrypt it using SQLCipher.
                    SQLiteDatabase db = SQLiteDatabase.openOrCreateDatabase(dbFile, "", null, null);

                    // Disable WAL and merge into main file before export
                    db.rawExecSQL("PRAGMA journal_mode = DELETE;");

                    java.io.File tempDbFile = new java.io.File(dbFile.getAbsolutePath() + "_temp");
                    if (tempDbFile.exists()) tempDbFile.delete();

                    db.rawExecSQL(String.format("ATTACH DATABASE '%s' AS encrypted KEY \"x'%s'\";", tempDbFile.getAbsolutePath(), hexKey));
                    db.rawExecSQL("SELECT sqlcipher_export('encrypted');");
                    db.rawExecSQL("DETACH DATABASE encrypted;");
                    db.close();

                    // Delete the plain DB and its sidecars if any
                    dbFile.delete();
                    new java.io.File(dbFile.getAbsolutePath() + "-wal").delete();
                    new java.io.File(dbFile.getAbsolutePath() + "-shm").delete();

                    if (!tempDbFile.renameTo(dbFile)) {
                        android.util.Log.e("DatabaseClient", "Failed to rename temp encrypted database");
                    }
                } catch (Exception e) {
                    android.util.Log.e("DatabaseClient", "Failed to migrate plain SQLite to SQLCipher", e);
                }
            }
        }

        SupportOpenHelperFactory factory = new SupportOpenHelperFactory(passphrase);

        appDatabase = Room.databaseBuilder(context, AppDatabase.class, dbName).openHelperFactory(factory).fallbackToDestructiveMigration().build();
        dbObservable.postValue(appDatabase);
    }

    private boolean isPlainSQLite(java.io.File file) {
        try (java.io.FileInputStream fis = new java.io.FileInputStream(file)) {
            byte[] header = new byte[16];
            if (fis.read(header) == 16) {
                String s = new String(header, java.nio.charset.StandardCharsets.US_ASCII);
                return s.startsWith("SQLite format 3");
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    public static synchronized DatabaseClient getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new DatabaseClient(context);
        }
        return mInstance;
    }

    public AppDatabase getAppDatabase() {
        return appDatabase;
    }

    public LiveData<AppDatabase> getDbObservable() {
        return dbObservable;
    }

    public void switchProfile(String profileName) {
        SharedPreferences prefs = context.getSharedPreferences(Constants.GLOBAL_PREFS, Context.MODE_PRIVATE);
        prefs.edit().putString(Constants.CURRENT_PROFILE_KEY, profileName).apply();
        initializeDatabase();
    }

    public AppDatabase getDatabaseForProfile(String profileName) {
        String dbName = "PersonalAccounting_" + profileName;
        byte[] passphrase = SecurityUtils.getDatabasePassphrase(context);
        SupportOpenHelperFactory factory = new SupportOpenHelperFactory(passphrase);

        return Room.databaseBuilder(context, AppDatabase.class, dbName)
                .openHelperFactory(factory)
                .fallbackToDestructiveMigration()
                .build();
    }
}
