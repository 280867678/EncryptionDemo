package com.example.encryption;


/**
 * 生成加密密钥和 IV
 */
import android.util.Log;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.security.SecureRandom;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

public class HLSEncryptionHelper {

    public static class EncryptionKeys {
        public String key;
        public String iv;
        public String keyFilePath;

        public EncryptionKeys(String key, String iv, String keyFilePath) {
            this.key = key;
            this.iv = iv;
            this.keyFilePath = keyFilePath;
        }
    }

    public static EncryptionKeys generateEncryptionKeys(String outputDir) {
        try {
            // 生成 16 字节的随机密钥
            KeyGenerator keyGen = KeyGenerator.getInstance("AES");
            keyGen.init(128);
            SecretKey secretKey = keyGen.generateKey();
            String key = bytesToHex(secretKey.getEncoded());

            // 生成 16 字节的随机 IV
            byte[] ivBytes = new byte[16];
            new SecureRandom().nextBytes(ivBytes);
            String iv = bytesToHex(ivBytes);

            // 创建密钥文件
            String keyFilePath = outputDir + "/encryption.key";
            saveKeyToFile(key, keyFilePath);

            return new EncryptionKeys(key, iv, keyFilePath);

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate encryption keys", e);
        }
    }

    private static void saveKeyToFile(String key, String filePath) {
        try {
            File keyFile = new File(filePath);
            FileWriter writer = new FileWriter(keyFile);
            writer.write(key);
            writer.close();
            Log.i("KeyGeneration", "Encryption key saved to: " + filePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save key file", e);
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
