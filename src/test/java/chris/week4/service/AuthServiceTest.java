package chris.week4.service;

import chris.week4.domain.User;
import chris.week4.dto.SignupRequest;
import chris.week4.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    private PasswordEncoder passwordEncoder;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder =
                new BCryptPasswordEncoder();

        authService = new AuthService(
                userRepository,
                passwordEncoder
        );
    }

    @Test
    @DisplayName(
            "회원가입 시 비밀번호를 BCrypt로 암호화하여 저장한다"
    )
    void signupEncodesPasswordAndSavesUser() {
        // given
        SignupRequest request = createRequest(
                "new@test.com",
                "1234",
                "NewUser"
        );

        when(
                userRepository.existsByEmail(
                        "new@test.com"
                )
        ).thenReturn(false);

        when(
                userRepository.existsByNickname(
                        "NewUser"
                )
        ).thenReturn(false);

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(
                        User.class
                );

        // when
        authService.signup(request);

        // then
        verify(userRepository)
                .save(userCaptor.capture());

        User savedUser =
                userCaptor.getValue();

        assertThat(savedUser.getEmail())
                .isEqualTo("new@test.com");

        assertThat(savedUser.getNickname())
                .isEqualTo("NewUser");

        assertThat(savedUser.getPassword())
                .isNotEqualTo("1234");

        assertThat(
                passwordEncoder.matches(
                        "1234",
                        savedUser.getPassword()
                )
        ).isTrue();

        assertThat(savedUser.getCreatedAt())
                .isNotNull();
    }

    @Test
    @DisplayName(
            "이미 사용 중인 이메일로는 회원가입할 수 없다"
    )
    void signupRejectsDuplicateEmail() {
        // given
        SignupRequest request = createRequest(
                "duplicate@test.com",
                "1234",
                "NewUser"
        );

        when(
                userRepository.existsByEmail(
                        "duplicate@test.com"
                )
        ).thenReturn(true);

        // when & then
        assertThatThrownBy(
                () -> authService.signup(request)
        )
                .isInstanceOfSatisfying(
                        ResponseStatusException.class,
                        exception -> {
                            assertThat(
                                    exception.getStatusCode()
                            ).isEqualTo(
                                    HttpStatus.CONFLICT
                            );

                            assertThat(
                                    exception.getReason()
                            ).isEqualTo(
                                    "이미 사용 중인 이메일입니다."
                            );
                        }
                );

        verify(userRepository, never())
                .save(any(User.class));
    }

    @Test
    @DisplayName(
            "이미 사용 중인 닉네임으로는 회원가입할 수 없다"
    )
    void signupRejectsDuplicateNickname() {
        // given
        SignupRequest request = createRequest(
                "new@test.com",
                "1234",
                "DuplicateNickname"
        );

        when(
                userRepository.existsByEmail(
                        "new@test.com"
                )
        ).thenReturn(false);

        when(
                userRepository.existsByNickname(
                        "DuplicateNickname"
                )
        ).thenReturn(true);

        // when & then
        assertThatThrownBy(
                () -> authService.signup(request)
        )
                .isInstanceOfSatisfying(
                        ResponseStatusException.class,
                        exception -> {
                            assertThat(
                                    exception.getStatusCode()
                            ).isEqualTo(
                                    HttpStatus.CONFLICT
                            );

                            assertThat(
                                    exception.getReason()
                            ).isEqualTo(
                                    "이미 사용 중인 닉네임입니다."
                            );
                        }
                );

        verify(userRepository, never())
                .save(any(User.class));
    }

    @Test
    @DisplayName(
            "이메일이 비어 있으면 회원가입할 수 없다"
    )
    void signupRejectsBlankEmail() {
        // given
        SignupRequest request = createRequest(
                " ",
                "1234",
                "NewUser"
        );

        // when & then
        assertThatThrownBy(
                () -> authService.signup(request)
        )
                .isInstanceOfSatisfying(
                        ResponseStatusException.class,
                        exception -> {
                            assertThat(
                                    exception.getStatusCode()
                            ).isEqualTo(
                                    HttpStatus.BAD_REQUEST
                            );

                            assertThat(
                                    exception.getReason()
                            ).isEqualTo(
                                    "이메일을 입력해주세요."
                            );
                        }
                );

        verifyNoInteractions(userRepository);
    }

    /**
     * SignupRequest 생성자가 어떻게 정의되어 있는지와 관계없이
     * 테스트할 수 있도록 Mock 객체를 사용한다.
     */
    private SignupRequest createRequest(
            String email,
            String password,
            String nickname
    ) {
        SignupRequest request =
                mock(SignupRequest.class);

        when(request.getEmail())
                .thenReturn(email);

        when(request.getPassword())
                .thenReturn(password);

        when(request.getNickname())
                .thenReturn(nickname);

        return request;
    }
}