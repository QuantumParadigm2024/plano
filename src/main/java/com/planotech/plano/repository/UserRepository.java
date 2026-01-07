package com.planotech.plano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import com.planotech.plano.dto.User;

@Component
public interface UserRepository extends JpaRepository<User, Integer>{
	User findByEmail(String username);
}
