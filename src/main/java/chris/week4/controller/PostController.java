package chris.week4.controller;

import chris.week4.dto.PostCreateRequest;
import chris.week4.dto.PostResponse;
import chris.week4.dto.PostUpdateRequest;
import chris.week4.security.CustomUserDetails;
import chris.week4.service.PostService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/posts")
public class PostController {

    private final PostService postService;

    public PostController(
            PostService postService
    ) {
        this.postService = postService;
    }

    /**
     * 게시글 목록 조회
     *
     * 로그인하지 않은 사용자도 조회할 수 있다.
     */
    @GetMapping
    public List<PostResponse> getPosts() {
        return postService.getPosts();
    }

    /**
     * 게시글 상세 조회
     *
     * 로그인하지 않은 사용자도 조회할 수 있다.
     */
    @GetMapping("/{id}")
    public PostResponse getPost(
            @PathVariable Long id
    ) {
        return postService.getPost(id);
    }

    /**
     * 게시글 작성
     *
     * Spring Security의 인증 사용자 정보를
     * principal에서 가져온다.
     */
    @PostMapping
    public ResponseEntity<PostResponse> createPost(
            @RequestBody PostCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        Long loginUserId =
                requireLoginUserId(userDetails);

        PostResponse createdPost =
                postService.createPost(
                        request,
                        loginUserId
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdPost);
    }

    /**
     * 게시글 수정
     *
     * 로그인 사용자 ID를 Service로 전달하여
     * 게시글 작성자 여부를 확인한다.
     */
    @PatchMapping("/{id}")
    public ResponseEntity<PostResponse> updatePost(
            @PathVariable Long id,
            @RequestBody PostUpdateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        Long loginUserId =
                requireLoginUserId(userDetails);

        PostResponse updatedPost =
                postService.updatePost(
                        id,
                        loginUserId,
                        request
                );

        return ResponseEntity.ok(updatedPost);
    }

    /**
     * 게시글 소프트 삭제
     *
     * 로그인 사용자 ID를 Service로 전달하여
     * 게시글 작성자 여부를 확인한다.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        Long loginUserId =
                requireLoginUserId(userDetails);

        postService.deletePost(
                id,
                loginUserId
        );

        return ResponseEntity
                .noContent()
                .build();
    }

    /**
     * 인증 사용자 ID 추출
     *
     * SecurityConfig에서 작성·수정·삭제 요청을
     * authenticated()로 보호하고 있지만,
     * 예외 상황을 대비해 한 번 더 확인한다.
     */
    private Long requireLoginUserId(
            CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "로그인이 필요합니다."
            );
        }

        return userDetails.getUserId();
    }
}