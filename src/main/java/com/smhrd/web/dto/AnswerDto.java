package com.smhrd.web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnswerDto {

	private Integer qid;
	private String qtitle;
	private String qcontent;
	private String qcategory;
	private String answer;
	private String writer;
	private String status;
	private String qat;
	private String aat;
}
