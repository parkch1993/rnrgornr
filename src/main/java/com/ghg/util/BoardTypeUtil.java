package com.ghg.util;

import java.util.HashMap;
import java.util.Map;

public class BoardTypeUtil {
    private static final Map<String, String[]> boardInfo = new HashMap<>();

    static {
        boardInfo.put("free",     new String[]{"자유게시판",   "자유로운 의견을 남겨주세요!"});
        boardInfo.put("review",   new String[]{"후기 게시판",   "여러분의 후기를 남겨주세요!"});
        boardInfo.put("qna",      new String[]{"문의 게시판",   "궁금한 점이 있다면 문의해주세요!"});
        boardInfo.put("schedule", new String[]{"일정 확인",     "업무 일정을 확인하세요!"});
    }

    // 게시판 제목, 부제목 반환
    public static String[] getBoardInfo(String boardType) {
        return boardInfo.getOrDefault(boardType, new String[]{"게시판", ""});
    }

    // 제목만
    public static String getTitle(String boardType) {
        return getBoardInfo(boardType)[0];
    }

    // 부제목만
    public static String getSubtitle(String boardType) {
        return getBoardInfo(boardType)[1];
    }

    // 유효한 boardType인지 확인
    public static boolean isValidType(String boardType) {
        return boardInfo.containsKey(boardType);
    }

    // 유효하지 않으면 기본값 반환
    public static String getSafeType(String boardType) {
        return isValidType(boardType) ? boardType : "free";
    }
}
