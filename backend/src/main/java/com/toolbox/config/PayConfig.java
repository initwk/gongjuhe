package com.toolbox.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Data
@Component
public class PayConfig {

    private Wechat wechat;
    private Alipay alipay;

    @Data
    public static class Wechat {
        private String appid;
        private String mchid;
        private String apikey;
        private String notifyUrl;
    }

    @Data
    public static class Alipay {
        private String appid;
        private String privateKey;
        private String publicKey;
        private String notifyUrl;
    }

    @Autowired
    public PayConfig(
            @Value("${pay.wechat.appid:}") String wxAppid,
            @Value("${pay.wechat.mchid:}") String wxMchid,
            @Value("${pay.wechat.apikey:}") String wxApikey,
            @Value("${pay.wechat.notify-url:}") String wxNotifyUrl,
            @Value("${pay.alipay.appid:}") String aliAppid,
            @Value("${pay.alipay.private-key:}") String aliPrivateKey,
            @Value("${pay.alipay.public-key:}") String aliPublicKey,
            @Value("${pay.alipay.notify-url:}") String aliNotifyUrl
    ) {
        this.wechat = new Wechat();
        this.wechat.setAppid(wxAppid);
        this.wechat.setMchid(wxMchid);
        this.wechat.setApikey(wxApikey);
        this.wechat.setNotifyUrl(wxNotifyUrl);

        this.alipay = new Alipay();
        this.alipay.setAppid(aliAppid);
        this.alipay.setPrivateKey(aliPrivateKey);
        this.alipay.setPublicKey(aliPublicKey);
        this.alipay.setNotifyUrl(aliNotifyUrl);
    }
}
