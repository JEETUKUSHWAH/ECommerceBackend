package com.e_commerce.ECommerceBackend.Repository;

import com.e_commerce.ECommerceBackend.Entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByUserContactNo(String userContactNo);
    boolean existsByUserContactNo(String userContactNo);

    Optional<User> findByUserPrimaryEmail(String userPrimaryEmail);

    boolean existsByUserContactNoOrUserPrimaryEmail(String userContactNo, String userPrimaryEmail);

    @Override
    Page<User> findAll(Pageable pageable);



}
