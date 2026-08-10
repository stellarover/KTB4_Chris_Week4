package chris.week4.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * 회원가입 비밀번호 암호화와
     * 로그인 비밀번호 검증에 사용한다.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * DB 사용자 정보와 BCrypt 비밀번호를 이용해
     * 이메일·비밀번호 인증을 처리한다.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider(
            CustomUserDetailsService customUserDetailsService,
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(
                        customUserDetailsService
                );

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    /**
     * 로그인 인증 요청을 AuthenticationProvider에 전달한다.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            DaoAuthenticationProvider authenticationProvider
    ) {
        return new ProviderManager(
                authenticationProvider
        );
    }

    /**
     * 인증된 SecurityContext를 HttpSession에 저장한다.
     */
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    /**
     * 로그인 성공 시 세션 ID를 변경하여
     * 세션 고정 공격을 방지한다.
     */
    @Bean
    public SessionAuthenticationStrategy
    sessionAuthenticationStrategy() {
        return new ChangeSessionIdAuthenticationStrategy();
    }

    /**
     * Spring Security 보안 필터 설정
     */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SecurityContextRepository securityContextRepository,
            RestAuthenticationEntryPoint authenticationEntryPoint,
            RestAccessDeniedHandler accessDeniedHandler
    ) throws Exception {

        http
                /*
                 * 아래 CorsConfigurationSource를 적용한다.
                 */
                .cors(Customizer.withDefaults())

                /*
                 * AuthController에서 인증 정보를 직접 저장하므로
                 * 명시적인 SecurityContext 저장 방식을 사용한다.
                 */
                .securityContext(securityContext ->
                        securityContext
                                .securityContextRepository(
                                        securityContextRepository
                                )
                                .requireExplicitSave(true)
                )

                /*
                 * 현재 Vanilla JS 프론트는 CSRF 토큰을
                 * 전송하지 않으므로 과제 단계에서는 비활성화한다.
                 */
                .csrf(csrf -> csrf.disable())

                /*
                 * URL과 HTTP Method별 접근 권한
                 */
                .authorizeHttpRequests(authorize -> authorize

                        /*
                         * CORS Preflight 요청
                         */
                        .requestMatchers(
                                HttpMethod.OPTIONS,
                                "/**"
                        ).permitAll()

                        /*
                         * H2 Console 및 오류 처리 경로
                         */
                        .requestMatchers(
                                "/h2-console/**",
                                "/error"
                        ).permitAll()

                        /*
                         * 인증 관련 API
                         */
                        .requestMatchers(
                                HttpMethod.POST,
                                "/signup",
                                "/login",
                                "/logout"
                        ).permitAll()

                        /*
                         * 게시글 목록·상세 조회는 공개
                         */
                        .requestMatchers(
                                HttpMethod.GET,
                                "/posts",
                                "/posts/**"
                        ).permitAll()

                        /*
                         * 게시글 작성은 로그인 필요
                         */
                        .requestMatchers(
                                HttpMethod.POST,
                                "/posts"
                        ).authenticated()

                        /*
                         * 게시글 수정은 로그인 필요
                         */
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/posts/**"
                        ).authenticated()

                        /*
                         * 게시글 삭제는 로그인 필요
                         */
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/posts/**"
                        ).authenticated()

                        /*
                         * 정의하지 않은 나머지 요청은 차단
                         */
                        .anyRequest().denyAll()
                )

                /*
                 * 필터 단계에서 발생한 401·403 응답 처리
                 */
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(
                                authenticationEntryPoint
                        )
                        .accessDeniedHandler(
                                accessDeniedHandler
                        )
                )

                /*
                 * REST API이므로 인증 전 요청 URL을
                 * 세션에 저장하지 않는다.
                 */
                .requestCache(requestCache ->
                        requestCache.disable()
                )

                /*
                 * Spring Security 기본 HTML 로그인 페이지 미사용
                 */
                .formLogin(form -> form.disable())

                /*
                 * 브라우저 기본 인증 팝업 미사용
                 */
                .httpBasic(httpBasic ->
                        httpBasic.disable()
                )

                /*
                 * AuthController의 POST /logout을 사용한다.
                 */
                .logout(logout -> logout.disable())

                /*
                 * H2 Console iframe 허용
                 */
                .headers(headers -> headers
                        .frameOptions(frameOptions ->
                                frameOptions.sameOrigin()
                        )
                );

        return http.build();
    }

    /**
     * Live Server 프론트엔드 CORS 설정
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration =
                new CorsConfiguration();

        configuration.setAllowedOrigins(List.of(
                "http://localhost:5500",
                "http://127.0.0.1:5500"
        ));

        configuration.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PATCH",
                "DELETE",
                "OPTIONS"
        ));

        configuration.setAllowedHeaders(List.of(
                "Content-Type",
                "Accept",
                "Origin",
                "X-Requested-With"
        ));

        /*
         * JSESSIONID 세션 쿠키 전달 허용
         */
        configuration.setAllowCredentials(true);

        /*
         * Preflight 결과를 1시간 동안 캐시
         */
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                configuration
        );

        return source;
    }
}