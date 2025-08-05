package com.ghg.service;

import com.ghg.dao.BoardDAO;
import com.ghg.dao.CommentDAO;
import com.ghg.dto.BoardDTO;
import com.ghg.dto.CommentDTO;
import com.ghg.util.BoardTypeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BoardService {

    private final BoardDAO boardDao;
    private final CommentDAO commentDao;
    private final PasswordEncoder passwordEncoder; // guest password 암호화/검증

    /**
     * 공지글 조회
     */
    public List<BoardDTO> getNotices(String boardType, int limit) {
        return boardDao.getNotices(boardType, limit);
    }

    /**
     * 게시글 목록 조회
     */
    public List<BoardDTO> getBoardList(String boardType, int page, int pageSize, String keyword) {
        int offset = (page - 1) * pageSize;
        if (keyword != null && !keyword.trim().isEmpty()) {
            return boardDao.searchBoardList(boardType, keyword.trim(), offset, pageSize);
        } else {
            return boardDao.getBoardList(boardType, offset, pageSize);
        }
    }

    /**
     * 전체 페이지 수 계산
     */
    public int getTotalPages(String boardType, int pageSize, String keyword) {
        int totalCount;
        if (keyword != null && !keyword.trim().isEmpty()) {
            totalCount = boardDao.getSearchCount(boardType, keyword.trim());
        } else {
            totalCount = boardDao.getTotalCount(boardType);
        }
        return (int) Math.ceil(totalCount / (double) pageSize);
    }

    /**
     * 게시판 제목
     */
    public String getTitle(String boardType) {
        return BoardTypeUtil.getTitle(boardType);
    }

    /**
     * 게시판 부제목
     */
    public String getSubtitle(String boardType) {
        return BoardTypeUtil.getSubtitle(boardType);
    }

    /**
     * 페이징 시작 페이지 계산
     */
    public int getStartPage(int currentPage) {
        return Math.max(1, currentPage - 2);
    }

    /**
     * 페이징 끝 페이지 계산
     */
    public int getEndPage(int currentPage, int totalPages) {
        return Math.min(totalPages, currentPage + 2);
    }

    /**
     * 단일 게시글 조회
     */
    public BoardDTO getPost(Long postId) {
        return boardDao.getPostById(postId);
    }

    /**
     * 해당 게시글의 댓글 목록 조회
     */
    public List<CommentDTO> getComments(Long postId) {
        return commentDao.getComments(postId.intValue());
    }

    /**
     * 조회수 증가
     */
    public void increaseViewCount(Long postId) {
        boardDao.increaseViewCount(postId);
    }

    /**
     * 이전/다음 게시글 조회
     */
    public BoardDTO getPrevPost(int postNo, String boardType) {
        return boardDao.getPrevPost(postNo, boardType);
    }

    public BoardDTO getNextPost(int postNo, String boardType) {
        return boardDao.getNextPost(postNo, boardType);
    }

    /**
     * 게시글 쓰기 (로그인/비회원 구분은 호출자가 dto에 세팅해서 넘기는 구조)
     */
    @Transactional
    public void writePost(BoardDTO dto) {
        // 비회원이면 패스워드가 이미 암호화돼서 들어온다고 가정 (컨트롤러가 passwordEncoder로 처리)
        boardDao.insertPost(dto);
    }

    /**
     * 추천 관련
     */
    public boolean hasUserRecommended(Long postId, String userId, String type) {
        return boardDao.hasUserRecommended(postId, userId, type);
    }

    @Transactional
    public boolean addRecommend(Long postId, String userId) {
        if (hasUserRecommended(postId, userId, "normal")) {
            return false;
        }
        boardDao.addRecommendation(postId, userId, "normal");
        boardDao.incrementRecommendCount(postId);
        return true;
    }

    @Transactional
    public boolean addAdminRecommend(Long postId, String userId) {
        if (hasUserRecommended(postId, userId, "admin")) {
            return false;
        }
        boardDao.addRecommendation(postId, userId, "admin");
        boardDao.incrementAdminRecommendCount(postId);
        return true;
    }
}
