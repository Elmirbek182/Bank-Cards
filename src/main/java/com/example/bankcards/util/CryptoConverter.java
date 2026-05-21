package com.example.bankcards.util;

import jakarta.persistence.AttributeConverter;

import javax.crypto.Cipher;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class CryptoConverter implements AttributeConverter<String, String> {
    private static final String Algorithm = "AES/ECB/PKCS5Padding";
    private static final byte[] key = "SecretKey99989796".getBytes();
    @Override
    public String convertToDatabaseColumn(String s) {
        if(s == null) {
            return null;
        }
        try{
            Cipher cipher = Cipher.getInstance(Algorithm);
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"));
            return Base64.getEncoder().encodeToString(cipher.doFinal(s.getBytes()));

        } catch (Exception e){
            throw new RuntimeException("Error encrypting card number");
        }
    }

    @Override
    public String convertToEntityAttribute(String s) {
        if(s == null) {
            return null;
        }
        try{
            Cipher cipher = Cipher.getInstance(Algorithm);
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"));
            return new String(cipher.doFinal(Base64.getDecoder().decode(s)));
        }catch (Exception e){
            throw new RuntimeException("Error decrypting card number");
        }

    }
}
