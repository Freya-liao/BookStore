package com.gdou.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "aliyun.oss")//实现批量注入 prefix前缀
public class AliOssProperties {

        private String region;

        private String bucketName;

        private String urlPrefix;
}

