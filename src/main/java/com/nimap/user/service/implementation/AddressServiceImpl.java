package com.nimap.user.service.implementation;

import com.nimap.user.dto.AddressDTO;
import com.nimap.user.dto.EndUserDTO;
import com.nimap.user.model.Address;
import com.nimap.user.model.EndUser;
import com.nimap.user.repository.AddressRepository;
import com.nimap.user.service.AddressService;
import com.nimap.user.service.EndUserService;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final ModelMapper modelMapper;
    private final EndUserService endUserService; // Use interface, not impl

    @Override
    public AddressDTO createAddress(String userId, AddressDTO addressDTO) {
        EndUserDTO userDTO = endUserService.getUserById(userId);
        Address address = modelMapper.map(addressDTO, Address.class);
        EndUser endUser = modelMapper.map(userDTO, EndUser.class);
        address.setEndUser(endUser);
        Address saved = addressRepository.save(address);
        return modelMapper.map(saved, AddressDTO.class);
    }

    @Override
    public List<AddressDTO> getAllAddresses(String id) {
        return addressRepository.findByUserId(id).stream()
                .map(addr -> modelMapper.map(addr, AddressDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<AddressDTO> getAddressById(String userId , Long addressId) {
        return addressRepository.findByUserIdAndId(userId, addressId)
                .map(addr -> modelMapper.map(addr, AddressDTO.class));
    }

    @Override
    public AddressDTO updateAddress(String userId , Long addressId, AddressDTO addressDTO) {
        return addressRepository.findByUserIdAndId(userId, addressId).map(existing -> {
            Address updated = modelMapper.map(addressDTO, Address.class);
            updated.setId(addressId);
            updated.setEndUser(existing.getEndUser());
            Address saved = addressRepository.save(updated);
            return modelMapper.map(saved, AddressDTO.class);
        }).orElseThrow(() -> new RuntimeException("Address not found with ID: " + addressId));
    }

    @Override
    public boolean deleteAddress(String userId , Long addressId) {
        return addressRepository.findByUserIdAndId(userId, addressId).map(addr -> {
            addressRepository.delete(addr);
            return true;
        }).orElse(false);
    }

    @Override
    public List<AddressDTO> saveAll(String userId, List<AddressDTO> addressDTOList) {
        EndUserDTO userDTO = endUserService.getUserById(userId);
        EndUser endUser = modelMapper.map(userDTO, EndUser.class);

        List<Address> addresses = addressDTOList.stream()
                .map(dto -> {
                    Address address = modelMapper.map(dto, Address.class);
                    address.setEndUser(endUser);
                    return address;
                })
                .collect(Collectors.toList());

        return addressRepository.saveAll(addresses)
                .stream()
                .map(address -> modelMapper.map(address, AddressDTO.class))
                .collect(Collectors.toList());
    }
}
