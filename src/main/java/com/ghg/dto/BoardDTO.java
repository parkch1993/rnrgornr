package com.ghg.dto;

import java.sql.Timestamp;

public class BoardDTO {
    private int id;
    private int postNo;
    private String title;
    private String content;
    private String writerId;
    private String boardType;
    private Timestamp createdAt;

    private int viewCount;
    private int recommendCount;
    private int adminRecommendCount;
    private int commentCount;

    private boolean guest;         // 비회원 여부
    private String guestName;
    private String guestPassword;

    private String displayName;
    private String nickname;

    // --- Getters & Setters ---

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public int getPostNo() {
        return postNo;
    }
    public void setPostNo(int postNo) {
        this.postNo = postNo;
    }

    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }
    public void setContent(String content) {
        this.content = content;
    }

    public String getWriterId() {
        return writerId;
    }
    public void setWriterId(String writerId) {
        this.writerId = writerId;
    }

    public String getBoardType() {
        return boardType;
    }
    public void setBoardType(String boardType) {
        this.boardType = boardType;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public int getViewCount() {
        return viewCount;
    }
    public void setViewCount(int viewCount) {
        this.viewCount = viewCount;
    }

    public int getRecommendCount() {
        return recommendCount;
    }
    public void setRecommendCount(int recommendCount) {
        this.recommendCount = recommendCount;
    }

    public int getAdminRecommendCount() {
        return adminRecommendCount;
    }
    public void setAdminRecommendCount(int adminRecommendCount) {
        this.adminRecommendCount = adminRecommendCount;
    }

    public int getCommentCount() {
        return commentCount;
    }
    public void setCommentCount(int commentCount) {
        this.commentCount = commentCount;
    }

    // 반드시 다음 두 메서드를 포함하세요!
    public boolean isGuest() {
        return guest;
    }
    public void setGuest(boolean guest) {
        this.guest = guest;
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

    public String getDisplayName() {
        return displayName;
    }
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getNickname() {
        return nickname;
    }
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
}
