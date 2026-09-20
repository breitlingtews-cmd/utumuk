package com.utum.common.utils;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.binary.Base64;

import javax.crypto.*;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.UnsupportedEncodingException;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Map;
import java.util.TreeMap;

/**
 * RSA加密解密工具类
 *
 * @author huangboran
 * @date 2024/12/12
 */

/**
 * RSA加解密工具类
 */
public class RSAUtils {

    //需要跟公钥配对
    public static final String PRI_KEY =
            "MIIBVQIBADANBgkqhkiG9w0BAQEFAASCAT8wggE7AgEAAkEAxg1yztdK5eK7YZjR\n" +
                    "JtVuisnD+x+aZPrv/C9TlyLarlPPugXpf2nRGKdMWU3KT1DaSTIZkbUjhDfdSrQU\n" +
                    "KS+svQIDAQABAkBwQ51JjBZDmzM2TmZ4SdGAUICL780X4np4i+cpK7OjzpT5GRyo\n" +
                    "KrWRkIllArJBLfiBOfz3MZo/MTe38mVCKY6BAiEA53qWIg5fg6kmatAef4g1RaVF\n" +
                    "CGrMcw1vHxAFDz4ZL10CIQDbCGHsMLOnnk66NEcs0Nms+MC/opZ0N0dh+Bm09Mx8\n" +
                    "4QIhALsbHavdjlswKPuByoUvpk/rbUeGfEgrfbzQCCbv/Q+JAiB+1IrHVqghDlUu\n" +
                    "E2mHdOQm+d+61+3hG8VU4HIaS4pBYQIhAK9kdyRvT6mlfUPe2uKHnESHye1HTRZM\n" +
                    "zECzPBmVxcT/";

    // 加密数据和秘钥的编码方式
    public static final String UTF_8 = "UTF-8";

    public static final String RSA_ALGORITHM = "RSA/ECB/PKCS1Padding";
    public static final String RSA_ALGORITHM_NOPADDING = "RSA";

    /**
     * 非对称加密，根据公钥和原始内容产生加密内容
     */
    private static String encryptRSA(Key key, String plainText)
            throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException, UnsupportedEncodingException,
            BadPaddingException, IllegalBlockSizeException, InvalidAlgorithmParameterException {
        Cipher cipher = Cipher.getInstance(RSA_ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, key);
        return Base64.encodeBase64(cipher.doFinal(plainText.getBytes(UTF_8))).toString();
    }

    /**
     * 根据私钥和加密内容产生原始内容
     */
    private static String decryptRSA(Key key, String content) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException, DecoderException, BadPaddingException, IllegalBlockSizeException, UnsupportedEncodingException, InvalidAlgorithmParameterException {
        Cipher cipher = Cipher.getInstance(RSA_ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] contentArry = content.getBytes();
        return new String(cipher.doFinal(Base64.decodeBase64(contentArry)), UTF_8);
    }





    /**
     *  Description:默认的RSA解密方法 一般用来解密 参数 小数据
     */
    public static String decryptRSADefault(String data) {
        try{
            KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM_NOPADDING);
            byte[] privateKeyArray = PRI_KEY.getBytes();
            byte[] dataArray = data.getBytes();
            PKCS8EncodedKeySpec pkcs8EncodedKeySpec = new PKCS8EncodedKeySpec(Base64.decodeBase64(privateKeyArray));
            PrivateKey privateKey = keyFactory.generatePrivate(pkcs8EncodedKeySpec);

            Cipher cipher = Cipher.getInstance(RSA_ALGORITHM_NOPADDING);
            cipher.init(Cipher.DECRYPT_MODE, privateKey);
            return new String(cipher.doFinal(Base64.decodeBase64(dataArray)), UTF_8);
        }catch (Exception e){
            e.printStackTrace();
        }
        return "";
    }

}

