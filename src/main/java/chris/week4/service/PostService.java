package chris.week4.service;

import chris.week4.domain.Post;
import chris.week4.domain.User;
import chris.week4.dto.PostCreateRequest;
import chris.week4.dto.PostResponse;
import chris.week4.dto.PostUpdateRequest;
import chris.week4.exception.PostNotFoundException;
import chris.week4.repository.PostRepository;
import chris.week4.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public PostService(
            PostRepository postRepository,
            UserRepository userRepository
    ) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    /**
     * 게시글 목록 조회
     *
     * 소프트 삭제되지 않은 게시글만 반환한다.
     */
    public List<PostResponse> getPosts() {
        return postRepository
                .findAllByDeletedAtIsNull()
                .stream()
                .map(PostResponse::from)
                .toList();
    }

    /**
     * 게시글 상세 조회
     *
     * 상세 조회가 발생할 때 조회수를 1 증가시킨다.
     */
    @Transactional
    public PostResponse getPost(Long id) {
        Post post = findActivePost(id);

        post.increaseViewCount();

        /*
         * 트랜잭션 종료 시 JPA 변경 감지를 통해
         * 증가한 조회수가 DB에 반영된다.
         */
        return PostResponse.from(post);
    }

    /**
     * 게시글 작성
     *
     * Spring Security principal에서 전달받은
     * 로그인 사용자 ID를 작성자로 사용한다.
     */
    @Transactional
    public PostResponse createPost(
            PostCreateRequest request,
            Long loginUserId
    ) {
        validatePostFields(
                request.getTitle(),
                request.getContent()
        );

        User author = findLoginUser(loginUserId);

        Post post = new Post(
                author,
                request.getTitle().trim(),
                request.getContent().trim(),
                null
        );

        Post savedPost =
                postRepository.save(post);

        return PostResponse.from(savedPost);
    }

    /**
     * 게시글 수정
     *
     * 로그인 사용자가 게시글 작성자인 경우에만
     * 제목과 내용을 변경한다.
     */
    @Transactional
    public PostResponse updatePost(
            Long id,
            Long loginUserId,
            PostUpdateRequest request
    ) {
        Post post = findActivePost(id);

        /*
         * 입력값 검증보다 작성자 권한을 먼저 검사한다.
         * 권한이 없는 사용자가 게시글 변경 작업을
         * 수행하지 못하도록 한다.
         */
        validateAuthor(
                post,
                loginUserId
        );

        validatePostFields(
                request.getTitle(),
                request.getContent()
        );

        post.update(
                request.getTitle().trim(),
                request.getContent().trim()
        );

        /*
         * 영속 상태 엔티티이므로 save()를 다시 호출하지 않아도
         * 트랜잭션 종료 시 변경 감지로 UPDATE가 실행된다.
         */
        return PostResponse.from(post);
    }

    /**
     * 게시글 소프트 삭제
     *
     * 로그인 사용자가 게시글 작성자인 경우에만
     * deletedAt을 기록한다.
     */
    @Transactional
    public void deletePost(
            Long id,
            Long loginUserId
    ) {
        Post post = findActivePost(id);

        validateAuthor(
                post,
                loginUserId
        );

        post.delete();

        /*
         * 트랜잭션 종료 시 변경 감지로
         * deletedAt이 DB에 반영된다.
         */
    }

    /**
     * 삭제되지 않은 게시글 조회
     */
    private Post findActivePost(Long id) {
        return postRepository
                .findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() ->
                        new PostNotFoundException(id)
                );
    }

    /**
     * 로그인 사용자 조회
     */
    private User findLoginUser(Long loginUserId) {
        if (loginUserId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "로그인이 필요합니다."
            );
        }

        return userRepository
                .findById(loginUserId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "로그인 사용자를 찾을 수 없습니다."
                        )
                );
    }

    /**
     * 게시글 작성자 권한 확인
     */
    private void validateAuthor(
            Post post,
            Long loginUserId
    ) {
        if (!post.isWrittenBy(loginUserId)) {
            throw new AccessDeniedException(
                    "본인이 작성한 게시글만 수정하거나 삭제할 수 있습니다."
            );
        }
    }

    /**
     * 게시글 입력값 검증
     */
    private void validatePostFields(
            String title,
            String content
    ) {
        if (title == null || title.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "게시글 제목을 입력해주세요."
            );
        }

        if (content == null || content.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "게시글 내용을 입력해주세요."
            );
        }
    }
}