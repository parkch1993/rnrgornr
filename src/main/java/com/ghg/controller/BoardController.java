package com.ghg.controller;

import com.ghg.dto.BoardDTO;
import com.ghg.dto.CommentDTO;
import com.ghg.service.BoardService;
import com.ghg.service.CommentService;
import com.ghg.util.BoardTypeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Controller
@RequiredArgsConstructor
@RequestMapping("/board")
public class BoardController {

    private final BoardService boardService;
    private final CommentService commentService;

    // 글쓰기 rate limit (IP당 최근 60초 내 2회)
    private static final Map<String, Deque<Instant>> writeAttempts = new ConcurrentHashMap<>();

    /** 게시글 목록 */
    @GetMapping("/list")
    public String list(
            @RequestParam("type") String boardType,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "keyword", required = false) String keyword,
            Model model) {

        int pageSize = 10;
        List<BoardDTO> noticeList = boardService.getNotices(boardType, 2);
        List<BoardDTO> boardList  = boardService.getBoardList(boardType, page, pageSize, keyword);
        int totalPages            = boardService.getTotalPages(boardType, pageSize, keyword);

        model.addAttribute("boardType",     boardType);
        model.addAttribute("boardTitle",    boardService.getTitle(boardType));
        model.addAttribute("boardSubtitle", boardService.getSubtitle(boardType));
        model.addAttribute("noticeList",    noticeList);
        model.addAttribute("boardList",     boardList);
        model.addAttribute("currentPage",   page);
        model.addAttribute("startPage",     boardService.getStartPage(page));
        model.addAttribute("endPage",       boardService.getEndPage(page, totalPages));
        model.addAttribute("totalPages",    totalPages);

        return "board/board";
    }

    /** 게시글 읽기 */
    @GetMapping("/read")
    public String read(
            @RequestParam("id") Long postId,
            Model model,
            HttpSession session,
            Authentication authentication
    ) {
        boardService.increaseViewCount(postId);

        BoardDTO post = boardService.getPost(postId);
        if (post == null) {
            return "error";
        }
        List<CommentDTO> comments = boardService.getComments(postId);
        model.addAttribute("post", post);
        model.addAttribute("commentList", comments);
        model.addAttribute("boardType", post.getBoardType());
        model.addAttribute("boardTitle", boardService.getTitle(post.getBoardType()));
        model.addAttribute("boardSubtitle", boardService.getSubtitle(post.getBoardType()));

        boolean isAdmin = authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)
                && authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        model.addAttribute("isAdmin", isAdmin);

        return "board/read";
    }

    /** 글쓰기 페이지 */
    @GetMapping("/write")
    public String showWriteForm(
            @RequestParam("type") String boardType,
            Model model
    ) {
        boardType = BoardTypeUtil.getSafeType(boardType);
        String[] info = BoardTypeUtil.getBoardInfo(boardType);
        model.addAttribute("boardType",     boardType);
        model.addAttribute("boardTitle",    info[0]);
        model.addAttribute("boardSubtitle", info[1]);
        model.addAttribute("isWritePage",   true);
        return "board/write";
    }

    /** 글쓰기 처리 */
    @PostMapping("/write-process")
    public String handleWriteProcess(
            HttpServletRequest request,
            HttpSession session,
            Authentication authentication
    ) throws IOException {
        request.setCharacterEncoding("UTF-8");

        String ip = request.getRemoteAddr();
        enforceWriteRateLimit(ip);

        String boardType = request.getParameter("board_type");
        String title     = request.getParameter("title");
        String content   = request.getParameter("content");
        if (boardType == null
         || title == null
         || content == null
         || title.trim().isEmpty()
         || content.trim().isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "필수 입력값이 누락되었습니다."
            );
        }

        BoardDTO dto = new BoardDTO();
        dto.setBoardType(boardType);
        dto.setTitle(title.trim());
        dto.setContent(content.trim());

        // 인증된 사용자면 스프링 시큐리티 정보를 우선 사용
        String userId = null;
        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            userId = authentication.getName();
            session.setAttribute("user_id", userId);
        } else {
            Object uid = session.getAttribute("user_id");
            if (uid instanceof String) {
                userId = (String) uid;
            }
        }

        if (userId != null) {
            dto.setWriterId(userId);
            dto.setGuest(false);
        } else {
            String guestName     = request.getParameter("guest_name");
            String guestPassword = request.getParameter("guest_password");
            if (guestName == null
             || guestPassword == null
             || guestName.trim().isEmpty()
             || guestPassword.trim().isEmpty()) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "비회원 정보가 누락되었습니다."
                );
            }
            dto.setGuest(true);
            dto.setGuestName(guestName.trim());
            dto.setGuestPassword(passwordEncoder.encode(guestPassword.trim()));
        }

        boardService.writePost(dto); // 이 부분은 서비스에 writePost 같은 메서드가 있다면 그쪽으로. 기존 구조면 boardDao 직접 호출 대신 service 확장 필요.

        return "redirect:/board/list?type=" + boardType;
    }

    private void enforceWriteRateLimit(String ip) {
        Instant now = Instant.now();
        Deque<Instant> deque = writeAttempts.computeIfAbsent(ip, k -> new ArrayDeque<>());
        while (!deque.isEmpty() && deque.peekFirst().isBefore(now.minusSeconds(60))) {
            deque.pollFirst();
        }
        if (deque.size() >= 2) {
            throw new ResponseStatusException(
                HttpStatus.TOO_MANY_REQUESTS,
                "글쓰기 요청이 너무 많습니다. 잠시 후 다시 시도하세요."
            );
        }
        deque.addLast(now);
    }

    /** 댓글 삽입 */
    @PostMapping("/comment-insert")
    public String insertComment(
            @RequestParam("post_id") Long postId,
            @RequestParam(value = "guest_name", required = false) String guestName,
            @RequestParam(value = "guest_password", required = false) String guestPassword,
            @RequestParam("content") String content,
            HttpServletRequest request,
            HttpSession session,
            Authentication authentication,
            RedirectAttributes ra
    ) {
        String ip = request.getRemoteAddr();
        String userId = null;
        if (authentication != null && authentication.isAuthenticated() && !(authentication instanceof AnonymousAuthenticationToken)) {
            userId = authentication.getName();
            session.setAttribute("user_id", userId);
        }

        try {
            commentService.addComment(postId, userId, guestName, guestPassword, content, ip);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/board/read?id=" + postId;
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/board/read?id=" + postId;
        }

        return "redirect:/board/read?id=" + postId;
    }

    /** 댓글 삭제 */
    @PostMapping("/comment-delete")
    public String deleteComment(
            @RequestParam("comment_id") Long commentId,
            @RequestParam("post_id") Long postId,
            @RequestParam(value = "guest_password", required = false) String guestPassword,
            HttpSession session,
            Authentication authentication,
            RedirectAttributes ra
    ) {
        String userId = null;
        if (authentication != null && authentication.isAuthenticated() && !(authentication instanceof AnonymousAuthenticationToken)) {
            userId = authentication.getName();
            session.setAttribute("user_id", userId);
        }

        boolean success = false;
        if (userId != null) {
            success = commentService.deleteByUser(commentId, userId);
        } else {
            if (guestPassword != null && !guestPassword.isEmpty()) {
                success = commentService.deleteByGuest(commentId, guestPassword, session);
            }
        }

        if (!success) {
            // 비회원 실패 누적/잠금은 service 내부에서 처리한 상태일 수 있으니 세션 상태 읽어서 메시지 결정
            Integer failCount = (Integer) session.getAttribute("guestDeleteFailCount");
            Long lockTime = (Long) session.getAttribute("guestDeleteLockTime");
            long now = System.currentTimeMillis();
            if (lockTime != null && now < lockTime) {
                ra.addFlashAttribute("error", "삭제 잠금중입니다. 잠시 후 다시 시도하세요.");
            } else {
                int remaining = 5 - (failCount == null ? 0 : failCount);
                ra.addFlashAttribute("error", "댓글 삭제 실패. 남은 시도 " + remaining + "회"); 
            }
        }

        return "redirect:/board/read?id=" + postId;
    }

    @PostMapping("/recommend")
    @ResponseBody
    public ResponseEntity<?> recommend(@RequestBody Map<String, Object> req,
                                       Authentication authentication) {

        if (authentication == null 
            || !authentication.isAuthenticated()
            || (authentication instanceof AnonymousAuthenticationToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String userId = authentication.getName();
        Long postId = req.get("id") instanceof Number ? ((Number) req.get("id")).longValue() : null;
        String type = req.getOrDefault("type", "normal").toString();

        if (postId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean alreadyRecommended = boardService.hasUserRecommended(postId, userId, "normal");
        boolean alreadyAdminRecommended = boardService.hasUserRecommended(postId, userId, "admin");

        boolean didChange = false;
        if ("admin".equals(type)) {
            if (!isAdmin) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            if (!alreadyAdminRecommended) {
                boardService.addAdminRecommend(postId, userId);
                didChange = true;
            }
        } else {
            if (!alreadyRecommended) {
                boardService.addRecommend(postId, userId);
                didChange = true;
            }
        }

        BoardDTO post = boardService.getPost(postId);
        if (post == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Map<String, Object> body = new java.util.HashMap<>();
        body.put("recommendCount", post.getRecommendCount());
        body.put("adminRecommendCount", post.getAdminRecommendCount());
        body.put("alreadyRecommended", !"admin".equals(type) && !didChange && alreadyRecommended);
        body.put("alreadyAdminRecommended", "admin".equals(type) && !didChange && alreadyAdminRecommended);

        return ResponseEntity.ok(body);
    }
}
