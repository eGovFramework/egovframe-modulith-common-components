package egovframework.com.sym.ccm.cde.service.impl;

import egovframework.com.sym.api.CmmnDetailCodeItem;
import egovframework.com.sym.api.EgovCmmnDetailCodeLookupService;
import egovframework.com.sym.ccm.cde.repository.EgovCmmnDetailCodeManageRepository;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("cdeEgovCmmnDetailCodeLookupService")
@RequiredArgsConstructor
public class EgovCmmnDetailCodeLookupServiceImpl extends EgovAbstractServiceImpl implements EgovCmmnDetailCodeLookupService {

    private final EgovCmmnDetailCodeManageRepository repository;

    @Override
    public List<CmmnDetailCodeItem> list(String codeId) {
        return repository.findByCmmnDetailCodeId_CodeIdAndUseAt(codeId, "Y")
                .stream()
                .map(cmmnDetailCode -> new CmmnDetailCodeItem(cmmnDetailCode.getCmmnDetailCodeId().getCode(), cmmnDetailCode.getCodeNm()))
                .toList();
    }

}
