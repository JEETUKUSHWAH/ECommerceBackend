package com.e_commerce.ECommerceBackend.Repository;

import com.e_commerce.ECommerceBackend.Entity.Admin;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AdminRepository extends JpaRepository<Admin, UUID> {

    Optional<Admin> findByAdminPrimaryEmail(String adminPrimaryEmail);
    boolean existsByAdminPrimaryEmail(String adminPrimaryEmail);

    Optional<Admin> findByAdminContactNo(String adminContactNo);
    Optional<Admin> findByAdminId(UUID adminId);

    @Override
    Page<Admin> findAll(Pageable pageable);

}
