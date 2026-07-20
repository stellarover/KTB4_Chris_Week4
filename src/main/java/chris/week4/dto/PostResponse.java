package chris.week4.dto;

import chris.week4.domain.Post;

public class PostResponse {

    private Long id;
    private String title;
    private String content;
    private String author;

    public PostResponse(
            Long id,
            String title,
            String content,
            String author
    ) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.author = author;
    }

    public static PostResponse from(Post post) {
        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getAuthor().getNickname()
        );
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public String getAuthor() {
        return author;
    }
}