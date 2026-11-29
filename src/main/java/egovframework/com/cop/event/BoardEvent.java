package egovframework.com.cop.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * board 모듈에서 게시글이 변경(등록/수정/삭제)되었음을 알리는 도메인 이벤트.
 * search 모듈은 이 이벤트를 구독해 OpenSearch 색인을 갱신한다.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardEvent {

    private BoardEventType eventType;
    private Long nttId;
    private String bbsId;
    private String nttSj;
    private String nttCn;
    private LocalDateTime eventDateTime;

}
