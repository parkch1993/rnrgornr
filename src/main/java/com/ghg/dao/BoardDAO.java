package com.ghg.dao;

import com.ghg.dto.BoardDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class BoardDAO {

    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwordEncoder; // guest password 검증용

    public BoardDAO(JdbcTemplate jdbc, PasswordEncoder passwordEncoder) {
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
    }

    private static final RowMapper<BoardDTO> NOTICE_MAPPER = (rs, rowNum) -> {
        BoardDTO dto = new BoardDTO();
        dto.setId(rs.getInt("id"));
        dto.setPostNo(rs.getInt("post_no"));
        dto.setTitle(rs.getString("title"));
        dto.setWriterId(rs.getString("writer_id"));
        dto.setBoardType(rs.getString("board_type"));
        dto.setCreatedAt(rs.getTimestamp("created_at"));
        dto.setViewCount(rs.getInt("view_count"));
        dto.setRecommendCount(rs.getInt("recommend_count"));
        dto.setAdminRecommendCount(rs.getInt("admin_recommend_count"));
        return dto;
    };

    private static final RowMapper<BoardDTO> LIST_MAPPER = (rs, rowNum) -> {
        BoardDTO dto = new BoardDTO();
        dto.setId(rs.getInt("id"));
        dto.setPostNo(rs.getInt("post_no"));
        dto.setTitle(rs.getString("title"));
        dto.setWriterId(rs.getString("writer_id"));
        dto.setBoardType(rs.getString("board_type"));
        dto.setCreatedAt(rs.getTimestamp("created_at"));
        dto.setViewCount(rs.getInt("view_count"));
        dto.setRecommendCount(rs.getInt("recommend_count"));
        dto.setAdminRecommendCount(rs.getInt("admin_recommend_count"));
        dto.setCommentCount(rs.getInt("commentCount"));
        dto.setDisplayName(rs.getString("display_name"));
        dto.setGuest(rs.getBoolean("is_guest"));
        return dto;
    };

    public List<BoardDTO> getNotices(String boardType, int limit) {
        String sql = """
                SELECT id, post_no, title, writer_id, board_type, created_at, view_count,
                       recommend_count, admin_recommend_count
                FROM board
                WHERE board_type = ? AND is_notice = 1 AND is_deleted = 0
                ORDER BY post_no DESC
                OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY
                """;
        return jdbc.query(sql, new Object[]{boardType, limit}, NOTICE_MAPPER);
    }

    public List<BoardDTO> getBoardList(String boardType, int offset, int pageSize) {
        String sql = """
                SELECT b.id, b.post_no, b.title, b.writer_id, b.board_type, b.created_at, b.view_count,
                       b.recommend_count, b.admin_recommend_count, ISNULL(c.comment_count,0) AS commentCount,
                       CASE WHEN b.is_guest=1 THEN b.guest_name ELSE u.nickname END AS display_name, b.is_guest
                FROM board b
                LEFT JOIN [users] u ON b.writer_id=u.user_id
                LEFT JOIN (SELECT post_id, COUNT(*) AS comment_count FROM comment GROUP BY post_id) c ON b.id=c.post_id
                WHERE b.board_type=? AND b.is_notice=0 AND b.is_deleted=0
                ORDER BY b.post_no DESC
                OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
                """;
        return jdbc.query(sql, new Object[]{boardType, offset, pageSize}, LIST_MAPPER);
    }

    public List<BoardDTO> searchBoardList(String boardType, String keyword, int offset, int pageSize) {
        String sql = """
                SELECT b.id, b.post_no, b.title, b.writer_id, b.board_type, b.created_at, b.view_count,
                       b.recommend_count, b.admin_recommend_count, ISNULL(c.comment_count,0) AS commentCount
                FROM board b
                LEFT JOIN (SELECT post_id, COUNT(*) AS comment_count FROM comment GROUP BY post_id) c ON b.id=c.post_id
                WHERE b.board_type=? AND b.is_notice=0 AND b.is_deleted=0 AND b.title LIKE ? ESCAPE '\\'
                ORDER BY b.post_no DESC
                OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
                """;
        String esc = escapeLike(keyword);
        return jdbc.query(sql, new Object[]{boardType, "%" + esc + "%", offset, pageSize}, (rs, rn) -> {
            BoardDTO dto = new BoardDTO();
            dto.setId(rs.getInt("id"));
            dto.setPostNo(rs.getInt("post_no"));
            dto.setTitle(rs.getString("title"));
            dto.setWriterId(rs.getString("writer_id"));
            dto.setBoardType(rs.getString("board_type"));
            dto.setCreatedAt(rs.getTimestamp("created_at"));
            dto.setViewCount(rs.getInt("view_count"));
            dto.setRecommendCount(rs.getInt("recommend_count"));
            dto.setAdminRecommendCount(rs.getInt("admin_recommend_count"));
            dto.setCommentCount(rs.getInt("commentCount"));
            return dto;
        });
    }

    public int getTotalCount(String boardType) {
        String sql = "SELECT COUNT(*) FROM board WHERE board_type=? AND is_notice=0 AND is_deleted=0";
        return jdbc.queryForObject(sql, new Object[]{boardType}, Integer.class);
    }

    public int getSearchCount(String boardType, String keyword) {
        String sql = "SELECT COUNT(*) FROM board WHERE board_type=? AND is_notice=0 AND is_deleted=0 AND title LIKE ? ESCAPE '\\'";
        String esc = escapeLike(keyword);
        return jdbc.queryForObject(sql, new Object[]{boardType, "%" + esc + "%"}, Integer.class);
    }

    public void increaseViewCount(Long id) {
        String sql = "UPDATE board SET view_count=view_count+1 WHERE id=?";
        jdbc.update(sql, id);
    }

    public BoardDTO getPostById(Long id) {
        String sql = """
                SELECT b.id, b.post_no, b.title, b.content, b.writer_id, b.board_type, b.created_at,
                       b.view_count, b.recommend_count, b.admin_recommend_count, b.guest_name, u.nickname, b.is_guest
                FROM board b LEFT JOIN [users] u ON b.writer_id=u.user_id WHERE b.id=?
                """;
        return jdbc.query(sql, new Object[]{id}, rs -> {
            if (rs.next()) {
                BoardDTO dto = new BoardDTO();
                dto.setId(rs.getInt("id"));
                dto.setPostNo(rs.getInt("post_no"));
                dto.setTitle(rs.getString("title"));
                dto.setContent(rs.getString("content"));
                dto.setWriterId(rs.getString("writer_id"));
                dto.setBoardType(rs.getString("board_type"));
                dto.setCreatedAt(rs.getTimestamp("created_at"));
                dto.setViewCount(rs.getInt("view_count"));
                dto.setRecommendCount(rs.getInt("recommend_count"));
                dto.setAdminRecommendCount(rs.getInt("admin_recommend_count"));
                boolean isGuest = rs.getBoolean("is_guest");
                dto.setGuest(isGuest);
                if (isGuest) {
                    dto.setGuestName(rs.getString("guest_name"));
                } else {
                    dto.setNickname(rs.getString("nickname"));
                }
                return dto;
            }
            return null;
        });
    }

    public void insertPost(BoardDTO dto) {
        // post_no 동시성 보호: 같은 board_type에 대해 잠금 걸고 최대값 +1
        String nextNoSql = """
            SELECT ISNULL(MAX(post_no), 0) + 1
            FROM board WITH (UPDLOCK, HOLDLOCK)
            WHERE board_type = ?
            """;
        Integer nextNo = jdbc.queryForObject(nextNoSql, Integer.class, dto.getBoardType());
        if (nextNo == null) {
            nextNo = 1;
        }

        if (dto.isGuest()) {
            String sql = """
                INSERT INTO board (
                    post_no, title, content, board_type,
                    created_at, view_count, recommend_count, admin_recommend_count,
                    is_notice, is_deleted, is_guest,
                    writer_id, guest_name, guest_password
                ) VALUES (
                    ?, ?, ?, ?,
                    GETDATE(), 0, 0, 0,
                    0, 0, 1,
                    NULL, ?, ?
                )
                """;
            jdbc.update(sql,
                    nextNo,
                    dto.getTitle(),
                    dto.getContent(),
                    dto.getBoardType(),
                    dto.getGuestName(),
                    dto.getGuestPassword()
            );
        } else {
            String sql = """
                INSERT INTO board (
                    post_no, title, content, board_type,
                    created_at, view_count, recommend_count, admin_recommend_count,
                    is_notice, is_deleted, is_guest,
                    writer_id, guest_name, guest_password
                ) VALUES (
                    ?, ?, ?, ?,
                    GETDATE(), 0, 0, 0,
                    0, 0, 0,
                    ?, NULL, NULL
                )
                """;
            jdbc.update(sql,
                    nextNo,
                    dto.getTitle(),
                    dto.getContent(),
                    dto.getBoardType(),
                    dto.getWriterId()
            );
        }
    }

    public boolean checkGuestPassword(int postId, String inputPassword, String storedEncoded) {
        if (storedEncoded == null) return false;
        return passwordEncoder.matches(inputPassword, storedEncoded);
    }

    public boolean isGuestPost(int postId) {
        String sql = "SELECT is_guest FROM board WHERE id=?";
        Boolean result = jdbc.queryForObject(sql, new Object[]{postId}, Boolean.class);
        return Boolean.TRUE.equals(result);
    }

    public String getWriterId(int postId) {
        String sql = "SELECT writer_id FROM board WHERE id=?";
        return jdbc.queryForObject(sql, new Object[]{postId}, String.class);
    }

    public String getBoardType(int postId) {
        String sql = "SELECT board_type FROM board WHERE id=?";
        return jdbc.queryForObject(sql, new Object[]{postId}, String.class);
    }

    public void softDeletePost(int postId) {
        String sql = "UPDATE board SET is_deleted=1 WHERE id=?";
        jdbc.update(sql, postId);
    }

    public void updatePost(int id, String title, String content) {
        String sql = "UPDATE board SET title=?, content=? WHERE id=?";
        jdbc.update(sql, title, content, id);
    }

    // 이미 추천했는지 확인 (일반 / 관리자 구분)
    public boolean hasUserRecommended(Long postId, String userId, String type) {
        String sql = "SELECT COUNT(1) FROM board_recommend WHERE post_id = ? AND user_id = ? AND type = ?";
        Integer count = jdbc.queryForObject(sql, Integer.class, postId, userId, type);
        return count != null && count > 0;
    }

    // 추천 기록 추가
    public void addRecommendation(Long postId, String userId, String type) {
        String sql = "INSERT INTO board_recommend (post_id, user_id, type, recommended_at) VALUES (?, ?, ?, GETDATE())";
        jdbc.update(sql, postId, userId, type);
    }

    public void incrementRecommendCount(Long postId) {
        String sql = "UPDATE board SET recommend_count = recommend_count + 1 WHERE id = ?";
        jdbc.update(sql, postId);
    }

    public void incrementAdminRecommendCount(Long postId) {
        String sql = "UPDATE board SET admin_recommend_count = admin_recommend_count + 1 WHERE id = ?";
        jdbc.update(sql, postId);
    }

    // 유틸: LIKE escape
    private String escapeLike(String param) {
        if (param == null) return "";
        return param.replace("\\", "\\%")
                    .replace("%", "\\_")
                    .replace("_", "\\_");
    }
}
