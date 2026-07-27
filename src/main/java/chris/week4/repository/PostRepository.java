package chris.week4.repository;

import chris.week4.domain.Post;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PostRepository
        extends JpaRepository<Post, Long> {

    @EntityGraph(attributePaths = "author")
    List<Post> findAllByDeletedAtIsNull();

    @EntityGraph(attributePaths = "author")
    Optional<Post> findByIdAndDeletedAtIsNull(Long id);
}