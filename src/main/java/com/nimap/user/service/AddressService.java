package com.nimap.user.service;

import com.nimap.user.dto.AddressDTO;

import java.util.List;
import java.util.Optional;

public interface AddressService {

	AddressDTO createAddress(String userId, AddressDTO addressDTO) ;

    List<AddressDTO> getAllAddresses(String id);

    Optional<AddressDTO>  getAddressById(String userId , Long addressId);

    AddressDTO updateAddress(String userId , Long addressId, AddressDTO addressDTO);

    boolean deleteAddress(String userId , Long addressId);
    
    List<AddressDTO> saveAll(String userId, List<AddressDTO> addressDTOList);

}
