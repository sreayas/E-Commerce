package com.ey.service;


import java.util.List;

import com.ey.dto.AddressRequest;
import com.ey.dto.AddressResponse;

public interface AddressService {
    AddressResponse addAddress(AddressRequest request);
    AddressResponse getUserAddress();
    void deleteAddress(Long addressId);
    List<AddressResponse> getAllAddresses();
    AddressResponse getMyAddress();
}
