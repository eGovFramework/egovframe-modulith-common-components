package egovframework.com.cop.brd.repository;

import egovframework.com.cop.brd.entity.Stsfdg;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository("brdEgovStsfdgRepository")
public interface EgovStsfdgRepository extends JpaRepository<Stsfdg, String> {

    Page<Stsfdg> findAllByBbsIdAndNttIdAndUseAt(String bbsId, Long nttId, String useAt, Pageable pageable);

    @Query("""
            select coalesce(avg(s.stsfdg), 0.0) from brdStsfdg s
            where s.bbsId = :bbsId and s.nttId = :nttId and s.useAt = 'Y'
            """)
    double averageRating(@Param("bbsId") String bbsId, @Param("nttId") long nttId);

}
