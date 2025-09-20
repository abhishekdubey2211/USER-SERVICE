package com.nimap.user.service;

import java.util.List;
import java.util.Optional;
import com.nimap.user.dto.EndUserDTO;

public interface EndUserService {
	
    List<EndUserDTO> bulkUserImport(List<EndUserDTO> userDTOList);
	
	EndUserDTO createUser(EndUserDTO user);

	List<EndUserDTO> getAllUsers();

	EndUserDTO getUserById(String id);

	EndUserDTO updateUser(String id, EndUserDTO user);

	boolean deleteUser(String id);

}
