package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.Entity.Admin;
import com.e_commerce.ECommerceBackend.Repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminUserDetailsService implements UserDetailsService {

    private final AdminRepository adminRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Admin admin = adminRepository.findByAdminPrimaryEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid Email or Password"));

        return org.springframework.security.core.userdetails.User
                .withUsername(admin.getAdminPrimaryEmail())
                .password(admin.getAdminPassword())
                .authorities(admin.getAdminRole())
                .build();
    }
}
