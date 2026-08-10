package chris.week4.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserTest {

    @Test
    @DisplayName(
            "사용자를 생성하면 입력한 회원 정보와 생성 시간이 저장된다"
    )
    void createUser() {
        // given
        String email = "new@test.com";
        String encodedPassword = "encoded-password";
        String nickname = "NewUser";
        String profileImage = null;

        // when
        User user = new User(
                email,
                encodedPassword,
                nickname,
                profileImage
        );

        // then
        assertThat(user.getId())
                .isNull();

        assertThat(user.getEmail())
                .isEqualTo(email);

        assertThat(user.getPassword())
                .isEqualTo(encodedPassword);

        assertThat(user.getNickname())
                .isEqualTo(nickname);

        assertThat(user.getProfileImage())
                .isNull();

        assertThat(user.getCreatedAt())
                .isNotNull();

        assertThat(user.getUpdatedAt())
                .isNull();
    }
}