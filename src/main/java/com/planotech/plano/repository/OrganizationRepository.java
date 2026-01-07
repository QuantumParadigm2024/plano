package com.planotech.plano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import com.planotech.plano.dto.Organization;

@Component
public interface OrganizationRepository extends JpaRepository<Organization, Integer>{

}
