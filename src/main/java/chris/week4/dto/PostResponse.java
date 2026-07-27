package chris.week4.dto;

import chris.week4.domain.Post;

public class PostResponse {

    private final Long id;
    private final String title;
    private final String content;
    private final String author;
    private final int viewCount;

    public PostResponse(
            Long id,
            String title,
            String content,
            String author,
            int viewCount
    ) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.author = author;
        this.viewCount = viewCount;
    }

    public static PostResponse from(Post post) {
        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getAuthor().getNickname(),
                post.getViewCount()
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

    public int getViewCount() {
        return viewCount;
    }
}