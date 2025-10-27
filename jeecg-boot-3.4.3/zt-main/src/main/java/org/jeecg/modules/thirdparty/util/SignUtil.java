package org.jeecg.modules.thirdparty.util;

import cn.hutool.crypto.Mode;
import cn.hutool.crypto.Padding;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.SM4;
import lombok.Data;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.jeecg.modules.thirdparty.vo.SignVo;
import org.springframework.stereotype.Component;

import javax.crypto.KeyGenerator;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;

/**
 * 加签工具类
 */
@Component
public class SignUtil {
    private static final int KEY_SIZE_128 = 128;
    private static final String ALGORITHM_SM4 = "SM4";
    private static final String AK = "fe13247f7e334b06a7bc21797b08f1d8";
    private static final String SK = "e0d2287597e0f2ce90c70341c9f803f31a1e292951f461a2dd8f5b6f36e87d4e";
    private static final String BASE_URL = "http://192.168.1.80:7999";

    /**
     * 获取加签的全部信息
     * @return
     */
    public static SignVo getSign(){
        SignVo signVo = new SignVo();
        String ts = System.currentTimeMillis()+"";
        String sign =null;
        try {
            sign = sign(ts);
            signVo.setSign(sign);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        signVo.setAk(AK);
        signVo.setTs(ts);
        signVo.setBaseUrl(BASE_URL);
        signVo.setSk(SK);
        return signVo;
    }


    /**
     * 加签处理
     * @param ts
     * @return
     * @throws NoSuchAlgorithmException
     * @throws NoSuchProviderException
     */
    private static String sign(String ts) throws NoSuchAlgorithmException, NoSuchProviderException {
        //计算ak+ts+{} 的md5值，16进制小写
        String md5 = SecureUtil.md5(AK + ts + "{}");
        //计算ts的md5值，16进制小写，并取后16位
        String lastMd5 = SecureUtil.md5(ts).substring(16);
        //sm4算法定义
        SM4 sm4 = new SM4(Mode.CBC , Padding.PKCS5Padding , generateBytes(SK.getBytes(StandardCharsets.UTF_8)) , generateBytes(lastMd5.getBytes(StandardCharsets.UTF_8)));
        //sm4加密，16进制小写
        String sign = sm4.encryptHex(md5.getBytes(StandardCharsets.UTF_8));
        return sign;
    }


    /**
     * 生成128位密钥字节数组
     * @param seed
     * @return
     * @throws NoSuchAlgorithmException
     * @throws NoSuchProviderException
     */
    private static byte[] generateBytes(byte[] seed) throws NoSuchAlgorithmException, NoSuchProviderException {
        return generateBytes(seed, KEY_SIZE_128);
    }


    /**
     * 生成一个特定位数的随机密钥字节数组
     * 防止给的密钥长度不足128位
     * @param seed
     * @param keySize
     * @return
     * @throws NoSuchAlgorithmException
     * @throws NoSuchProviderException
     */
    private static byte[] generateBytes(byte[] seed, int keySize) throws NoSuchAlgorithmException, NoSuchProviderException {
        KeyGenerator kg = KeyGenerator.getInstance(ALGORITHM_SM4, BouncyCastleProvider.PROVIDER_NAME);
        SecureRandom random = SecureRandom.getInstance("SHA1PRNG");
        if (null != seed && !"".equals(seed)) {
            random.setSeed(seed);
        }
        kg.init(keySize, random);
        return kg.generateKey().getEncoded();
    }
}
