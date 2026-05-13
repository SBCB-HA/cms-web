package com.hanhbao.cms.service;

import com.hanhbao.cms.dto.UserPrincipal;
import com.hanhbao.cms.entity.User;
import com.hanhbao.cms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.info("Loading user by email: {}", email);

        User user = userRepository.findByUserEmail(email)
                .orElseThrow(() -> {
                    log.error("User not found with email: {}", email);
                    return new UsernameNotFoundException("User not found with email: " + email);
                });

        if (!user.getIsActive()) {
            log.error("User is inactive: {}", email);
            throw new UsernameNotFoundException("User account is inactive");
        }

        log.info("User found and active: {}", email);
        return UserPrincipal.from(user);
    }
}