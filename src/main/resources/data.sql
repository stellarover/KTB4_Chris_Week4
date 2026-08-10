-- 초기 사용자
-- 두 계정의 실제 로그인 비밀번호는 모두 1234
INSERT INTO users (
    email,
    password,
    nickname,
    profile_image,
    created_at
) VALUES (
             'chris@test.com',
             '$2y$10$MhPV4AZsUAybH0vxmNIFiuBeZsUJiSFTDgE.h9ZFxdzJ2H.Vy4kQC',
             'Chris',
             null,
             now()
         );

INSERT INTO users (
    email,
    password,
    nickname,
    profile_image,
    created_at
) VALUES (
             'alice@test.com',
             '$2y$10$LPMpYZlRuH5.LCvAj1aXPuMZihbybNNfNZZBtEDc/f2yFUD3Tc6D2',
             'Alice',
             null,
             now()
         );

-- 초기 게시글
INSERT INTO posts (
    author_id,
    title,
    content,
    image,
    view_count,
    created_at
) VALUES (
             1,
             '첫 번째 게시글',
             '안녕하세요.',
             null,
             0,
             now()
         );

INSERT INTO posts (
    author_id,
    title,
    content,
    image,
    view_count,
    created_at
) VALUES (
             2,
             '두 번째 게시글',
             'Spring Boot 공부중',
             null,
             0,
             now()
         );

-- 초기 댓글 및 대댓글
INSERT INTO comments (
    post_id,
    author_id,
    parent_id,
    content,
    created_at
) VALUES (
             1,
             2,
             null,
             '댓글입니다!',
             now()
         );

INSERT INTO comments (
    post_id,
    author_id,
    parent_id,
    content,
    created_at
) VALUES (
             1,
             1,
             1,
             '대댓글입니다!',
             now()
         );

-- 초기 게시글 좋아요
INSERT INTO post_likes (
    post_id,
    user_id,
    created_at
) VALUES (
             1,
             2,
             now()
         );