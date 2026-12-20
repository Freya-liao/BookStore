package com.gdou.util;

import com.aliyun.sdk.service.oss2.OSSClient;
import com.aliyun.sdk.service.oss2.models.DeleteObjectRequest;
import com.aliyun.sdk.service.oss2.models.PutObjectRequest;
import com.aliyun.sdk.service.oss2.transport.BinaryData;
import com.gdou.common.BusinessException;
import com.gdou.common.ResultCode;
import com.gdou.config.AliOssProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;

import java.io.InputStream;

@Slf4j
@Component
public class AliOssUtil {

        @Autowired
        private OSSClient ossClient;

        @Autowired
        private AliOssProperties properties;

        /** 上传文件，返回文件访问 URL */
        public String upload(MultipartFile file) {
            if (file == null || file.isEmpty()) {
                throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
            }

            String originalName = file.getOriginalFilename();
            String ext = "";
            if (originalName != null && originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf("."));
            }

            String objectName = "bookstore/" + DateUtil.today() + "/" + IdUtil.fastSimpleUUID() + ext;

            try (InputStream in = file.getInputStream()) {
                PutObjectRequest request = PutObjectRequest.newBuilder()
                        .bucket(properties.getBucketName())
                        .key(objectName)
                        .body(BinaryData.fromStream(in))
                        .build();
                ossClient.putObject(request);
                log.info("OSS 上传成功：{}", objectName);
            } catch (Exception e) {
                log.error("OSS 上传失败", e);
                throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
            }
            return properties.getUrlPrefix() + objectName;
        }

        /** 根据文件 URL 删除 OSS 上的文件 */
        public void delete(String fileUrl) {
            if (fileUrl == null || !fileUrl.startsWith(properties.getUrlPrefix())) {
                return;
            }
            String objectName = fileUrl.substring(properties.getUrlPrefix().length());
            try {
                DeleteObjectRequest request = DeleteObjectRequest.newBuilder()
                        .bucket(properties.getBucketName())
                        .key(objectName)
                        .build();
                ossClient.deleteObject(request);
                log.info("OSS 删除成功：{}", objectName);
            } catch (Exception e) {
                log.error("OSS 删除失败：{}", objectName, e);
            }
        }
}
