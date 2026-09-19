package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.Entity.User;
import com.e_commerce.ECommerceBackend.Repository.UserRepository;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
@Slf4j
@Getter
@Setter
public class UserUserDetailsService implements UserDetailsService {

    private Long id;
    private String phoneNumber;
    private String password;

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String contactNumber) throws UsernameNotFoundException {
        User user = userRepository.findByUserContactNo(contactNumber)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid Email or Password"));


        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUserContactNo())
                .password(user.getUserPassword())
                .authorities(user.getUserRole())
                .build();

    }
}
