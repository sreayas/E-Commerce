package com.ey.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ey.entity.Address;

public interface AddressRepository extends JpaRepository<Address, Long>{
	
	Address findByUserId(Long userId);

}
