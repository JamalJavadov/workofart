package org.example.attproject.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.attproject.repository.AttUserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.ldap.authentication.BindAuthenticator;
import org.springframework.security.ldap.authentication.LdapAuthenticationProvider;
import org.springframework.security.ldap.search.FilterBasedLdapUserSearch;
import org.springframework.security.ldap.userdetails.DefaultLdapAuthoritiesPopulator;

import java.util.Arrays;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class ApplicationConfig {

    private final AttUserRepository repository;
    private final Environment environment;


    private static final String LDAP_URL_KEY = "spring.ldap.urls";
    private static final String LDAP_BASE_KEY = "spring.ldap.base";
    private static final String LDAP_USERNAME_KEY = "spring.ldap.username";
    private static final String LDAP_PASSWORD_KEY = "spring.ldap.password";

    private static final String LDAP_USER_SEARCH_BASE_KEY = "spring.ldap.user-search-base";
    private static final String LDAP_USER_SEARCH_FILTER_KEY = "spring.ldap.user-search-filter";
    private static final String LDAP_GROUP_SEARCH_BASE_KEY = "spring.ldap.group-search-base";
    private static final String LDAP_GROUP_SEARCH_FILTER_KEY = "spring.ldap.group-search-filter";

    private static final String DEFAULT_USER_SEARCH_BASE = "";
    private static final String DEFAULT_USER_SEARCH_FILTER = "(sAMAccountName={0})";
    private static final String DEFAULT_GROUP_SEARCH_BASE = "CN=Users";
    private static final String DEFAULT_GROUP_SEARCH_FILTER = "(member={0})";

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            log.debug("Loading user by email: {}", username);
            return repository.findByEmail(username)
                    .orElseThrow(() -> {
                        log.warn("User not found with email: {}", username);
                        return new UsernameNotFoundException("User not found: " + username);
                    });
        };
    }

    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider() {
        log.info("Configuring DAO authentication provider");
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService());
        provider.setPasswordEncoder(passwordEncoder());
        provider.setHideUserNotFoundExceptions(false);
        return provider;
    }

    @Bean
    public LdapContextSource ldapContextSource() {
        log.info("Configuring LDAP context source");
        LdapContextSource contextSource = new LdapContextSource();

        try {
            String[] ldapUrls = environment.getProperty(LDAP_URL_KEY, String[].class);
            if (ldapUrls == null || ldapUrls.length == 0) {
                String urlRaw = environment.getRequiredProperty(LDAP_URL_KEY);
                ldapUrls = Arrays.stream(urlRaw.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .toArray(String[]::new);
            }
            contextSource.setUrls(ldapUrls);

            String ldapBase = environment.getRequiredProperty(LDAP_BASE_KEY);
            String ldapUsername = environment.getRequiredProperty(LDAP_USERNAME_KEY);
            String ldapPassword = environment.getRequiredProperty(LDAP_PASSWORD_KEY);

            contextSource.setBase(ldapBase);
            contextSource.setUserDn(ldapUsername);
            contextSource.setPassword(ldapPassword);


            contextSource.setReferral("follow");
            contextSource.afterPropertiesSet();

            log.info("LDAP context source configured. URLs: {}, Base: {}",
                    Arrays.toString(ldapUrls), ldapBase);
        } catch (Exception e) {
            log.error("Failed to configure LDAP context source", e);
            throw new IllegalStateException("LDAP configuration error", e);
        }

        return contextSource;
    }

    @Bean
    public LdapTemplate ldapTemplate(LdapContextSource ldapContextSource) {
        log.info("Configuring LDAP template");
        return new LdapTemplate(ldapContextSource);
    }

    @Bean
    public LdapAuthenticationProvider ldapAuthenticationProvider(LdapContextSource ldapContextSource) {
        log.info("Configuring LDAP authentication provider");

        String userSearchBase = environment.getProperty(LDAP_USER_SEARCH_BASE_KEY, DEFAULT_USER_SEARCH_BASE);
        String userSearchFilter = environment.getProperty(LDAP_USER_SEARCH_FILTER_KEY, DEFAULT_USER_SEARCH_FILTER);

        FilterBasedLdapUserSearch userSearch = new FilterBasedLdapUserSearch(
                userSearchBase,
                userSearchFilter,
                ldapContextSource
        );
        // default SUBTREE-dir, ayrıca təyin etməyə ehtiyac yoxdur

        BindAuthenticator bindAuthenticator = new BindAuthenticator(ldapContextSource);
        bindAuthenticator.setUserSearch(userSearch);

        String groupSearchBase = environment.getProperty(LDAP_GROUP_SEARCH_BASE_KEY, DEFAULT_GROUP_SEARCH_BASE);
        String groupSearchFilter = environment.getProperty(LDAP_GROUP_SEARCH_FILTER_KEY, DEFAULT_GROUP_SEARCH_FILTER);

        DefaultLdapAuthoritiesPopulator authoritiesPopulator =
                new DefaultLdapAuthoritiesPopulator(ldapContextSource, groupSearchBase);
        authoritiesPopulator.setGroupSearchFilter(groupSearchFilter);
        authoritiesPopulator.setGroupRoleAttribute("cn");
        authoritiesPopulator.setRolePrefix("ROLE_");
        authoritiesPopulator.setSearchSubtree(true);
        authoritiesPopulator.setIgnorePartialResultException(true);

        LdapAuthenticationProvider provider = new LdapAuthenticationProvider(bindAuthenticator, authoritiesPopulator);
        log.info("LDAP authentication provider configured successfully");
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            DaoAuthenticationProvider daoAuthenticationProvider,
            LdapAuthenticationProvider ldapAuthenticationProvider) {

        log.info("Configuring authentication manager with LDAP and DAO providers");
        // Əvvəl LDAP, sonra DB
        return new ProviderManager(
                Arrays.asList(ldapAuthenticationProvider, daoAuthenticationProvider)
        );
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        log.debug("Configuring BCrypt password encoder");
        return new BCryptPasswordEncoder();
    }
}
