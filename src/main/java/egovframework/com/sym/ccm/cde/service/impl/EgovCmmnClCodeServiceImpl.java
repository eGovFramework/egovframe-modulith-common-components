package egovframework.com.sym.ccm.cde.service.impl;

import egovframework.com.sym.ccm.ccc.api.CmmnClCodeQueryApi;
import egovframework.com.sym.ccm.cde.service.CmmnClCodeVO;
import egovframework.com.sym.ccm.cde.service.EgovCmmnClCodeService;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 공통분류코드 선택 목록. 분류코드는 공통분류코드 모듈의 조회 API 로 가져온다.
 */
@Service("cdeEgovCmmnClCodeServiceImpl")
@RequiredArgsConstructor
public class EgovCmmnClCodeServiceImpl extends EgovAbstractServiceImpl implements EgovCmmnClCodeService {

    private final CmmnClCodeQueryApi cmmnClCodeQueryApi;

    @Override
    public List<CmmnClCodeVO> list() {
        return cmmnClCodeQueryApi.findAllInUse().stream().map(clCode -> {
            CmmnClCodeVO cmmnClCodeVO = new CmmnClCodeVO();
            cmmnClCodeVO.setClCode(clCode.clCode());
            cmmnClCodeVO.setClCodeNm(clCode.clCodeNm());
            return cmmnClCodeVO;
        }).collect(Collectors.toList());
    }

}
