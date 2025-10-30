package com.manan.tablemate.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.web.session.HttpSessionEventPublisher;

import com.manan.tablemate.repo.UserRepository;

import org.springframework.context.event.EventListener;

@Configuration
public class SecurityConfig {

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http	
			.authorizeHttpRequests(auth -> auth
											.requestMatchers(PathRequest.toStaticResources().atCommonLocations())
											.permitAll()
											.requestMatchers("/", "/css/**", "/webjars/**", "/register", "/login", "/reservations/new",
															 "/reservations/check", "/reservations/create", "/reservations/success")
											.permitAll()
											.requestMatchers("/admin/**")
											.hasRole("ADMIN")
											.requestMatchers("/about", "/contact")
											.permitAll()
											.anyRequest()
											.authenticated())
			.formLogin(form -> form.loginPage("/login")
											.permitAll()
											.defaultSuccessUrl("/", true))
			.logout(logout -> logout.logoutUrl("/logout")
											.logoutSuccessUrl("/"))
											.csrf(csrf -> csrf.disable())
			.sessionManagement(sm -> sm.sessionConcurrency(sc -> sc.maximumSessions(1)						
											.maxSessionsPreventsLogin(false).expiredUrl("/login?expired")
											.sessionRegistry(sessionRegistry())));
		
		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public UserDetailsService userDetailsService(UserRepository users) {
		return username -> {
			String norm = username == null ? null : username.trim().toLowerCase();
			return users.findByEmail(norm)
					.map(u -> org.springframework.security.core.userdetails.User.withUsername(u.getEmail())
							.password(u.getPassword()).roles(u.getRole()).build())
					.orElseThrow(() -> new UsernameNotFoundException("User not found"));
		};
	}

	@Bean
	public SessionRegistry sessionRegistry() {
		return new SessionRegistryImpl();
	}

	@Bean
	public static HttpSessionEventPublisher httpSessionEventPublisher() {
		return new HttpSessionEventPublisher();
	}
}
