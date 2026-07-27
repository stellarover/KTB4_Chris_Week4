package chris.week4.service;

import chris.week4.domain.Post;
import chris.week4.domain.User;
import chris.week4.dto.PostCreateRequest;
import chris.week4.dto.PostResponse;
import chris.week4.dto.PostUpdateRequest;
import chris.week4.repository.PostRepository;
import chris.week4.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import chris.week4.exception.PostNotFoundException;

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
     * deletedAt이 null인 게시글만 조회한다.
     */
    public List<PostResponse> getPosts() {
        return postRepository.findAllByDeletedAtIsNull()
                .stream()
                .map(PostResponse::from)
                .toList();
    }

    /**
     * 게시글 상세 조회
     */
    @Transactional
    public PostResponse getPost(Long id) {
        Post post = findActivePost(id);

        post.increaseViewCount();

        return PostResponse.from(post);
    }

    /**
     * 게시글 작성
     *
     * 로그인 세션에서 전달받은 사용자 ID를 작성자로 사용한다.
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

        Post savedPost = postRepository.save(post);

        return PostResponse.from(savedPost);
    }

    /**
     * 게시글 수정
     */
    @Transactional
    public PostResponse updatePost(
            Long id,
            PostUpdateRequest request
    ) {
        validatePostFields(
                request.getTitle(),
                request.getContent()
        );

        Post post = findActivePost(id);

        post.update(
                request.getTitle().trim(),
                request.getContent().trim()
        );

        /*
         * post는 트랜잭션 안에서 조회된 영속 상태의 엔티티다.
         *
         * 따라서 postRepository.save(post)를 다시 호출하지 않아도
         * 트랜잭션 종료 시 JPA 변경 감지로 UPDATE가 실행된다.
         */
        return PostResponse.from(post);
    }

    /**
     * 게시글 소프트 삭제
     */
    @Transactional
    public void deletePost(Long id) {
        Post post = findActivePost(id);

        post.delete();

        /*
         * deletedAt 변경 역시 JPA 변경 감지로 반영되므로
         * postRepository.save(post)를 다시 호출하지 않는다.
         */
    }

    /**
     * 삭제되지 않은 게시글 조회
     */
    private Post findActivePost(Long id) {
        return postRepository.findByIdAndDeletedAtIsNull(id)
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

        return userRepository.findById(loginUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "로그인 사용자를 찾을 수 없습니다."
                ));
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