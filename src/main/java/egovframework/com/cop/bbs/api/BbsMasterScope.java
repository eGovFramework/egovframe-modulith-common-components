package egovframework.com.cop.bbs.api;

/**
 * 게시판 범위. 일반 게시판(블로그·커뮤니티에 속하지 않음), 특정 블로그의 게시판, 특정 커뮤니티의 게시판,
 * 전체 게시판(게시판관리 목록: 일반·블로그·커뮤니티 게시판 모두).
 */
public record BbsMasterScope(Type type, String id) {

    public static BbsMasterScope general() {
        return new BbsMasterScope(Type.GENERAL, null);
    }

    public static BbsMasterScope all() {
        return new BbsMasterScope(Type.ALL, null);
    }

    public static BbsMasterScope blog(String blogId) {
        return new BbsMasterScope(Type.BLOG, blogId);
    }

    public static BbsMasterScope community(String cmmntyId) {
        return new BbsMasterScope(Type.COMMUNITY, cmmntyId);
    }

    public enum Type {
        GENERAL, BLOG, COMMUNITY, ALL
    }
}
