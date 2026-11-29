package egovframework.com.sym.ccm.ccc.service.impl;

import egovframework.com.sym.ccm.ccc.api.CmmnClCodeQueryApi;
import egovframework.com.sym.ccm.ccc.api.CmmnClCodeSummary;
import egovframework.com.sym.ccm.ccc.entity.CmmnClCode;
import egovframework.com.sym.ccm.ccc.repository.EgovCmmnClCodeManageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service("cccCmmnClCodeQueryApi")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CmmnClCodeQueryApiImpl implements CmmnClCodeQueryApi {

    private final EgovCmmnClCodeManageRepository repository;

    @Override
    public List<CmmnClCodeSummary> findAllInUse() {
        return repository.findAllByUseAtEquals("Y").stream()
                .map(clCode -> new CmmnClCodeSummary(clCode.getClCode(), clCode.getClCodeNm(), clCode.getClCodeDc(),
                        clCode.getUseAt(), clCode.getFrstRegistPnttm(), clCode.getFrstRegisterId(),
                        clCode.getLastUpdtPnttm(), clCode.getLastUpdusrId()))
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, String> findNames(Collection<String> clCodes) {
        Set<String> ids = clCodes.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Map.of();
        }
        Map<String, String> names = new HashMap<>();
        for (CmmnClCode clCode : repository.findAllById(ids)) {
            names.put(clCode.getClCode(), clCode.getClCodeNm());
        }
        return names;
    }

}
