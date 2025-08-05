package com.ghg.service;

import com.ghg.dao.CommentDAO;
import com.ghg.dto.CommentDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpSession;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentDAO commentDao;
    private final BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();

    // 단순 IP 기반 rate limit: 최근 60초에 최대 3회 (서블릿의 RateLimiter 개념 그대로) 
    private static final Map<String, Deque<Instant>> commentAttempts = new ConcurrentHashMap<>();

    private void enforceRateLimit(String ip) {
        Instant now = Instant.now();
        Deque<Instant> deque = commentAttempts.computeIfAbsent(ip, k -> new ArrayDeque<>());
        while (!deque.isEmpty() && deque.peekFirst().isBefore(now.minusSeconds(60))) {
            deque.pollFirst();
        }
        if (deque.size() >= 3) {
            throw new IllegalStateException("댓글 요청이 너무 많습니다. 잠시 후 다시 시도하세요.");
        }
        deque.addLast(now);
    }

    /**
     * 댓글 삽입 (로그인/비회원 구분)
     */
    @Transactional
    public void addComment(Long postId, String userId, String guestName, String guestPassword, String content, String ip) {
        boolean isGuest = (userId == null);
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("댓글 내용을 입력하세요.");
        }
        if (isGuest) {
            if (guestName == null || guestName.trim().isEmpty() || guestPassword == null || guestPassword.trim().isEmpty()) {
                throw new IllegalArgumentException("비회원은 이름과 비밀번호가 필요합니다.");
            }
        }

        CommentDTO dto = new CommentDTO();
        dto.setPostId(postId.intValue());
        dto.setWriterId(userId);
        dto.setGuestName(isGuest ? guestName.trim() : null);
        dto.setContent(content.trim());
        dto.setWriterIp(ip);
        // 비회원일 때만 비밀번호 해시 저장
        if (isGuest) {
            String bcryptHash = bCryptPasswordEncoder.encode(guestPassword);
            dto.setGuestPassword(bcryptHash); // DAO쪽에서는 guest_password 필드로 저장/비교
        }
        // 실제 저장 (DAO에 insertComment 메서드 필요 - 아래에서 설명)
        commentDao.insertComment(dto);
    }

    /**
     * 로그인 유저가 삭제
     */
    public boolean deleteByUser(Long commentId, String userId) {
        return commentDao.deleteCommentByUser(commentId.intValue(), userId);
    }

    /**
     * 비회원이 비밀번호로 삭제 (legacy SHA256 -> BCrypt 점진 마이그레이드 처리도 DAO에서 일부 하고,
     * 성공 시 최신 BCrypt로 다시 저장하는 흐름)
     */
    @Transactional
    public boolean deleteByGuest(Long commentId, String rawPassword, HttpSession session) {
        // 실패/잠금 관리 (서블릿과 동일한 세션 키 사용)
        Integer failCount = (Integer) session.getAttribute("guestDeleteFailCount");
        Long lockTime = (Long) session.getAttribute("guestDeleteLockTime");
        long now = System.currentTimeMillis();
        if (lockTime != null && now < lockTime) {
            return false; // 잠금 중
        }
        if (lockTime != null && now >= lockTime) {
            session.removeAttribute("guestDeleteLockTime");
            session.removeAttribute("guestDeleteFailCount");
            failCount = 0;
        }
        if (failCount == null) failCount = 0;

        // 기존 DAO에서 필요한 정보 가져오기
        CommentDTO existing = commentDao.getCommentById(commentId.intValue());
        if (existing == null) {
            return false;
        }
        String storedHash = existing.getGuestPassword();
        boolean storedIsLegacySha256 = isLegacySha256Hash(storedHash);
        boolean success = commentDao.deleteCommentByGuest(commentId.intValue(), rawPassword, storedHash, storedIsLegacySha256);
        if (success) {
            // 성공 시 실패 카운트 초기화
            session.removeAttribute("guestDeleteFailCount");
            session.removeAttribute("guestDeleteLockTime");

            // legacy SHA256이었다면 BCrypt로 재저장 (점진 마이그레이드)
            if (storedIsLegacySha256) {
                String newBcrypt = bCryptPasswordEncoder.encode(rawPassword);
                commentDao.replaceGuestPasswordWithBcrypt(commentId.intValue(), newBcrypt);
            }
            return true;
        } else {
            // 실패: 누적
            failCount++;
            session.setAttribute("guestDeleteFailCount", failCount);
            if (failCount >= 5) {
                long until = now + 3 * 60 * 1000L;
                session.setAttribute("guestDeleteLockTime", until);
            }
            return false;
        }
    }

    private boolean isLegacySha256Hash(String hash) {
        // 단순 판단: 길이가 64이면 SHA-256 hex일 가능성 높음, BCrypt는 통상 60자 전후
        return hash != null && hash.length() == 64;
    }
}
