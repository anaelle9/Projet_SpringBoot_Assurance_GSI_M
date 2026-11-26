
package com.assurance.config;

import com.assurance.repository.UtilisateurRepository;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(
            HttpSecurity http,
            UtilisateurRepository repo) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/register", "/css/**", "/js/**", "/images/**").permitAll()
                .requestMatchers("/client/**").hasRole("CLIENT")
                .requestMatchers("/agent/**").hasAnyRole("AGENT", "ADMIN")
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("email")
                .passwordParameter("motDePasse")
                .defaultSuccessUrl("/dashboard", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )

            // NOUVEAU :
            // Exécute notre filtre après l'identification
            // des utilisateurs authentifiés ou anonymes.
            //
            // Le filtre consulte MySQL pour vérifier
            // si un compte connecté est toujours actif.
            //
            // Si le compte est désactivé :
            // sa session est invalidée et l'accès refusé.
            .addFilterAfter(
                new CompteActifFilter(repo),
                AnonymousAuthenticationFilter.class
            );

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(
            UtilisateurRepository repo) {

        return email -> repo.findByEmail(email)
            .map(u -> User.withUsername(u.getEmail())
                .password(u.getMotDePasse())
                .roles(u.getRole().name())

                // Empêche une NOUVELLE connexion
                // lorsque le compte est désactivé.
                .disabled(!u.isActif())

                .build())
            .orElseThrow(() ->
                new UsernameNotFoundException(
                    "Utilisateur non trouvé : " + email));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
