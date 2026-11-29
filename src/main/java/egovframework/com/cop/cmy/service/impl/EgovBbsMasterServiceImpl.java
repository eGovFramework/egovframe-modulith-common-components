package egovframework.com.cop.cmy.service.impl;

import egovframework.com.cop.bbs.api.BbsMasterApi;
import egovframework.com.cop.bbs.api.BbsMasterCommand;
import egovframework.com.cop.bbs.api.BbsMasterDTO;
import egovframework.com.cop.bbs.api.BbsMasterScope;
import egovframework.com.cop.cmy.service.BbsMasterVO;
import egovframework.com.cop.cmy.service.EgovBbsMasterService;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 커뮤니티 게시판 관리. 게시판(마스터)은 게시판관리 모듈의 API 로 다룬다.
 */
@Service("cmyEgovBbsMasterService")
@RequiredArgsConstructor
public class EgovBbsMasterServiceImpl extends EgovAbstractServiceImpl implements EgovBbsMasterService {

    private final BbsMasterApi bbsMasterApi;

    private static BbsMasterCommand toCommand(BbsMasterVO vo) {
        return new BbsMasterCommand(vo.getBbsId(), vo.getBbsNm(), vo.getBbsIntrcn(), vo.getBbsTyCode(),
                vo.getReplyPosblAt(), vo.getFileAtchPosblAt(), vo.getAtchPosblFileNumber(), vo.getAtchPosblFileSize(),
                vo.getUseAt(), vo.getTmplatId(), vo.getCmmntyId(), vo.getBlogId(), vo.getBlogAt(), vo.getBbsOption());
    }

    @Override
    public Page<BbsMasterDTO> list(BbsMasterVO bbsMasterVO) {
        return bbsMasterApi.list(BbsMasterScope.community(bbsMasterVO.getCmmntyId()), bbsMasterVO.getSearchCondition(),
                bbsMasterVO.getSearchKeyword(),
                PageRequest.of(bbsMasterVO.getFirstIndex(), bbsMasterVO.getRecordCountPerPage()));
    }

    @Override
    public BbsMasterDTO detail(BbsMasterVO bbsMasterVO) {
        return bbsMasterApi.detail(BbsMasterScope.community(bbsMasterVO.getCmmntyId()), bbsMasterVO.getBbsId());
    }

    @Override
    public BbsMasterVO insert(BbsMasterVO bbsMasterVO, Map<String, String> userInfo) {
        String bbsId = bbsMasterApi.insert(toCommand(bbsMasterVO), userInfo.get("uniqId"));
        if (bbsId == null) {
            return null;
        }
        bbsMasterVO.setBbsId(bbsId);
        return bbsMasterVO;
    }

    @Override
    public BbsMasterVO update(BbsMasterVO bbsMasterVO, Map<String, String> userInfo) {
        String uniqId = userInfo != null ? userInfo.get("uniqId") : null;
        return bbsMasterApi.update(toCommand(bbsMasterVO), uniqId) ? bbsMasterVO : null;
    }

}
