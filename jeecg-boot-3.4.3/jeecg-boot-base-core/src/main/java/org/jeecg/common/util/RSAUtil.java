package org.jeecg.common.util;

import cn.hutool.core.lang.Pair;
import cn.hutool.crypto.ProviderFactory;
import org.apache.commons.lang.StringUtils;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.io.UnsupportedEncodingException;
import java.security.*;
import java.util.Base64;

public class RSAUtil {

    private static final String ALGORITHM = "RSA";

    private static final int KEY_SIZE = 1024;

    private static KeyPair RSA_KEY_PAIR;

    private static Pair<PublicKey, String> PUBLIC_KEY_PAIR;

    private static Pair<PrivateKey, String> PRIVATE_KEY_PAIR;

    private static final Base64.Encoder encoder = Base64.getEncoder();

    private static final Base64.Decoder decoder = Base64.getDecoder();

    static {
        try {
            Provider provider = ProviderFactory.createBouncyCastleProvider();

            Security.addProvider(provider);

            KeyPairGenerator generator = KeyPairGenerator.getInstance(ALGORITHM, provider);
            generator.initialize(KEY_SIZE, new SecureRandom());
            RSA_KEY_PAIR = generator.generateKeyPair();

            PublicKey publicKey = RSA_KEY_PAIR.getPublic();
            PUBLIC_KEY_PAIR = new Pair<>(publicKey, encoder.encodeToString(publicKey.getEncoded()));

            PrivateKey privateKey = RSA_KEY_PAIR.getPrivate();
            PRIVATE_KEY_PAIR = new Pair<>(privateKey, encoder.encodeToString(privateKey.getEncoded()));
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
    }

    public static String getPublicKey() {
        return PUBLIC_KEY_PAIR.getValue();
    }

    public static String getPrivateKey() {
        return PRIVATE_KEY_PAIR.getValue();
    }

    public static String decryptWithPrivate(String encryptText) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException, BadPaddingException, IllegalBlockSizeException {
        if (StringUtils.isBlank(encryptText)) {
            return null;
        }
        byte[] textBytes = decoder.decode(encryptText.getBytes());

        Provider provider = ProviderFactory.createBouncyCastleProvider();

        Security.addProvider(provider);

        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding", provider);

        PrivateKey privateKey = RSA_KEY_PAIR.getPrivate();
        cipher.init(Cipher.DECRYPT_MODE, privateKey);

        return new String(cipher.doFinal(textBytes));
    }

//    public static byte[] encrypt(String plaintext) throws UnsupportedEncodingException {
//        String encode = URLEncoder.encode(plaintext, "UTF-8");
//
//        RSAPublicKey publicKey = (RSAPublicKey) RSA_KEY_PAIR.getPublic();
//
//        BigInteger e = publicKey.getPublicExponent();
//
//        BigInteger n = publicKey.getModulus();
//
//        BigInteger m = new BigInteger(encode.getBytes());
//
//        return m.modPow(e, n).toByteArray();
//    }

//    public static String decrypt(byte[] cipherText) throws UnsupportedEncodingException {
//        RSAPrivateKey privateKey = (RSAPrivateKey) RSA_KEY_PAIR.getPrivate();
//
//        BigInteger d = privateKey.getPrivateExponent();
//        BigInteger n = privateKey.getModulus();
//
//        BigInteger c = new BigInteger(cipherText);
//        BigInteger m = c.modPow(d, n);
//
//        return URLDecoder.decode(new String(m.toByteArray()), "UTF-8");
//    }

    public static void main(String[] args) throws UnsupportedEncodingException {
        String password = "123456";
        //byte[] buffer = RSAUtil.encrypt(password);
        System.out.println(RSAUtil.getPublicKey());
    }

}
