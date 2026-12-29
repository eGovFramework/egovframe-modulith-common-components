package egovframework.com.sym.ccm.cca.service.impl;

import egovframework.com.sym.ccm.cca.entity.CmmnCode;
import egovframework.com.sym.ccm.cca.reposiroty.EgovCmmnCodeManageRepository;
import egovframework.com.sym.ccm.cca.service.CmmnCodeVO;
import egovframework.com.sym.ccm.cca.service.EgovCmmnCodeManageService;
import egovframework.com.sym.ccm.cca.util.EgovCmmnCodeUtility;
import egovframework.com.sym.ccm.ccc.api.CmmnClCodeQueryApi;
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

@Service("ccaEgovCmmnCodeManageServiceImpl")
@RequiredArgsConstructor
public class EgovCmmnCodeManageServiceImpl extends EgovAbstractServiceImpl implements EgovCmmnCodeManageService {

    private final EgovCmmnCodeManageRepository repository;
    private final CmmnClCodeQueryApi cmmnClCodeQueryApi;

    @Override
    public Page<CmmnCodeVO> list(CmmnCodeVO cmmnCodeVO) {
        Sort sort = Sort.by("codeId").ascending();
        Pageable pageable = PageRequest.of(cmmnCodeVO.getFirstIndex(), cmmnCodeVO.getRecordCountPerPage(), sort);

        Specification<CmmnCode> spec = (root, query, criteriaBuilder) -> null;
        if (!ObjectUtils.isEmpty(cmmnCodeVO.getSearchKeyword()) && "1".equals(cmmnCodeVO.getSearchCondition())) {
            spec = spec.and(EgovCmmnCodeManageSpecification.codeIdContains(cmmnCodeVO.getSearchKeyword()));
            return withClCodeNames(repository.findAll(spec, pageable).map(EgovCmmnCodeUtility::cmmnCodeAllEntityToVO));
        } else if (!ObjectUtils.isEmpty(cmmnCodeVO.getSearchKeyword()) && "2".equals(cmmnCodeVO.getSearchCondition())) {
            spec = spec.and(EgovCmmnCodeManageSpecification.codeIdNmContains(cmmnCodeVO.getSearchKeyword()));
            return withClCodeNames(repository.findAll(spec, pageable).map(EgovCmmnCodeUtility::cmmnCodeAllEntityToVO));
        } else {
            return withClCodeNames(repository.findAll(pageable).map(EgovCmmnCodeUtility::cmmnCodeAllEntityToVO));
        }
    }

    @Override
    public CmmnCodeVO detail(CmmnCodeVO cmmnCodeVO) {
        String codeId = cmmnCodeVO.getCodeId();
        return repository.findById(codeId)
                .map(EgovCmmnCodeUtility::cmmnCodeAllEntityToVO)
                .map(vo -> {
                    fillClCodeNames(List.of(vo));
                    return vo;
                })
                .orElse(null);
    }

    @Transactional
    @Override
    public CmmnCodeVO insert(CmmnCodeVO cmmnCodeVO, Map<String, String> userInfo) {
        CmmnCode cmmnCode = EgovCmmnCodeUtility.cmmnCodeVOToEntity(cmmnCodeVO);
        cmmnCode.setFrstRegistPnttm(LocalDateTime.now());
        cmmnCode.setFrstRegisterId(userInfo.get("uniqId"));
        cmmnCode.setLastUpdtPnttm(LocalDateTime.now());
        cmmnCode.setLastUpdusrId(userInfo.get("uniqId"));
        return EgovCmmnCodeUtility.cmmnCodeEntityToVO(repository.save(cmmnCode));
    }

    @Transactional
    @Override
    public CmmnCodeVO update(CmmnCodeVO cmmnCodeVO, Map<String, String> userInfo) {
        CmmnCode cmmnCode = EgovCmmnCodeUtility.cmmnCodeVOToEntity(cmmnCodeVO);
        return repository.findById(cmmnCode.getCodeId())
                .map(result -> {
                    result.setCodeIdNm(cmmnCode.getCodeIdNm());
                    result.setCodeIdDc(cmmnCode.getCodeIdDc());
                    result.setUseAt(cmmnCode.getUseAt());
                    result.setLastUpdtPnttm(LocalDateTime.now());
                    result.setLastUpdusrId(userInfo.get("uniqId"));
                    return repository.save(result);
                })
                .map(EgovCmmnCodeUtility::cmmnCodeEntityToVO).orElse(null);
    }

    @Transactional
    @Override
    public CmmnCodeVO delete(CmmnCodeVO cmmnCodeVO, Map<String, String> userInfo) {
        CmmnCode cmmnCode = EgovCmmnCodeUtility.cmmnCodeVOToEntity(cmmnCodeVO);
        return repository.findById(cmmnCode.getCodeId())
                .map(result -> {
                    result.setUseAt("N");
                    result.setLastUpdtPnttm(LocalDateTime.now());
                    result.setLastUpdusrId(userInfo.get("uniqId"));
                    return repository.save(result);
                })
                .map(EgovCmmnCodeUtility::cmmnCodeEntityToVO).orElse(null);
    }

    /**
     * 분류코드명은 공통분류코드 모듈의 조회 API 로 채운다.
     */
    private Page<CmmnCodeVO> withClCodeNames(Page<CmmnCodeVO> page) {
        fillClCodeNames(page.getContent());
        return page;
    }

    private void fillClCodeNames(List<CmmnCodeVO> cmmnCodeVOs) {
        Map<String, String> clCodeNames = cmmnClCodeQueryApi.findNames(
                cmmnCodeVOs.stream().map(CmmnCodeVO::getClCode).collect(Collectors.toSet()));
        cmmnCodeVOs.forEach(vo -> vo.setClCodeNm(clCodeNames.get(vo.getClCode())));
    }

    @Override
    public boolean exists(CmmnCodeVO vo) {
        return repository.existsById(vo.getCodeId());
    }

}
