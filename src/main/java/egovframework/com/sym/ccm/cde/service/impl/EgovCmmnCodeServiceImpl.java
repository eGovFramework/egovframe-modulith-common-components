package egovframework.com.sym.ccm.cde.service.impl;

import egovframework.com.sym.ccm.cca.api.CmmnCodeQueryApi;
import egovframework.com.sym.ccm.cde.service.CmmnCodeVO;
import egovframework.com.sym.ccm.cde.service.EgovCmmnCodeService;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 공통코드 선택 목록. 공통코드는 공통코드 모듈의 조회 API 로 가져온다.
 */
@Service("cdeEgovCmmnCodeServiceImpl")
@RequiredArgsConstructor
public class EgovCmmnCodeServiceImpl extends EgovAbstractServiceImpl implements EgovCmmnCodeService {

    private final CmmnCodeQueryApi cmmnCodeQueryApi;

    @Override
    public List<CmmnCodeVO> list(String clCode) {
        return cmmnCodeQueryApi.findAllByClCode(clCode).stream().map(code -> {
            CmmnCodeVO cmmnCodeVO = new CmmnCodeVO();
            cmmnCodeVO.setCodeId(code.codeId());
            cmmnCodeVO.setCodeIdNm(code.codeIdNm());
            return cmmnCodeVO;
        }).collect(Collectors.toList());
    }

}
