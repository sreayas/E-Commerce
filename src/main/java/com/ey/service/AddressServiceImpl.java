package com.ey.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ey.dto.AddressRequest;
import com.ey.dto.AddressResponse;
import com.ey.entity.Address;
import com.ey.entity.User;
import com.ey.repository.AddressRepository;
import com.ey.repository.UserRepository;
import com.ey.security.AuthUtil;

@Service
public class AddressServiceImpl implements AddressService {

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public AddressResponse addAddress(AddressRequest request) {
    	Long userId = AuthUtil.getCurrentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Address existingAddress = addressRepository.findByUserId(userId);
        if (existingAddress != null) {
            throw new RuntimeException("Address already exists for this user");
        }


        Address address = new Address();
        address.setUser(user);
        address.setAddressLine1(request.getAddressLine1());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setZip(request.getZip());
        address.setCountry(request.getCountry());

        Address saved = addressRepository.save(address);
        return toResponse(saved);
    }


    @Override
    public AddressResponse getUserAddress() {
    	Long userId = AuthUtil.getCurrentUserId();
        Address address = addressRepository.findByUserId(userId);
        return toResponse(address);
    }

    @Override
    public void deleteAddress(Long addressId) {
    	Long userId = AuthUtil.getCurrentUserId();
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Address not found"));

        if (!address.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized to delete this address");
        }

        addressRepository.delete(address);
    }
    
    @Override
    public AddressResponse getMyAddress() {
        Address address = addressRepository.findById(AuthUtil.getCurrentUserId())
                .orElseThrow(() -> new RuntimeException("Address not found"));
        return toResponse(address);
    }
    
    @Override
	public List<AddressResponse> getAllAddresses() {
		List<Address> addresses = addressRepository.findAll();
		return addresses.stream().map(this::toResponse).collect(Collectors.toList());
	}

    private AddressResponse toResponse(Address address) {
        AddressResponse dto = new AddressResponse();
        dto.setId(address.getId());
        dto.setAddressLine1(address.getAddressLine1());
        dto.setCity(address.getCity());
        dto.setState(address.getState());
        dto.setZip(address.getZip());
        dto.setCountry(address.getCountry());
        return dto;
    }

	
}
