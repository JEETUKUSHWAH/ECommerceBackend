package com.e_commerce.ECommerceBackend.Repository;

import com.e_commerce.ECommerceBackend.Entity.DeletedUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DeletedUserRepository extends JpaRepository<DeletedUser, UUID> {

    Page<DeletedUser> findByUserId(String userId, Pageable pageable);
    Optional<DeletedUser> findByUserContactNo(String userContactNo);
    boolean existsByUserContactNo(String userContactNo);
    @Override
    Page<DeletedUser> findAll(Pageable pageable);
}
