package egovframework.com.sym.ccm.cde.service.impl;

import egovframework.com.sym.ccm.cca.api.CmmnCodeQueryApi;
import egovframework.com.sym.ccm.cde.entity.CmmnDetailCode;
import egovframework.com.sym.ccm.cde.repository.EgovCmmnDetailCodeManageRepository;
import egovframework.com.sym.ccm.cde.service.CmmnDetailCodeVO;
import egovframework.com.sym.ccm.cde.service.EgovCmmnDetailCodeManageService;
import egovframework.com.sym.ccm.cde.util.EgovCmmnDetailCodeUtility;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("cdeEgovCmmnDetailCodeManageServiceImpl")
@RequiredArgsConstructor
public class EgovCmmnDetailCodeManageServiceImpl extends EgovAbstractServiceImpl implements EgovCmmnDetailCodeManageService {

    private final EgovCmmnDetailCodeManageRepository repository;
    private final CmmnCodeQueryApi cmmnCodeQueryApi;

    @Override
    public Page<CmmnDetailCodeVO> list(CmmnDetailCodeVO cmmnDetailCodeVO) {
        // 같은 코드ID 안에서는 코드 순서로 고정 (PK 순서)
        Sort sort = Sort.by("cmmnDetailCodeId.codeId", "cmmnDetailCodeId.code").ascending();
        Pageable pageable = PageRequest.of(cmmnDetailCodeVO.getFirstIndex(), cmmnDetailCodeVO.getRecordCountPerPage(), sort);

        List<String> codeIdsInUse = cmmnCodeQueryApi.findCodeIdsInUse();
        Specification<CmmnDetailCode> spec = (root, query, criteriaBuilder) -> null;
        if (!ObjectUtils.isEmpty(cmmnDetailCodeVO.getSearchKeyword()) && "1".equals(cmmnDetailCodeVO.getSearchCondition())) {
            spec = spec.and(EgovCmmnDetailCodeManageSpecification.codeIdContains(cmmnDetailCodeVO.getSearchKeyword(), codeIdsInUse));
            return withCodeIdNames(repository.findAll(spec, pageable).map(EgovCmmnDetailCodeUtility::entityToVO));
        } else if (!ObjectUtils.isEmpty(cmmnDetailCodeVO.getSearchKeyword()) && "2".equals(cmmnDetailCodeVO.getSearchCondition())) {
            spec = spec.and(EgovCmmnDetailCodeManageSpecification.codeContains(cmmnDetailCodeVO.getSearchKeyword(), codeIdsInUse));
            return withCodeIdNames(repository.findAll(spec, pageable).map(EgovCmmnDetailCodeUtility::entityToVO));
        } else if (!ObjectUtils.isEmpty(cmmnDetailCodeVO.getSearchKeyword()) && "3".equals(cmmnDetailCodeVO.getSearchCondition())) {
            spec = spec.and(EgovCmmnDetailCodeManageSpecification.codeNmContains(cmmnDetailCodeVO.getSearchKeyword(), codeIdsInUse));
            return withCodeIdNames(repository.findAll(spec, pageable).map(EgovCmmnDetailCodeUtility::entityToVO));
        } else {
            spec = spec.and(EgovCmmnDetailCodeManageSpecification.useAtContains(codeIdsInUse));
            return withCodeIdNames(repository.findAll(spec, pageable).map(EgovCmmnDetailCodeUtility::entityToVO));
        }
    }

    @Override
    public CmmnDetailCodeVO detail(CmmnDetailCodeVO cmmnDetailCodeVO) {
        String codeId = cmmnDetailCodeVO.getCodeId();
        String code = cmmnDetailCodeVO.getCode();
        return repository.findByCmmnDetailCodeId_CodeIdAndCmmnDetailCodeId_Code(codeId, code).map(this::toVO).orElse(null);
    }

    @Transactional
    @Override
    public CmmnDetailCodeVO insert(CmmnDetailCodeVO cmmnDetailCodeVO, Map<String, String> userInfo) {
        CmmnDetailCode cmmnDetailCode = EgovCmmnDetailCodeUtility.vOToEntity(cmmnDetailCodeVO);
        cmmnDetailCode.setFrstRegistPnttm(LocalDateTime.now());
        cmmnDetailCode.setFrstRegisterId(userInfo.get("uniqId"));
        cmmnDetailCode.setLastUpdtPnttm(LocalDateTime.now());
        cmmnDetailCode.setLastUpdusrId(userInfo.get("uniqId"));

        return EgovCmmnDetailCodeUtility.entityToVO(repository.save(cmmnDetailCode));
    }

    @Transactional
    @Override
    public CmmnDetailCodeVO update(CmmnDetailCodeVO cmmnDetailCodeVO, Map<String, String> userInfo) {
        String codeId = cmmnDetailCodeVO.getCodeId();
        String code = cmmnDetailCodeVO.getCode();
        CmmnDetailCode cmmnDetailCode = EgovCmmnDetailCodeUtility.vOToEntity(cmmnDetailCodeVO);
        return repository.findByCmmnDetailCodeId_CodeIdAndCmmnDetailCodeId_Code(codeId, code)
                .map(result -> {
                    result.setCodeNm(cmmnDetailCode.getCodeNm());
                    result.setCodeDc(cmmnDetailCode.getCodeDc());
                    result.setUseAt(cmmnDetailCode.getUseAt());
                    result.setLastUpdtPnttm(LocalDateTime.now());
                    result.setLastUpdusrId(userInfo.get("uniqId"));
                    return repository.save(result);
                })
                .map(this::toVO).orElse(null);
    }

    @Transactional
    @Override
    public CmmnDetailCodeVO delete(CmmnDetailCodeVO cmmnDetailCodeVO, Map<String, String> userInfo) {
        String codeId = cmmnDetailCodeVO.getCodeId();
        String code = cmmnDetailCodeVO.getCode();
        return repository.findByCmmnDetailCodeId_CodeIdAndCmmnDetailCodeId_Code(codeId, code)
                .map(result -> {
                    result.setUseAt("N");
                    result.setLastUpdtPnttm(LocalDateTime.now());
                    result.setLastUpdusrId(userInfo.get("uniqId"));
                    return repository.save(result);
                })
                .map(this::toVO).orElse(null);
    }

    private CmmnDetailCodeVO toVO(CmmnDetailCode cmmnDetailCode) {
        CmmnDetailCodeVO cmmnDetailCodeVO = EgovCmmnDetailCodeUtility.entityToVO(cmmnDetailCode);
        fillCodeIdNames(List.of(cmmnDetailCodeVO));
        return cmmnDetailCodeVO;
    }

    private Page<CmmnDetailCodeVO> withCodeIdNames(Page<CmmnDetailCodeVO> page) {
        fillCodeIdNames(page.getContent());
        return page;
    }

    /**
     * 코드ID명은 공통코드 모듈의 조회 API 로 채운다.
     */
    private void fillCodeIdNames(List<CmmnDetailCodeVO> cmmnDetailCodeVOs) {
        Map<String, String> codeIdNames = cmmnCodeQueryApi.findNames(
                cmmnDetailCodeVOs.stream().map(CmmnDetailCodeVO::getCodeId).collect(Collectors.toSet()));
        cmmnDetailCodeVOs.forEach(vo -> vo.setCodeIdNm(codeIdNames.get(vo.getCodeId())));
    }

    @Override
    public boolean exists(CmmnDetailCodeVO vo) {
        return repository.findByCmmnDetailCodeId_CodeIdAndCmmnDetailCodeId_Code(vo.getCodeId(), vo.getCode()).isPresent();
    }

}
