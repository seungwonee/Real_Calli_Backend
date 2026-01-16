package com.smhrd.web.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
@RequiredArgsConstructor
public class S3Uploader {

    private final S3Client s3Client; // ImageConfig에서 만든 Bean DI

    @Value("${ncp.bucket-name}")
    private String bucket;

    @Value("${ncp.region}")
    private String region;

    @Value("${ncp.end-Point}")
    private String endPoint;

    /**
     * byte[] 이미지를 Object Storage에 업로드
     * @param bytes 업로드할 이미지 바이트
     * @param key 저장할 경로/파일명 (ex: "calligraphy/1.png")
     * @return 업로드 후 접근 가능한 URL
     */
    public String upload(byte[] bytes, String key) throws IOException {
        // 임시 파일 생성
        Path tempFile = Files.createTempFile("upload", ".png");
        Files.write(tempFile, bytes);

        // S3 PutObject
        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucket)
                        .key(key)
                        .build(),
                tempFile
        );

        // 접근 가능한 URL 반환
        // NCP Object Storage는 endpoint + bucket + key 형식
        String url = endPoint + "/" + key;

        // 임시 파일 삭제
        Files.deleteIfExists(tempFile);

        return url;
    }
}
