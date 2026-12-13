package ru.kata.spring.boot_security.demo.configs;

import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig extends WebSecurityConfigurerAdapter {

    private final SuccessUserHandler successUserHandler;
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;

    public WebSecurityConfig(
            SuccessUserHandler successUserHandler,
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder
    ) {
        this.successUserHandler = successUserHandler;
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService)
                .passwordEncoder(passwordEncoder);
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
//                DEBUG ONLY: без этого POST/PUT/DELETE на /api/** из fetch получают 403 (нет CSRF-токена)
                .csrf().ignoringAntMatchers("/api/**")
                .and()
//                end
                .authorizeRequests()
                // статика: /css/**, /js/**, /images/**, /webjars/**, favicon
                .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
                // главная страница (static/index.html)
                .antMatchers("/", "/index.html").permitAll()
//                .antMatchers("/admin", "/admin/index.html").permitAll()

//                DEBUG ONLY
                .antMatchers(HttpMethod.GET, "/api/**").permitAll()
                .antMatchers(HttpMethod.POST, "/api/**").permitAll()
                .antMatchers(HttpMethod.PUT, "/api/**").permitAll()
                .antMatchers(HttpMethod.DELETE, "/api/**").permitAll()
//                end

                // всё остальное в API и разделах по ролям
//                .antMatchers("/api/admin/**", "/admin/**").hasRole("ADMIN")
//                .antMatchers("/api/admin/**").hasRole("ADMIN")
                .antMatchers("/user/**").hasAnyRole("USER", "ADMIN")
                .anyRequest().authenticated()
                .and()
                .formLogin()
                .successHandler(successUserHandler)
                .permitAll()
                .and()
                .logout()
                .logoutSuccessUrl("/login?logout")
                .permitAll();
    }
}