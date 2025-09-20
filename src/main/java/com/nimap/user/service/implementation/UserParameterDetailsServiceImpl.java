package com.nimap.user.service.implementation;

import com.nimap.user.dto.EndUserDTO;
import com.nimap.user.dto.UserParameterDetailsDTO;
import com.nimap.user.exception.CustomException;
import com.nimap.user.model.EndUser;
import com.nimap.user.model.UserParameterDetails;
import com.nimap.user.repository.UserParameterDetailsRepository;
import com.nimap.user.service.EndUserService;
import com.nimap.user.service.UserParameterDetailsService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserParameterDetailsServiceImpl implements UserParameterDetailsService {

    private final UserParameterDetailsRepository repository;
    private final ModelMapper mapper;
    private final EndUserService endUserService;

    @Override
    public UserParameterDetailsDTO create(String userId, UserParameterDetailsDTO dto) {
        EndUserDTO userDTO = endUserService.getUserById(userId);
        EndUser endUser = mapper.map(userDTO, EndUser.class);
        UserParameterDetails entity = mapper.map(dto, UserParameterDetails.class);
        entity.setEndUser(endUser);

        UserParameterDetails saved = repository.save(entity);
        return mapper.map(saved, UserParameterDetailsDTO.class);
    }

    @Override
    public List<UserParameterDetailsDTO> getAll(String userId) {
        return repository.findByEndUserId(userId).stream()
                .map(param -> mapper.map(param, UserParameterDetailsDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<UserParameterDetailsDTO> getById(String userId, Integer id) {
        return repository.findByIdAndEndUserId(id, userId)
                .map(param -> mapper.map(param, UserParameterDetailsDTO.class));
    }

    @Override
    public UserParameterDetailsDTO update(String userId, Integer id, UserParameterDetailsDTO dto) {
        return repository.findByIdAndEndUserId(id, userId).map(existing -> {
            UserParameterDetails updated = mapper.map(dto, UserParameterDetails.class);
            updated.setId(id);
            updated.setEndUser(existing.getEndUser());

            UserParameterDetails saved = repository.save(updated);
            return mapper.map(saved, UserParameterDetailsDTO.class);
        }).orElseThrow(() ->
            new CustomException(404, "Not Found", "Parameter not found with ID: " + id + " for User ID: " + userId, HttpStatus.NOT_FOUND)
        );
    }

    @Override
    public boolean delete(String userId, Integer id) {
        return repository.findByIdAndEndUserId(id, userId).map(param -> {
            repository.delete(param);
            
            return true;
        }).orElseThrow(() ->
            new CustomException(404, "Not Found", "Parameter not found with ID: " + id + " for User ID: " + userId, HttpStatus.NOT_FOUND)
        );
    }

    @Override
    public List<UserParameterDetailsDTO> saveAll(String userId, List<UserParameterDetailsDTO> dtoList) {
        EndUserDTO userDTO = endUserService.getUserById(userId);
        EndUser endUser = mapper.map(userDTO, EndUser.class);

        List<UserParameterDetails> entities = dtoList.stream()
                .map(dto -> {
                    UserParameterDetails param = mapper.map(dto, UserParameterDetails.class);
                    param.setEndUser(endUser);
                    return param;
                }).collect(Collectors.toList());

        return repository.saveAll(entities).stream()
                .map(param -> mapper.map(param, UserParameterDetailsDTO.class))
                .collect(Collectors.toList());
    }
}
