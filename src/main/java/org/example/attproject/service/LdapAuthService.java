package org.example.attproject.service;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.example.attproject.exception.UserNotFoundException;
import org.example.attproject.model.dto.auth.AuthenticationRequestDto;
import org.example.attproject.model.dto.auth.AuthenticationResponseDto;
import org.example.attproject.model.entity.AttUser;
import org.example.attproject.repository.AttUserRepository;
import org.springframework.ldap.core.AttributesMapper;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.query.LdapQuery;
import org.springframework.stereotype.Service;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import javax.naming.NamingException;
import javax.naming.directory.Attributes;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.springframework.ldap.query.LdapQueryBuilder.query;

@Service
@RequiredArgsConstructor
public class LdapAuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AttUserRepository repository;
    private final LdapTemplate ldapTemplate;

    public AuthenticationResponseDto login(AuthenticationRequestDto request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        Set<String> roles = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        AttUser user = repository.findByUserNameAtt(userDetails.getUsername()).orElseThrow(()-> new UserNotFoundException("məlumatlar səf daxil edilib"));
        String token = jwtService.generatedToken(user);

        Date exp = jwtService.extractClaim(token, Claims::getExpiration);
        Instant expiresAt = exp.toInstant();


        String email = user.getEmail();

        return AuthenticationResponseDto.builder()
                .accessToken(token)
                .expiresAt(expiresAt)
                .username(userDetails.getUsername())
                .email(email)
                .roles(roles)
                .build();
    }


//    private Optional<String> fetchEmailFromLdap(String username) {
//        try {
//            LdapQuery q = query()
//                    .where("username").is(username);
//
//            List<String> emails = ldapTemplate.search(q, (AttributesMapper<String>) attrs -> {
//                Object mailAttr = getAttr(attrs, "email");
//                return mailAttr != null ? mailAttr.toString() : null;
//            });
//
//            return emails.stream()
//                    .filter(e -> e != null && !e.isBlank())
//                    .findFirst();
//        } catch (Exception e) {
//            return Optional.empty();
//        }
//    }

    private Object getAttr(Attributes attrs, String name) throws NamingException {
        return (attrs != null && attrs.get(name) != null) ? attrs.get(name).get() : null;
    }
}
