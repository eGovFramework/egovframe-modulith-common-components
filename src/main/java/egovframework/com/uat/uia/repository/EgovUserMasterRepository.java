package egovframework.com.uat.uia.repository;

import egovframework.com.uat.uia.entity.UserMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository("uiaEgovUserMasterRepository")
public interface EgovUserMasterRepository extends JpaRepository<UserMaster, String> {

    List<UserMaster> findByEsntlIdIn(Collection<String> esntlIds);

    List<UserMaster> findByUserNmContaining(String keyword);

    List<UserMaster> findByUserNm(String userNm);

    /** 로그인 화면이 전송하는 사용자구분(USER_SE)+아이디로 조회 */
    @Query("select u from uiaUserMaster u where concat(u.userSe, u.userId) = :loginName")
    List<UserMaster> findByLoginName(@Param("loginName") String loginName);

}
