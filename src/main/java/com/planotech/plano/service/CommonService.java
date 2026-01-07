package com.planotech.plano.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.planotech.plano.dto.User;
import com.planotech.plano.response.ResponseBody;

@Service
public class CommonService {
	
	@Autowired
	ResponseBody response;

	public ResponseEntity<ResponseBody> Login(User loginData) {
		try {
			
			response.setMessage("Message Sent");
			response.setStatus(true);
			response.setStatusMessage("pass");
			response.setStatusCode(HttpStatus.CREATED);
			response.setBody(null);
			response.setUserList(null);
			return new ResponseEntity<ResponseBody>(response, HttpStatus.OK);
		} catch (Exception e) {
			
			throw new RuntimeException(e.getMessage());
		}
	}

}
