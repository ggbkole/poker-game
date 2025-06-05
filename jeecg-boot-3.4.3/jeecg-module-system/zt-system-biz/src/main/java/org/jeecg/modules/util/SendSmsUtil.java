package org.jeecg.modules.util;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.DateUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.security.MessageDigest;

@Component
@Slf4j
public class SendSmsUtil {


    /**
     * 短信平台url 地址
     */
    private static String accUrl;
    /**
     * 短信平台登录账号
     */
    private static String accName;
    /**
     * 短信平台登录密码
     */
    private static  String accPwd;
    /**
     * 短信签名
     */
    private static  String accFlag;


    @Value("${zt.sms.acc_url}")
    public  void setAccUrl(String smsUrl) {
        accUrl = smsUrl;
    }
    @Value("${zt.sms.acc_name}")
    public  void setAccName(String smsName) {
        accName = smsName;
    }
    @Value("${zt.sms.acc_pwd}")
    public  void setAccPwd(String smsPwd) {
        accPwd = smsPwd;
    }
    @Value("${zt.sms.acc_flag}")
    public  void setAccFlag(String smsFlag) {
        accFlag = smsFlag;
    }


   private final static char[] hexDigits = { '0', '1', '2', '3', '4', '5','6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F' };

    private static String bytes2hex(byte[] bytes) {
        StringBuffer sb = new StringBuffer();
        int t;
        // 16 == bytes.length;
        for (int i = 0; i < 16; i++) {
            t = bytes[i];
            if (t < 0) {
                t += 256;
            }
            sb.append(hexDigits[(t >>> 4)]);
            sb.append(hexDigits[(t % 16)]);
        }
        return sb.toString();
    }

    public static String getMd5String(String strSrc) {
        try {
            // 确定计算方法
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            // 加密后的字符串
            return bytes2hex(md5.digest(strSrc.getBytes()));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /*
     * 发送短信
     */
    private static boolean sendSms1(String mobies,String content){
        StringBuffer sb = new StringBuffer(accUrl);
        boolean flag=false;
        String [] phoneArr = null;
        try {

            sb.append("?accName="+accName);
            sb.append("&accPwd="+ SendSmsUtil.getMd5String(accPwd));
            sb.append("&aimcodes="+mobies);
            //拼装短信内容和签名
            content=String.format("%s%s", content,accFlag);
            sb.append("&content="+ URLEncoder.encode(content,"UTF-8"));
            sb.append("&dataType=string");
            URL url = new URL(sb.toString());
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            BufferedReader in = new BufferedReader(new InputStreamReader(url.openStream()));
            String r = in.readLine().substring(0, 1);
            if ("1".equals(r)){
                flag=true;
            }


        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            log.info(String.format("短信发送异常短信参数"+accUrl+accName+accPwd+ DateUtils.getTimestamp()));
        }
        return flag;
    }

    /**
     * 根据人员信息替换内容
     * @param mobies
     * @param templateContent
     * @return
     */
    public boolean sendSms(String mobies, String templateContent) {
        return  sendSms1(mobies, templateContent);
    }



}
