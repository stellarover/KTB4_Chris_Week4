package chris.week4.security;

import chris.week4.domain.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.util.Collection;
import java.util.List;

/**
 * Spring Security가 인증에 사용할 사용자 정보
 *
 * DB의 User 엔티티를 Spring Security의
 * UserDetails 형식으로 변환한다.
 */
public class CustomUserDetails implements UserDetails {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Long userId;
    private final String email;
    private final String password;
    private final String nickname;

    public CustomUserDetails(User user) {
        this.userId = user.getId();
        this.email = user.getEmail();
        this.password = user.getPassword();
        this.nickname = user.getNickname();
    }

    /**
     * 로그인한 사용자의 DB ID
     *
     * 이후 게시글 작성자 지정 및
     * 본인 여부 확인에 사용한다.
     */
    public Long getUserId() {
        return userId;
    }

    public String getNickname() {
        return nickname;
    }

    /**
     * 사용자 권한
     *
     * 아직 users 테이블에 role 필드가 없으므로
     * 모든 가입 사용자에게 ROLE_USER를 부여한다.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(
                new SimpleGrantedAuthority("ROLE_USER")
        );
    }

    /**
     * DB에 저장된 암호화 비밀번호
     */
    @Override
    public String getPassword() {
        return password;
    }

    /**
     * Spring Security에서 username으로 사용할 값
     *
     * 이 프로젝트에서는 이메일을 로그인 ID로 사용한다.
     */
    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}