package com.nimap.user.repository;

import com.nimap.user.model.UserParameterDetails;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserParameterDetailsRepository extends JpaRepository<UserParameterDetails, Integer> {

    List<UserParameterDetails> findByEndUserId(String userId);

    Optional<UserParameterDetails> findByIdAndEndUserId(Integer id, String userId);
}