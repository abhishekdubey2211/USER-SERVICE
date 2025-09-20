package com.nimap.user.service.implementation;

import com.nimap.user.dto.EndUserDTO;
import com.nimap.user.dto.ValidationError;
import com.nimap.user.encryption.util.EncryptAndMD5;
import com.nimap.user.exception.CustomException;
import com.nimap.user.model.EndUser;
import com.nimap.user.repository.EndUserRepository;
import com.nimap.user.service.EndUserService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EndUserServiceImpl implements EndUserService {

	private final EndUserRepository endUserRepository;
	private final ModelMapper modelMapper;
	private final EncryptAndMD5 EncryptAndMD5;
	private final PasswordEncoder passwordEncoder;

	@Override
	public EndUserDTO createUser(EndUserDTO userDTO) {

		List<ValidationError> errors = EndUserDTO.validate(userDTO);

		if (!errors.isEmpty()) {
			String firstErrorCode = errors.get(0).getErrorCode();
			String firstErrorMessage = errors.get(0).getMessage();
			throw new CustomException(400, firstErrorCode, firstErrorMessage);
		}

		// Check if user with the email already exists
		Optional<EndUser> existingUser = endUserRepository.findByEmailIgnoreCase(userDTO.getEmail());
		if (existingUser.isPresent()) {
			throw new CustomException(400, "FAIL", "User already exists with the email: " + userDTO.getEmail(),
					HttpStatus.OK);
		}

		EndUser endUser = modelMapper.map(userDTO, EndUser.class);

		// Generate ID if not present
		if (endUser.getId() == null || endUser.getId().isBlank()) {
			endUser.setId(UUID.randomUUID().toString());
		}

		// Set address references
		if (endUser.getAddress() != null) {
			endUser.getAddress().forEach(address -> {
				address.setEndUser(endUser); // ensure linkage
			});
		}

		// Set parameter references
		if (endUser.getUserParameterDetails() != null) {
			endUser.getUserParameterDetails().forEach(param -> {
				param.setId(null); // Let DB handle it
				param.setEndUser(endUser); // ensure linkage
			});
		}
		endUser.setPassword(passwordEncoder.encode(EncryptAndMD5.encryptAndMD5(endUser.getPassword())));
		EndUser savedUser = endUserRepository.save(endUser);
		return modelMapper.map(savedUser, EndUserDTO.class);
	}

	@Override
	public List<EndUserDTO> getAllUsers() {
		return endUserRepository.findAll().stream()
				.filter(u -> u.getActive() == 1 && u.getIsDelete() == 0 && u.getIsBlocked() == 0)
				.map(user -> modelMapper.map(user, EndUserDTO.class)).collect(Collectors.toList());
	}

	@Override
	public EndUserDTO getUserById(String id) {
		return endUserRepository.findById(id)
				.filter(u -> u.getActive() == 1 && u.getIsDelete() == 0 && u.getIsBlocked() == 0)
				.map(user -> modelMapper.map(user, EndUserDTO.class)).orElseThrow(
						() -> new CustomException(400, "FAIL", "User not found with id: " + id, HttpStatus.NOT_FOUND));
	}

	@Override
	public EndUserDTO updateUser(String id, EndUserDTO userDTO) {
		return endUserRepository.findById(id)
				.filter(u -> u.getActive() == 1 && u.getIsDelete() == 0 && u.getIsBlocked() == 0).map(existingUser -> {
					EndUser updatedUser = modelMapper.map(userDTO, EndUser.class);
					updatedUser.setId(id);
					EndUser saved = endUserRepository.save(updatedUser);
					return modelMapper.map(saved, EndUserDTO.class);
				}).orElseThrow(
						() -> new CustomException(400, "FAIL", "User not found with id: " + id, HttpStatus.NOT_FOUND));
	}

	@Override
	public boolean deleteUser(String id) {
		return endUserRepository.findById(id)
				.filter(u -> u.getActive() == 1 && u.getIsDelete() == 0 && u.getIsBlocked() == 0).map(user -> {
					user.setDeletedAt(LocalDateTime.now());
					user.setIsDelete((byte) 1);
					user.setActive((byte) 0);
					user.setIsDelete((byte) 1);
					endUserRepository.save(user);
					return true;
				}).orElse(false);
	}

	@Override
	public List<EndUserDTO> bulkUserImport(List<EndUserDTO> userDTOList) {
		List<EndUser> endUsers = userDTOList.stream().map(dto -> {
			EndUser user = modelMapper.map(dto, EndUser.class);

			// Generate UUID
			if (user.getId() == null || user.getId().isBlank()) {
				user.setId(UUID.randomUUID().toString());
			}

			// Generate address IDs
			if (user.getAddress() != null) {
				user.getAddress().forEach(address -> {
					address.setId(null);
				});
			}

			// Nullify parameter IDs so they get auto-generated
			if (user.getUserParameterDetails() != null) {
				user.getUserParameterDetails().forEach(param -> param.setId(null));
			}

			return user;
		}).collect(Collectors.toList());

		List<EndUser> savedUsers = endUserRepository.saveAll(endUsers);

		return savedUsers.stream().map(user -> modelMapper.map(user, EndUserDTO.class)).collect(Collectors.toList());
	}

}
