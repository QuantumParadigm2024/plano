package com.planotech.plano.response;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@Component
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResponseBody {
	private String message;	
	private boolean status;
	private String statusMessage;
	private HttpStatus statusCode;
	private List<?> userList;
	private Object Body;
}