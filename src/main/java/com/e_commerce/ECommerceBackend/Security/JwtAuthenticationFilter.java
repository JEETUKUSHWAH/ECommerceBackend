package com.e_commerce.ECommerceBackend.Security;

import com.e_commerce.ECommerceBackend.Repository.AdminRepository;
import com.e_commerce.ECommerceBackend.Repository.UserRepository;
import com.e_commerce.ECommerceBackend.Service.JwtService;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AdminRepository adminRepository;


    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        log.info("JWT Filter Executed");

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        String token_type= jwtService.extractTokenType(token);

        try {



            switch(token_type){
                case "user_access":

                    String phoneNumber = jwtService.extractPhoneNumber(token);

                    if (phoneNumber != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                        userRepository.findByUserContactNo(phoneNumber).ifPresent(user-> {

                            if (!user.isBlockOrDelete()){
                                if (!jwtService.isTokenExpired(token)) {

                                    List<GrantedAuthority> authorities = user.getUserRole() == null
                                            ? List.of()
                                            : List.of(new SimpleGrantedAuthority(user.getUserRole()));
                                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                                            phoneNumber, null, authorities
                                    );
                                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                                    if (SecurityContextHolder.getContext().getAuthentication() == null)
                                        SecurityContextHolder.getContext().setAuthentication(authToken);
                                }
                            }


                        });
                    }

                    break;

                case "admin_access":

                    UUID adminId = jwtService.getAdminId(token);

                    if (adminId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                        adminRepository.findByAdminId(adminId).ifPresent(admin-> {

                            if (!admin.isBlockOrDelete()){
                                if (!jwtService.isTokenExpired(token)) {

                                    List<GrantedAuthority> authorities = admin.getAdminRole() == null
                                            ? List.of()
                                            : List.of(new SimpleGrantedAuthority(admin.getAdminRole()));
                                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                                            adminId, null, authorities
                                    );
                                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                                    if (SecurityContextHolder.getContext().getAuthentication() == null)
                                        SecurityContextHolder.getContext().setAuthentication(authToken);
                                }
                            }


                        });
                    }

                    break;
            }



//            String phoneNumber = jwtService.extractPhoneNumber(token);
//
//            if (phoneNumber != null && SecurityContextHolder.getContext().getAuthentication() == null) {
//                userRepository.findByUserContactNo(phoneNumber).ifPresent(user-> {
//
//                    if (!user.isBlockOrDelete()){
//                        if (!jwtService.isTokenExpired(token)) {
//
//                            List<GrantedAuthority> authorities = user.getUserRole() == null
//                                    ? List.of()
//                                    : List.of(new SimpleGrantedAuthority(user.getUserRole()));
//                            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
//                                    phoneNumber, null, authorities
//                            );
//                            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
//                            if (SecurityContextHolder.getContext().getAuthentication() == null)
//                                SecurityContextHolder.getContext().setAuthentication(authToken);
//                        }
//                    }
//
//
//                });
//            }

        } catch (ExpiredJwtException e) {
            request.setAttribute("error", "Token Expired");
            // e.printStackTrace();

        } catch (Exception e) {
            request.setAttribute("error", "Invalid Token");
//                e.printStackTrace();

        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        return request.getRequestURI().startsWith("/api/auth");
    }
}
