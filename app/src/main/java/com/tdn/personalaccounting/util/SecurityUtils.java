package com.tdn.personalaccounting.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import java.security.KeyStore;
import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public class SecurityUtils {

    private static final String KEY_ALIAS = "DB_KEY";
    private static final String AndroidKeyStore = "AndroidKeyStore";
    private static final String AES_MODE = "AES/GCM/NoPadding";

    public static byte[] getDatabasePassphrase(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(Constants.GLOBAL_PREFS, Context.MODE_PRIVATE);
        String encryptedPassphrase = prefs.getString(Constants.DB_PASSPHRASE_KEY, null);

        if (encryptedPassphrase == null) {
            byte[] passphrase = generateRandomPassphrase();
            savePassphrase(context, passphrase);
            return passphrase;
        }

        return decryptPassphrase(encryptedPassphrase);
    }

    private static byte[] generateRandomPassphrase() {
        byte[] passphrase = new byte[32];
        new SecureRandom().nextBytes(passphrase);
        return passphrase;
    }

    private static void savePassphrase(Context context, byte[] passphrase) {
        try {
            KeyStore keyStore = KeyStore.getInstance(AndroidKeyStore);
            keyStore.load(null);

            if (!keyStore.containsAlias(KEY_ALIAS)) {
                KeyGenerator keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, AndroidKeyStore);
                keyGenerator.init(new KeyGenParameterSpec.Builder(KEY_ALIAS,
                        KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .build());
                keyGenerator.generateKey();
            }

            SecretKey secretKey = (SecretKey) keyStore.getKey(KEY_ALIAS, null);
            Cipher cipher = Cipher.getInstance(AES_MODE);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] iv = cipher.getIV();
            byte[] encryptedBytes = cipher.doFinal(passphrase);

            String encryptedString = Base64.encodeToString(encryptedBytes, Base64.NO_WRAP);
            String ivString = Base64.encodeToString(iv, Base64.NO_WRAP);

            context.getSharedPreferences(Constants.GLOBAL_PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putString(Constants.DB_PASSPHRASE_KEY, ivString + ":" + encryptedString)
                    .apply();

        } catch (Exception e) {
            throw new RuntimeException("Failed to encrypt passphrase", e);
        }
    }

    private static byte[] decryptPassphrase(String encryptedData) {
        try {
            String[] parts = encryptedData.split(":");
            byte[] iv = Base64.decode(parts[0], Base64.NO_WRAP);
            byte[] encryptedBytes = Base64.decode(parts[1], Base64.NO_WRAP);

            KeyStore keyStore = KeyStore.getInstance(AndroidKeyStore);
            keyStore.load(null);
            SecretKey secretKey = (SecretKey) keyStore.getKey(KEY_ALIAS, null);

            Cipher cipher = Cipher.getInstance(AES_MODE);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(128, iv));
            return cipher.doFinal(encryptedBytes);

        } catch (Exception e) {
            throw new RuntimeException("Failed to decrypt passphrase", e);
        }
    }
}
