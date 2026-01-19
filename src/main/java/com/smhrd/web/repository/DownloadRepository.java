package com.smhrd.web.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smhrd.web.entity.DownloadEntity;

public interface DownloadRepository extends JpaRepository<DownloadEntity, Integer> {

	DownloadEntity findByUser_UserId(Integer userid);

	

	List<DownloadEntity> findByUser_UserIdOrderByDownloadedAt(Integer userId);
	
}
