package egovframework.com.uss.olp.qtm.service.impl;

import egovframework.com.uss.olp.qtm.api.QustnrTmplatQueryApi;
import egovframework.com.uss.olp.qtm.api.QustnrTmplatSummary;
import egovframework.com.uss.olp.qtm.entity.QustnrTmplat;
import egovframework.com.uss.olp.qtm.repository.EgovQustnrTmplatRepository;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service("qtmQustnrTmplatQueryApi")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QustnrTmplatQueryApiImpl extends EgovAbstractServiceImpl implements QustnrTmplatQueryApi {

    private final EgovQustnrTmplatRepository repository;

    private static QustnrTmplatSummary toSummary(QustnrTmplat qustnrTmplat) {
        return new QustnrTmplatSummary(qustnrTmplat.getQustnrTmplatId(), qustnrTmplat.getQustnrTmplatTy(),
                qustnrTmplat.getQustnrTmplatDc(), qustnrTmplat.getQustnrTmplatPathNm(),
                qustnrTmplat.getFrstRegisterId(), qustnrTmplat.getLastUpdusrId(),
                qustnrTmplat.getQustnrTmplatImageInfo());
    }

    @Override
    public List<QustnrTmplatSummary> findAll() {
        return repository.findAll().stream().map(QustnrTmplatQueryApiImpl::toSummary).collect(Collectors.toList());
    }

    @Override
    public Map<String, String> findTypesByIds(Collection<String> qustnrTmplatIds) {
        if (qustnrTmplatIds.isEmpty()) {
            return Map.of();
        }
        Map<String, String> types = new HashMap<>();
        for (QustnrTmplat qustnrTmplat : repository.findAllById(new HashSet<>(qustnrTmplatIds))) {
            types.put(qustnrTmplat.getQustnrTmplatId(), qustnrTmplat.getQustnrTmplatTy());
        }
        return types;
    }

    @Override
    public Optional<byte[]> findImage(String qustnrTmplatId) {
        return repository.findById(qustnrTmplatId).map(QustnrTmplat::getQustnrTmplatImageInfo);
    }

}
