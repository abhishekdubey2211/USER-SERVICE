package com.nimap.user.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.nimap.user.model.Address;

public interface AddressRepository extends JpaRepository<Address, Long> {

    @Query(value = "SELECT * FROM addresses WHERE user_id IN " +
                   "(SELECT id FROM end_users WHERE id = :userId AND active = 1 AND isdelete = 0)", 
           nativeQuery = true)
    List<Address> findByUserId(@Param("userId") String userId);

    @Query(value = "SELECT * FROM addresses WHERE user_id IN " +
                   "(SELECT id FROM end_users WHERE id = :userId AND active = 1 AND isdelete = 0) " +
                   "AND id = :id", 
           nativeQuery = true)
    Optional<Address> findByUserIdAndId(@Param("userId") String userId, @Param("id") Long addressId);
}
