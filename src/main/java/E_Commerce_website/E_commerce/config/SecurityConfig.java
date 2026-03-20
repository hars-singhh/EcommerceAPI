package E_Commerce_website.E_commerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;
    private final AuthSucessHandlerImpl successHandler;

    public SecurityConfig(UserDetailsServiceImpl userDetailsService, AuthSucessHandlerImpl successHandler) {
        this.userDetailsService = userDetailsService;
        this.successHandler = successHandler;
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider auth = new DaoAuthenticationProvider();
        auth.setUserDetailsService(userDetailsService);
        auth.setPasswordEncoder(passwordEncoder());
        return auth;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // ✅ Disable CSRF for chatbot + API + H2 console
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/h2-console/**", "/chat/**", "/api/**")
            )

            .authorizeHttpRequests(auth -> auth
                // ✅ Public endpoints
                .requestMatchers(
                    "/uploads/**",
                    "/css/**",
                    "/js/**",
                    "/img/**",
                    "/register",
                    "/saveUser",
                    "/products/**",
                    "/",
                    "/login",
                    "/signin",
                    "/forgot-password",
                    "/chat/**",
                    "/api/**"   ,
                    "/h2-console/**"    // 👈 now chatbot API is public
                ).permitAll()

                // ✅ Role-based protections
                // .requestMatchers("/h2-console/**").hasRole("ADMIN")
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/user/**", "/addCart", "/cart/**").hasRole("USER")

                // ✅ Any other route requires authentication
                .anyRequest().authenticated()
            )

            // ✅ Login form config
            .authenticationProvider(authenticationProvider())
            .formLogin(form -> form
                .loginPage("/signin")
                .loginProcessingUrl("/login")
                .usernameParameter("email")
                .successHandler(successHandler)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )

            // ✅ H2 console frame
            .headers(headers -> headers.frameOptions().sameOrigin());

        return http.build();
    }
}
