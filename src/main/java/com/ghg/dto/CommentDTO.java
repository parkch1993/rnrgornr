package com.ghg.dto;

import java.sql.Timestamp;

public class CommentDTO {
    private int id;
    private int postId;
    private String writerId; // 로그인 유저면 이거 있음
    private String writerIp;
    private String content;
    private Timestamp createdAt;

    // 비회원 정보
    private String guestName;
    private String guestPassword; // 해시 저장 (BCrypt 또는 legacy SHA256)

    // 보여줄 이름 (로그인 유저면 nickname, 비회원이면 guestName)
    private String nickname; // 로그인 유저의 닉네임 (users 테이블에서 JOIN해서 채움)

    // IP 마스킹
    private String shortIp;

    // 게스트 여부 판단 (writerId가 없으면 비회원)
    public boolean isGuest() {
        return writerId == null || writerId.trim().isEmpty();
    }

    // 표시 이름: 비회원이면 guestName, 아니면 nickname
    public String getDisplayName() {
        if (isGuest()) {
            return guestName != null ? guestName : "";
        } else {
            return nickname != null ? nickname : writerId;
        }
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPostId() { return postId; }
    public void setPostId(int postId) { this.postId = postId; }

    public String getWriterId() { return writerId; }
    public void setWriterId(String writerId) { this.writerId = writerId; }

    public String getWriterIp() { return writerIp; }
    public void setWriterIp(String writerIp) { this.writerIp = writerIp; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getShortIp() {
        return shortIp;
    }

    public void setShortIp(String shortIp) {
        this.shortIp = shortIp;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getGuestName() {
        return guestName;
    }

    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }

    public String getGuestPassword() {
        return guestPassword;
    }

    public void setGuestPassword(String guestPassword) {
        this.guestPassword = guestPassword;
    }

    @Override
    public String toString() {
        return "CommentDTO{" +
                "id=" + id +
                ", postId=" + postId +
                ", writerId='" + writerId + '\'' +
                ", writerIp='" + writerIp + '\'' +
                ", content='" + content + '\'' +
                ", createdAt=" + createdAt +
                ", guestName='" + guestName + '\'' +
                ", nickname='" + nickname + '\'' +
                ", shortIp='" + shortIp + '\'' +
                '}';
    }
}
