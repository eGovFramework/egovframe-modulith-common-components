package egovframework.com.sym.ccm.cca.reposiroty;

import egovframework.com.sym.ccm.cca.entity.CmmnCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository("ccaEgovCmmnCodeManageRepository")
public interface EgovCmmnCodeManageRepository extends JpaRepository<CmmnCode, String>, JpaSpecificationExecutor<CmmnCode> {

    List<CmmnCode> findAllByClCode(String clCode);

    List<CmmnCode> findAllByUseAt(String useAt);

}
