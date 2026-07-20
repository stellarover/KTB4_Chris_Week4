package chris.week4.controller;

import chris.week4.domain.Post;
import chris.week4.domain.User;
import chris.week4.dto.PostCreateRequest;
import chris.week4.dto.PostResponse;
import chris.week4.dto.PostUpdateRequest;
import chris.week4.repository.PostRepository;
import chris.week4.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@CrossOrigin(origins = {
        "http://127.0.0.1:5500",
        "http://localhost:5500"
})
@RestController
@RequestMapping("/posts")
public class PostController {

    // 로그인 사용자 관리 기능을 아직 구현하지 않았기 때문에
    // 임시로 ID가 1인 사용자를 게시글 작성자로 사용한다.
    private static final Long DEFAULT_AUTHOR_ID = 1L;

    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public PostController(
            PostRepository postRepository,
            UserRepository userRepository
    ) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    /**
     * 게시글 목록 조회
     * 삭제되지 않은 게시글만 반환한다.
     */
    @GetMapping
    public List<PostResponse> getPosts() {
        return postRepository.findAllByDeletedAtIsNull()
                .stream()
                .map(PostResponse::from)
                .toList();
    }

    /**
     * 게시글 상세 조회
     */
    @GetMapping("/{id}")
    public PostResponse getPost(@PathVariable Long id) {
        Post post = findActivePost(id);

        return PostResponse.from(post);
    }

    /**
     * 게시글 작성
     */
    @PostMapping
    public ResponseEntity<PostResponse> createPost(
            @RequestBody PostCreateRequest request
    ) {
        validatePostFields(
                request.getTitle(),
                request.getContent()
        );

        User author = userRepository.findById(DEFAULT_AUTHOR_ID)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "작성자를 찾을 수 없습니다."
                ));

        Post post = new Post(
                author,
                request.getTitle().trim(),
                request.getContent().trim(),
                null
        );

        Post savedPost = postRepository.save(post);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(PostResponse.from(savedPost));
    }

    /**
     * 게시글 수정
     */
    @PatchMapping("/{id}")
    public ResponseEntity<PostResponse> updatePost(
            @PathVariable Long id,
            @RequestBody PostUpdateRequest request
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

        Post updatedPost = postRepository.save(post);

        return ResponseEntity.ok(
                PostResponse.from(updatedPost)
        );
    }

    /**
     * 게시글 삭제
     * DB 행을 실제로 삭제하지 않고 deletedAt에 시간을 기록한다.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id) {
        Post post = findActivePost(id);

        post.delete();
        postRepository.save(post);

        return ResponseEntity.noContent().build();
    }

    /**
     * 삭제되지 않은 게시글 조회 공통 메서드
     */
    private Post findActivePost(Long id) {
        return postRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "게시글을 찾을 수 없습니다."
                ));
    }

    /**
     * 제목·본문 입력 검증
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