package chris.week4.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "posts")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 게시글 작성자
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "author_id",
            nullable = false
    )
    private User author;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String content;

    @Column
    private String image;

    @Column(
            name = "view_count",
            nullable = false
    )
    private int viewCount = 0;

    @Column(
            name = "created_at",
            nullable = false
    )
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    /**
     * JPA 기본 생성자
     */
    protected Post() {
    }

    /**
     * 게시글 생성
     */
    public Post(
            User author,
            String title,
            String content,
            String image
    ) {
        this.author = author;
        this.title = title;
        this.content = content;
        this.image = image;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * 게시글 수정
     */
    public void update(
            String title,
            String content
    ) {
        this.title = title;
        this.content = content;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 게시글 소프트 삭제
     */
    public void delete() {
        this.deletedAt = LocalDateTime.now();
    }

    /**
     * 게시글 조회수 증가
     */
    public void increaseViewCount() {
        this.viewCount++;
    }

    /**
     * 전달받은 사용자 ID가
     * 게시글 작성자의 ID와 같은지 확인한다.
     */
    public boolean isWrittenBy(Long userId) {
        return Objects.equals(
                author.getId(),
                userId
        );
    }

    public Long getId() {
        return id;
    }

    public User getAuthor() {
        return author;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public String getImage() {
        return image;
    }

    public int getViewCount() {
        return viewCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }
}