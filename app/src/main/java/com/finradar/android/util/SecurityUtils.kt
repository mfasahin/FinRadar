package com.finradar.android.util

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.ProviderException
import java.util.UUID

object SecurityUtils {
    private const val TAG = "SecurityUtils"
    private const val PREFS_FILE = "secure_prefs"
    private const val KEY_DB_PASSPHRASE = "db_passphrase"

    /**
     * Returns the SQLCipher passphrase, creating it on first use.
     *
     * The passphrase is stored in [EncryptedSharedPreferences], whose keys are
     * encrypted with an Android Keystore key. That Keystore key is deleted when
     * the app is uninstalled and can never be backed up. If an old copy of the
     * prefs file comes back (Auto Backup restore, device transfer) it can't be
     * decrypted any more, and neither can the database it protected. In that
     * case both are deleted and the app starts with an empty database instead
     * of crashing on every launch.
     */
    fun getDatabasePassphrase(context: Context, databaseName: String): String {
        val prefs = try {
            openSecurePrefs(context)
        } catch (e: GeneralSecurityException) {
            resetUnreadableStorage(context, databaseName, e)
        } catch (e: IOException) {
            resetUnreadableStorage(context, databaseName, e)
        } catch (e: ProviderException) {
            resetUnreadableStorage(context, databaseName, e)
        }

        prefs.getString(KEY_DB_PASSPHRASE, null)?.let { return it }

        // No passphrase yet. A database file without its passphrase can never be
        // opened (e.g. only the database was restored), so start it fresh.
        if (context.getDatabasePath(databaseName).exists()) {
            Log.w(TAG, "Database exists without a passphrase; deleting it")
            context.deleteDatabase(databaseName)
        }
        val passphrase = UUID.randomUUID().toString() + UUID.randomUUID().toString()
        // commit(): the passphrase must be on disk before the database is encrypted with it.
        prefs.edit().putString(KEY_DB_PASSPHRASE, passphrase).commit()
        return passphrase
    }

    private fun openSecurePrefs(context: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        return EncryptedSharedPreferences.create(
            context,
            PREFS_FILE,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    private fun resetUnreadableStorage(
        context: Context,
        databaseName: String,
        cause: Exception
    ): SharedPreferences {
        Log.w(TAG, "Encrypted storage can't be decrypted; resetting it", cause)
        context.deleteSharedPreferences(PREFS_FILE)
        context.deleteDatabase(databaseName)
        return openSecurePrefs(context)
    }
}
