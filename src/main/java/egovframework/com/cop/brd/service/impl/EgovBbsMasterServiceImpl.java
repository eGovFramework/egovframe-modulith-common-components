package egovframework.com.cop.brd.service.impl;

import egovframework.com.cop.bbs.api.BbsMasterApi;
import egovframework.com.cop.bbs.api.BbsMasterDTO;
import egovframework.com.cop.bbs.api.BbsMasterOptnVO;
import egovframework.com.cop.bbs.api.BbsMasterScope;
import egovframework.com.cop.brd.service.BbsMasterVO;
import egovframework.com.cop.brd.service.EgovBbsMasterService;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 게시글 화면의 게시판 정보. 게시판(마스터)은 게시판관리 모듈의 API 로 가져온다.
 */
@Service("brdEgovBbsMasterService")
@RequiredArgsConstructor
public class EgovBbsMasterServiceImpl extends EgovAbstractServiceImpl implements EgovBbsMasterService {

    private final BbsMasterApi bbsMasterApi;

    @Override
    public BbsMasterDTO detail(BbsMasterVO bbsMasterVO) {
        return bbsMasterApi.detail(BbsMasterScope.general(), bbsMasterVO.getBbsId());
    }

    @Override
    public BbsMasterOptnVO selectBBSMasterOptn(String bbsId) {
        return bbsMasterApi.findOption(bbsId);
    }

    @Override
    public boolean isBbsMasterOptnAccessible(String bbsId, String uniqId) {
        if (bbsId == null || bbsId.isBlank() || uniqId == null || uniqId.isBlank()) {
            return false;
        }
        return bbsMasterApi.isInUse(bbsId);
    }

}
