package com.smhrd.web.service;

import java.util.Base64;
import java.net.InetAddress;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smhrd.web.config.CalligraphyAiClient;
import com.smhrd.web.config.S3Uploader;
import com.smhrd.web.dto.ImageRequestDto;
import com.smhrd.web.dto.GenerateRequestDto;
import com.smhrd.web.dto.GenerateResponseDto;
import com.smhrd.web.entity.ImageGenEntity;
import com.smhrd.web.enumm.ImageStatus;
import com.smhrd.web.repository.ImageRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ImageMaker {
	
	private final CreditService creditService;
    private final ImageRepository imageRepository;
    private final CalligraphyAiClient aiClient;
    private final S3Uploader s3Uploader; // Spring Bean으로 DI

    @Async
    public void generateAsync(Integer calliid, Integer userid, ImageRequestDto imagedto) {
        try {
            // 1️⃣ FastAPI 요청 DTO 생성
            GenerateRequestDto aiRequest = GenerateRequestDto.builder()
                    .prompt(imagedto.getTextPrompt())
                    .stylePrompt(imagedto.getStylePrompt())
                    .bgPrompt(imagedto.getBgPrompt())
                    .width(imagedto.getSize())
                    .height(imagedto.getSize())
                    .seed(null)
                    .build();

            System.out.println("java os=" + System.getProperty("os.name"));
            System.out.println("hostname=" + InetAddress.getLocalHost().getHostName());
            System.out.println("FastAPI 호출 전");

            // 2️⃣ FastAPI 호출
            GenerateResponseDto response = aiClient.generate(aiRequest);
            System.out.println("FastAPI 호출 후");

            // 3️⃣ Base64 → byte[]
            byte[] imageBytes = Base64.getDecoder().decode(response.getImageBase64());
            String path = "calligraphy/" + calliid + ".png";
            // 4️⃣ S3 업로드
            s3Uploader.upload(imageBytes, path);
            
            // 5️⃣ 성공 처리
            sucimage(calliid, path);

        } catch (Exception e) {
            // 6️⃣ 실패 처리
            System.out.println("이미지 생성 실패: " + e.getClass().getName() + " / " + e.getMessage());
            e.printStackTrace();
            failimage(calliid, e.getMessage());
        }
    }

    // ===============================
    // 성공 시 DB 반영
    // ===============================
    @Transactional
    public void sucimage(Integer callid, String path) {
        ImageGenEntity genEntity = imageRepository.findById(callid)
                .orElseThrow(() -> new IllegalArgumentException("해당 이미지를 찾을 수 없습니다"));

        genEntity.makesuc(path);
        imageRepository.save(genEntity);
    
        

        System.out.println("이미지 성공 저장: " + path);
    }

    // ===============================
    // 실패 시 DB 반영
    // ===============================
    @Transactional
    public void failimage(Integer callid, String reason) {
        ImageGenEntity genEntity = imageRepository.findById(callid)
                .orElseThrow(() -> new IllegalArgumentException("해당 이미지를 찾을 수 없습니다"));

        genEntity.makefail(reason);
        imageRepository.save(genEntity);
        Integer userId =genEntity.getUser().getUserId();
        creditService.refund(userId, callid);
        System.out.println("이미지 실패 저장: " + reason);
    }
}
