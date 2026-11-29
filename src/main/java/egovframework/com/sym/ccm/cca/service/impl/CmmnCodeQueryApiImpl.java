package egovframework.com.sym.ccm.cca.service.impl;

import egovframework.com.sym.ccm.cca.api.CmmnCodeQueryApi;
import egovframework.com.sym.ccm.cca.api.CmmnCodeSummary;
import egovframework.com.sym.ccm.cca.entity.CmmnCode;
import egovframework.com.sym.ccm.cca.reposiroty.EgovCmmnCodeManageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service("ccaCmmnCodeQueryApi")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CmmnCodeQueryApiImpl implements CmmnCodeQueryApi {

    private final EgovCmmnCodeManageRepository repository;

    @Override
    public List<CmmnCodeSummary> findAllByClCode(String clCode) {
        return repository.findAllByClCode(clCode).stream()
                .map(code -> new CmmnCodeSummary(code.getCodeId(), code.getCodeIdNm(), code.getClCode(), code.getUseAt()))
                .collect(Collectors.toList());
    }

    @Override
    public List<String> findCodeIdsInUse() {
        return repository.findAllByUseAt("Y").stream().map(CmmnCode::getCodeId).collect(Collectors.toList());
    }

    @Override
    public Map<String, String> findNames(Collection<String> codeIds) {
        Set<String> ids = codeIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Map.of();
        }
        Map<String, String> names = new HashMap<>();
        for (CmmnCode code : repository.findAllById(ids)) {
            names.put(code.getCodeId(), code.getCodeIdNm());
        }
        return names;
    }

}
