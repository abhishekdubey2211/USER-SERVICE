package com.nimap.user.config;

import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.modelmapper.config.Configuration.AccessLevel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.nimap.user.dto.AddressDTO;
import com.nimap.user.dto.EndUserDTO;
import com.nimap.user.dto.UserParameterDetailsDTO;
import com.nimap.user.model.Address;
import com.nimap.user.model.EndUser;
import com.nimap.user.model.UserParameterDetails;

@Configuration
public class ModelMapperConfig {
    

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        
        mapper.getConfiguration().setFieldMatchingEnabled(true).setFieldAccessLevel(AccessLevel.PRIVATE);
        
        // Map EndUser -> UserDTO
        mapper.addMappings(new PropertyMap<EndUser, EndUserDTO>() {
            @Override
            protected void configure() {
                map().setUserId(source.getId());
            }
        });

        // Map UserDTO -> EndUser
        mapper.addMappings(new PropertyMap<EndUserDTO, EndUser>() {
            @Override
            protected void configure() {
                map().setId(source.getUserId());
            }
        });
        
        // Map Address -> AddressDTO
        mapper.addMappings(new PropertyMap<Address, AddressDTO>() {
            @Override
            protected void configure() {
                map().setAddressId(source.getId());
            }
        });
        
       // Map AddressDTO -> Address
        mapper.addMappings(new PropertyMap<AddressDTO,Address>() {
            @Override
            protected void configure() {
                map().setId(source.getAddressId());
            }
        });
        
        // Map UserParameterDetails -> UserParameterDetailsDTO
        mapper.addMappings(new PropertyMap<UserParameterDetails,UserParameterDetailsDTO>() {
            @Override
            protected void configure() {
                map().setUserParameterId(source.getId());
            }
        });
        
        // Map UserParameterDetailsDTO -> UserParameterDetailsDTO
        mapper.addMappings(new PropertyMap<UserParameterDetailsDTO,UserParameterDetails>() {
            @Override
            protected void configure() {
                map().setId(source.getUserParameterId());
            }
        });
        return mapper;
    }

}
