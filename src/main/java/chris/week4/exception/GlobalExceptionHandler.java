package chris.week4.exception;

import chris.week4.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 존재하지 않거나 소프트 삭제된 게시글 조회
     */
    @ExceptionHandler(PostNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePostNotFound(
            PostNotFoundException exception
    ) {
        ErrorResponse response =
                new ErrorResponse(
                        "post_not_found",
                        exception.getMessage()
                );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(response);
    }

    /**
     * 이메일 또는 비밀번호가 잘못된 로그인
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(
            AuthenticationException exception
    ) {
        ErrorResponse response =
                new ErrorResponse(
                        "invalid_credentials",
                        "이메일 또는 비밀번호가 올바르지 않습니다."
                );

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(response);
    }

    /**
     * 로그인했지만 게시글을 수정·삭제할 권한이 없는 경우
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException exception
    ) {
        String message =
                exception.getMessage() == null
                        || exception.getMessage().isBlank()
                        ? "요청을 처리할 권한이 없습니다."
                        : exception.getMessage();

        ErrorResponse response =
                new ErrorResponse(
                        "access_denied",
                        message
                );

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(response);
    }

    /**
     * 입력값 오류, 중복 회원가입, 로그인 필요 등
     * ResponseStatusException으로 발생한 예외 처리
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatus(
            ResponseStatusException exception
    ) {
        String code =
                switch (exception.getStatusCode().value()) {
                    case 400 -> "bad_request";
                    case 401 -> "authentication_required";
                    case 404 -> "not_found";
                    case 409 -> "conflict";
                    default -> "request_failed";
                };

        String message =
                exception.getReason() == null
                        || exception.getReason().isBlank()
                        ? "요청 처리에 실패했습니다."
                        : exception.getReason();

        ErrorResponse response =
                new ErrorResponse(
                        code,
                        message
                );

        return ResponseEntity
                .status(exception.getStatusCode())
                .body(response);
    }
}