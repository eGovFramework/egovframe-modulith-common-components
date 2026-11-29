package egovframework.com.sym.ccm.cde.service.impl;

import egovframework.com.sym.ccm.cde.entity.CmmnDetailCode;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.experimental.UtilityClass;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.ObjectUtils;

import java.util.Collection;

@UtilityClass
public class EgovCmmnDetailCodeManageSpecification {

    public static Specification<CmmnDetailCode> codeIdContains(String searchKeyword, Collection<String> codeIdsInUse) {
        return (Root<CmmnDetailCode> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
            if (ObjectUtils.isEmpty(searchKeyword)) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.and(
                    criteriaBuilder.like(root.get("cmmnDetailCodeId").get("codeId"), "%" + searchKeyword + "%"),
                    codeIdIn(root, criteriaBuilder, codeIdsInUse)
            );
        };
    }

    public static Specification<CmmnDetailCode> codeContains(String searchKeyword, Collection<String> codeIdsInUse) {
        return (Root<CmmnDetailCode> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
            if (ObjectUtils.isEmpty(searchKeyword)) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.and(
                    criteriaBuilder.like(root.get("cmmnDetailCodeId").get("code"), "%" + searchKeyword + "%"),
                    codeIdIn(root, criteriaBuilder, codeIdsInUse)
            );
        };
    }

    public static Specification<CmmnDetailCode> codeNmContains(String searchKeyword, Collection<String> codeIdsInUse) {
        return (Root<CmmnDetailCode> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
            if (ObjectUtils.isEmpty(searchKeyword)) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.and(
                    criteriaBuilder.like(root.get("codeNm"), "%" + searchKeyword + "%"),
                    codeIdIn(root, criteriaBuilder, codeIdsInUse)
            );
        };
    }

    /**
     * 사용중인 공통코드의 상세코드만 조회. 공통코드는 공통코드 모듈이 소유하므로 사용중인 코드ID 목록을 받아 조건으로 사용한다.
     */
    public static Specification<CmmnDetailCode> useAtContains(Collection<String> codeIdsInUse) {
        return (Root<CmmnDetailCode> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) ->
                codeIdIn(root, criteriaBuilder, codeIdsInUse);
    }

    private static Predicate codeIdIn(Root<CmmnDetailCode> root, CriteriaBuilder criteriaBuilder, Collection<String> codeIds) {
        if (codeIds.isEmpty()) {
            return criteriaBuilder.disjunction();
        }
        return root.get("cmmnDetailCodeId").get("codeId").in(codeIds);
    }

}
