package egovframework.com.cop.bbs.repository;

import egovframework.com.cop.bbs.entity.TmplatInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository("bbsEgovTmplatInfoRepository")
public interface EgovTmplatInfoRepository extends JpaRepository<TmplatInfo, String> {
}
