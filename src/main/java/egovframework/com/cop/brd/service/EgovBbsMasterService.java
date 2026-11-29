package egovframework.com.cop.brd.service;

import egovframework.com.cop.bbs.api.BbsMasterDTO;
import egovframework.com.cop.bbs.api.BbsMasterOptnVO;

public interface EgovBbsMasterService {

    BbsMasterDTO detail(BbsMasterVO bbsMasterVO);

    BbsMasterOptnVO selectBBSMasterOptn(String bbsId);

    boolean isBbsMasterOptnAccessible(String bbsId, String uniqId);

}
