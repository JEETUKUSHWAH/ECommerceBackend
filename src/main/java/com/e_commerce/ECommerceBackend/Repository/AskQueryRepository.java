package com.e_commerce.ECommerceBackend.Repository;

import com.e_commerce.ECommerceBackend.Entity.Admin;
import com.e_commerce.ECommerceBackend.Entity.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AskQueryRepository extends JpaRepository<Query, UUID> {

    @Override
    Page<Query> findAll(Pageable pageable);

}
