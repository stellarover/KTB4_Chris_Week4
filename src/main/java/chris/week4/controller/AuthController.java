package chris.week4.controller;

import chris.week4.dto.LoginRequest;
import chris.week4.dto.SignupRequest;
import chris.week4.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(
        origins = {
                "http://127.0.0.1:5500",
                "http://localhost:5500"
        },
        allowCredentials = "true"
)
@RestController
public class AuthController {

    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final SessionAuthenticationStrategy sessionAuthenticationStrategy;

    private final SecurityContextLogoutHandler logoutHandler =
            new SecurityContextLogoutHandler();

    public AuthController(
            AuthService authService,
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository,
            SessionAuthenticationStrategy sessionAuthenticationStrategy
    ) {
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.sessionAuthenticationStrategy =
                sessionAuthenticationStrategy;
    }

    /**
     * 회원가입
     */
    @PostMapping("/signup")
    public ResponseEntity<String> signup(
            @RequestBody SignupRequest request
    ) {
        authService.signup(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("회원가입 성공");
    }

    /**
     * Spring Security 로그인
     */
    @PostMapping("/login")
    public ResponseEntity<String> login(
            @RequestBody LoginRequest request,
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse
    ) {
        String email =
                request.getEmail() == null
                        ? ""
                        : request.getEmail().trim();

        String password =
                request.getPassword() == null
                        ? ""
                        : request.getPassword();

        /*
         * 아직 인증되지 않은 로그인 요청 객체
         */
        Authentication authenticationRequest =
                UsernamePasswordAuthenticationToken
                        .unauthenticated(
                                email,
                                password
                        );

        /*
         * CustomUserDetailsService로 사용자를 조회하고
         * BCryptPasswordEncoder로 비밀번호를 검증한다.
         */
        Authentication authenticationResult =
                authenticationManager.authenticate(
                        authenticationRequest
                );

        /*
         * 로그인 성공 시 세션 ID를 변경한다.
         */
        sessionAuthenticationStrategy.onAuthentication(
                authenticationResult,
                servletRequest,
                servletResponse
        );

        /*
         * 인증 결과를 보관할 새로운 SecurityContext를 만든다.
         */
        SecurityContext securityContext =
                SecurityContextHolder
                        .createEmptyContext();

        securityContext.setAuthentication(
                authenticationResult
        );

        SecurityContextHolder.setContext(
                securityContext
        );

        /*
         * 이후 요청에도 인증 상태가 유지되도록
         * SecurityContext를 HttpSession에 저장한다.
         */
        securityContextRepository.saveContext(
                securityContext,
                servletRequest,
                servletResponse
        );

        return ResponseEntity.ok(
                "로그인 성공"
        );
    }

    /**
     * Spring Security 로그아웃
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) {
        /*
         * SecurityContext를 비우고 HttpSession을 무효화한다.
         */
        logoutHandler.logout(
                request,
                response,
                authentication
        );

        return ResponseEntity
                .noContent()
                .build();
    }
}