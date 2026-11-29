package egovframework.com.sym.api;

import java.util.List;

/**
 * 다른 모듈이 코드ID(codeId) 하위의 공통상세코드 목록을 조회할 때 쓰는 API.
 * 각 모듈이 개별적으로 갖고 있던 CmmnDetailCode entity/repository/service 사본을
 * 대체한다.
 */
public interface EgovCmmnDetailCodeLookupService {

    List<CmmnDetailCodeItem> list(String codeId);

}
