package com.ghg.dao;

import com.ghg.dto.CommentDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class CommentDAO {

    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwordEncoder;

    public CommentDAO(JdbcTemplate jdbc, PasswordEncoder passwordEncoder) {
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
    }

    private static String maskIp(String ip) {
        if (ip == null || !ip.contains(".")) return "";
        String[] parts = ip.split("\\.");
        return parts[0] + "." + parts[1] + ".*.*";
    }

    private static final RowMapper<CommentDTO> COMMENT_MAPPER = new RowMapper<>() {
        @Override
        public CommentDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
            CommentDTO dto = new CommentDTO();
            dto.setId(rs.getInt("id"));
            dto.setPostId(rs.getInt("post_id"));
            dto.setWriterId(rs.getString("writer_id"));
            dto.setContent(rs.getString("content"));
            dto.setCreatedAt(rs.getTimestamp("created_at"));
            dto.setGuestName(rs.getString("guest_name"));
            dto.setNickname(rs.getString("nickname"));

            String ip = rs.getString("writer_ip");
            dto.setWriterIp(ip);
            dto.setShortIp(maskIp(ip));
            return dto;
        }
    };

    /** 포스트의 모든 댓글 조회 */
    public List<CommentDTO> getComments(int postId) {
        String sql = """
                SELECT c.id, c.post_id, c.writer_id, c.content, c.created_at, c.writer_ip,
                       c.guest_name, u.nickname
                  FROM comment c
                  LEFT JOIN [users] u ON c.writer_id = u.user_id
                 WHERE c.post_id = ?
                 ORDER BY c.created_at ASC
                """;
        return jdbc.query(sql, new Object[]{postId}, COMMENT_MAPPER);
    }

    /** 댓글 1건 조회 (비회원 비밀번호 검증용, 해시 포함) */
    public CommentDTO getCommentById(int commentId) {
        String sql = "SELECT id, writer_id, guest_password FROM comment WHERE id = ?";
        return jdbc.query(sql, new Object[]{commentId}, rs -> {
            if (rs.next()) {
                CommentDTO dto = new CommentDTO();
                dto.setId(rs.getInt("id"));
                dto.setWriterId(rs.getString("writer_id"));
                dto.setGuestPassword(rs.getString("guest_password"));
                return dto;
            }
            return null;
        });
    }

    /** 회원 댓글 삭제 */
    public boolean deleteCommentByUser(int commentId, String userId) {
        String sql = "DELETE FROM comment WHERE id = ? AND writer_id = ?";
        return jdbc.update(sql, commentId, userId) > 0;
    }

    /**
     * 비회원 댓글 삭제 (비밀번호 검증 포함)
     * 이 메서드는 비밀번호 검증과 삭제를 함께 한다. legacy SHA256이면 비교만 하고,
     * 실제 BCrypt 업그레이드는 서비스에서 `replaceGuestPasswordWithBcrypt`로 처리해야 함.
     */
    public boolean deleteCommentByGuest(int commentId, String rawPassword, String storedHash, boolean storedIsLegacySha256) {
        if (storedHash == null) return false;

        boolean passwordMatches;
        if (storedIsLegacySha256) {
            // SHA256 비교
            String sha256OfInput;
            try {
                java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
                byte[] hash = md.digest(rawPassword.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                StringBuilder hex = new StringBuilder();
                for (byte b : hash) {
                    hex.append(String.format("%02x", b));
                }
                sha256OfInput = hex.toString();
            } catch (Exception e) {
                return false;
            }
            if (!sha256OfInput.equals(storedHash)) {
                return false;
            }
            passwordMatches = true;
        } else {
            passwordMatches = passwordEncoder.matches(rawPassword, storedHash);
        }

        if (!passwordMatches) return false;

        String sqlDelete = "DELETE FROM comment WHERE id = ?";
        return jdbc.update(sqlDelete, commentId) > 0;
    }

    /** 댓글 삽입 (로그인 유저/비회원 구분은 DTO에서 처리된 상태라고 가정) */
    public void insertComment(CommentDTO dto) {
        String sql;
        if (dto.isGuest()) {
            sql = """
                INSERT INTO comment (
                    post_id, writer_id, guest_name, guest_password, content, writer_ip, created_at
                ) VALUES (
                    ?, NULL, ?, ?, ?, ?, GETDATE()
                )
                """;
            jdbc.update(sql,
                    dto.getPostId(),
                    dto.getGuestName(),
                    dto.getGuestPassword(), // 이건 BCrypt 혹은 legacy라면 그대로 들어온 해시
                    dto.getContent(),
                    dto.getWriterIp()
            );
        } else {
            sql = """
                INSERT INTO comment (
                    post_id, writer_id, guest_name, guest_password, content, writer_ip, created_at
                ) VALUES (
                    ?, ?, NULL, NULL, ?, ?, GETDATE()
                )
                """;
            jdbc.update(sql,
                    dto.getPostId(),
                    dto.getWriterId(),
                    dto.getContent(),
                    dto.getWriterIp()
            );
        }
    }

    /** legacy SHA256에서 성공한 후 BCrypt로 비밀번호 해시를 교체 (점진 마이그레이드) */
    public void replaceGuestPasswordWithBcrypt(int commentId, String bcryptHash) {
        String sql = "UPDATE comment SET guest_password = ? WHERE id = ?";
        jdbc.update(sql, bcryptHash, commentId);
    }
}
