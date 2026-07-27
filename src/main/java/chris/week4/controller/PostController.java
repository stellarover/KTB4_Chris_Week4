package chris.week4.controller;

import chris.week4.dto.PostCreateRequest;
import chris.week4.dto.PostResponse;
import chris.week4.dto.PostUpdateRequest;
import chris.week4.service.PostService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(
        origins = {
                "http://127.0.0.1:5500",
                "http://localhost:5500"
        },
        allowCredentials = "true"
)
@RestController
@RequestMapping("/posts")
public class PostController {

    private static final String LOGIN_USER_ID = "LOGIN_USER_ID";

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }


    @GetMapping
    public List<PostResponse> getPosts() {
        return postService.getPosts();
    }


    @GetMapping("/{id}")
    public PostResponse getPost(
            @PathVariable Long id
    ) {
        return postService.getPost(id);
    }


    @PostMapping
    public ResponseEntity<PostResponse> createPost(
            @RequestBody PostCreateRequest request,
            @SessionAttribute(
                    name = LOGIN_USER_ID,
                    required = false
            ) Long loginUserId
    ) {
        PostResponse createdPost =
                postService.createPost(
                        request,
                        loginUserId
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdPost);
    }


    @PatchMapping("/{id}")
    public ResponseEntity<PostResponse> updatePost(
            @PathVariable Long id,
            @RequestBody PostUpdateRequest request
    ) {
        PostResponse updatedPost =
                postService.updatePost(
                        id,
                        request
                );

        return ResponseEntity.ok(updatedPost);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(
            @PathVariable Long id
    ) {
        postService.deletePost(id);

        return ResponseEntity.noContent().build();
    }
}