package com.nimap.user.service;

import com.nimap.user.dto.UserParameterDetailsDTO;

import java.util.List;
import java.util.Optional;

public interface UserParameterDetailsService {

    UserParameterDetailsDTO create(String userId,UserParameterDetailsDTO dto);

    List<UserParameterDetailsDTO> getAll(String userId);

    Optional<UserParameterDetailsDTO> getById(String userId,Integer id);

    UserParameterDetailsDTO update(String userId,Integer id, UserParameterDetailsDTO dto);

    boolean delete(String userId,Integer id);
    
    List<UserParameterDetailsDTO> saveAll(String userId,List<UserParameterDetailsDTO> dtoList);

}
