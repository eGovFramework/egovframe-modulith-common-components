package egovframework.com.uat.uia.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Immutable;

/**
 * 사용자 정보 (MSATNUSERINFO) 조회 전용
 */
@Entity(name = "uiaUserMaster")
@Getter
@Setter
@Table(name = "MSATNUSERINFO")
@Immutable
public class UserMaster {

    @Id
    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "ESNTL_ID")
    private String esntlId;

    @Column(name = "USER_NM")
    private String userNm;

    @Column(name = "USER_SE")
    private String userSe;

    @Column(name = "GROUP_ID")
    private String groupId;

}
