package com.adderwave.airpivot.web.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.firewall.HttpFirewall;
import org.springframework.security.web.firewall.StrictHttpFirewall;

import jakarta.servlet.http.HttpSession;

@Configuration
@EnableWebSecurity
public class WebSecurity {

	// admin / master 는 같은 세션을 공유하지만, 각자 다른 SecurityContext 키를 사용해 서로 덮어쓰지 않도록 분리한다
	public static final String ADMIN_SECURITY_CONTEXT_KEY = "ADMIN_SECURITY_CONTEXT";
	public static final String MASTER_SECURITY_CONTEXT_KEY = "MASTER_SECURITY_CONTEXT";

	// 사용자(일반 회원) 로그인 세션 attribute 목록. 로그아웃/탈퇴 시 이 키들만 제거하고 세션 자체는 유지해
	// 같은 브라우저에 공존할 수 있는 adminUser / masterUser / 각자 SecurityContext 를 보호한다.
	// 호텔 비회원 예약 조회 허용 목록(hotelBookingAccessNos)은 로그아웃과 별개 개념이라 제외.
	public static final String[] USER_SESSION_KEYS = {
			"loginMember", "id", "name",
			"loginId", "loginName", "loginPhone", "loginEmail", "email",
			"packageReserveDraft"
	};

	@Bean
	public HttpFirewall allFirewall() {
		StrictHttpFirewall fw = new StrictHttpFirewall();
		fw.setAllowSemicolon(true);
		fw.setAllowBackSlash(true);
		fw.setAllowUrlEncodedDoubleSlash(true);
		fw.setAllowUrlEncodedSlash(true);
		return fw;
	}

	private SecurityContextRepository adminSecurityContextRepository() {
		HttpSessionSecurityContextRepository repo = new HttpSessionSecurityContextRepository();
		repo.setSpringSecurityContextKey(ADMIN_SECURITY_CONTEXT_KEY);
		return repo;
	}

	private SecurityContextRepository masterSecurityContextRepository() {
		HttpSessionSecurityContextRepository repo = new HttpSessionSecurityContextRepository();
		repo.setSpringSecurityContextKey(MASTER_SECURITY_CONTEXT_KEY);
		return repo;
	}

	@Bean
	@Order(1)
	public SecurityFilterChain masterFilterChain(HttpSecurity http) throws Exception {
		http.securityMatcher("/master/**");

		http.csrf((auth) -> auth.disable());
		http.httpBasic((auth) -> auth.disable());

		http.securityContext((ctx) -> ctx.securityContextRepository(masterSecurityContextRepository()));

		http.authorizeHttpRequests((auth) -> auth
				.requestMatchers("/master/login", "/master/loginok").permitAll()
				.requestMatchers("/master/css/**", "/master/js/**").permitAll()
				.requestMatchers("/master/**").authenticated()
		);

		http.formLogin((auth) -> auth
				.loginPage("/master/login")
				.permitAll()
		);

		http.logout((auth) -> auth
				.logoutUrl("/master/logout")
				.logoutSuccessUrl("/master/login")
				.invalidateHttpSession(false)
				.clearAuthentication(true)
				.addLogoutHandler(removeAttributesHandler(
						"masterUser", "masterPasswordChanged", MASTER_SECURITY_CONTEXT_KEY))
		);

		return http.build();
	}

	@Bean
	@Order(2)
	public SecurityFilterChain adminFilterChain(HttpSecurity http) throws Exception {
		http.csrf((auth) -> auth.disable());
		http.httpBasic((auth) -> auth.disable());

		http.securityContext((ctx) -> ctx.securityContextRepository(adminSecurityContextRepository()));

		http.authorizeHttpRequests((auth) -> auth
				.requestMatchers("/", "/admin/login", "/admin/loginok").permitAll()
				.requestMatchers("/admin/css/**", "/admin/js/**", "/admin/ico_img/**", "/admin/product_img/**", "/uploads/**").permitAll()
				.requestMatchers("/admin/**").authenticated()
				.anyRequest().permitAll()
		);

		http.formLogin((auth) -> auth
				.loginPage("/admin/login")
				.permitAll()
		);

		http.logout((auth) -> auth
				.logoutUrl("/admin/logout")
				.logoutSuccessUrl("/admin/login")
				.invalidateHttpSession(false)
				.clearAuthentication(true)
				.addLogoutHandler(removeAttributesHandler(
						"adminUser", "adminName", "adminEmail", ADMIN_SECURITY_CONTEXT_KEY))
		);

		return http.build();
	}

	private LogoutHandler removeAttributesHandler(String... keys) {
		return (request, response, authentication) -> {
			HttpSession session = request.getSession(false);
			if (session == null) return;
			for (String key : keys) {
				session.removeAttribute(key);
			}
		};
	}
}
