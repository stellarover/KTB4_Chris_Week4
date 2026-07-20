package chris.week4.repository;

import chris.week4.domain.Post;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long> {

    List<Post> findAllByDeletedAtIsNull();

    Optional<Post> findByIdAndDeletedAtIsNull(Long id);
}