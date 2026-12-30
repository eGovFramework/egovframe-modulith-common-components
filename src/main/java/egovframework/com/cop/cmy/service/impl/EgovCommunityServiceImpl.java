package egovframework.com.cop.cmy.service.impl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.cop.bbs.api.BbsMasterApi;
import egovframework.com.cop.cmy.entity.Cmmnty;
import egovframework.com.cop.cmy.entity.QCmmnty;
import egovframework.com.cop.cmy.repository.EgovCommunityRepository;
import egovframework.com.cop.cmy.repository.EgovCommunityUserRepository;
import egovframework.com.cop.cmy.service.CommunityDTO;
import egovframework.com.cop.cmy.service.CommunityUserVO;
import egovframework.com.cop.cmy.service.CommunityVO;
import egovframework.com.cop.cmy.service.EgovCommunityService;
import egovframework.com.cop.cmy.util.EgovCommunityUtility;
import egovframework.com.uat.uia.api.UserLookupApi;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.fdl.cmmn.exception.FdlException;
import org.egovframe.rte.fdl.idgnr.EgovIdGnrService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service("cmyEgovCommunityServiceImpl")
public class EgovCommunityServiceImpl extends EgovAbstractServiceImpl implements EgovCommunityService {

    private final EgovCommunityRepository repository;
    private final EgovCommunityUserRepository userRepository;
    private final EgovIdGnrService idgenService;
    private final JPAQueryFactory queryFactory;
    private final BbsMasterApi bbsMasterApi;
    private final UserLookupApi userLookupApi;

    public EgovCommunityServiceImpl(
            EgovCommunityRepository repository,
            EgovCommunityUserRepository userRepository,
            @Qualifier("egovCmmntyIdGnrService") EgovIdGnrService idgenService,
            JPAQueryFactory queryFactory,
            BbsMasterApi bbsMasterApi,
            UserLookupApi userLookupApi
    ) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.idgenService = idgenService;
        this.queryFactory = queryFactory;
        this.bbsMasterApi = bbsMasterApi;
        this.userLookupApi = userLookupApi;
    }

    private static CommunityDTO toDTO(Cmmnty item, String userNm, String tmplatNm) {
        return new CommunityDTO(
                item.getCmmntyId(),
                item.getCmmntyNm(),
                item.getCmmntyIntrcn(),
                item.getUseAt(),
                item.getRegistSeCode(),
                item.getTmplatId(),
                item.getFrstRegistPnttm().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                item.getFrstRegisterId(),
                item.getLastUpdtPnttm() != null
                        ? item.getLastUpdtPnttm().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                        : "",
                item.getLastUpdusrId(),
                userNm,
                tmplatNm
        );
    }

    @Override
    public Page<CommunityDTO> list(CommunityVO communityVO) {
        Pageable pageable = PageRequest.of(communityVO.getFirstIndex(), communityVO.getRecordCountPerPage());
        String searchCondition = communityVO.getSearchCondition();
        String searchKeyword = communityVO.getSearchKeyword();

        QCmmnty cmmnty = QCmmnty.cmmnty;

        BooleanBuilder where = new BooleanBuilder();
        if ("1".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            where.and(cmmnty.cmmntyNm.contains(searchKeyword));
        }

        List<Cmmnty> results = queryFactory
                .selectFrom(cmmnty)
                .where(where)
                .orderBy(cmmnty.frstRegistPnttm.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        long total = Optional.ofNullable(
                queryFactory
                        .select(cmmnty.count())
                        .from(cmmnty)
                        .where(where)
                        .fetchOne()
        ).orElse(0L);

        // 등록자명은 로그인 모듈의 사용자 조회 API 로 가져온다.
        Map<String, String> userNames = userLookupApi.findUserNamesByEsntlIds(
                results.stream().map(Cmmnty::getFrstRegisterId).collect(Collectors.toSet()));
        // 템플릿명은 게시판관리 모듈의 템플릿 조회 API 로 가져온다.
        Map<String, String> templateNames = bbsMasterApi.findTemplateNames(
                results.stream().map(Cmmnty::getTmplatId).collect(Collectors.toSet()));
        List<CommunityDTO> content = results.stream()
                .map(item -> toDTO(item, userNames.getOrDefault(item.getFrstRegisterId(), ""),
                        Objects.requireNonNullElse(templateNames.get(item.getTmplatId()), "")))
                .collect(Collectors.toList());
        return new PageImpl<>(content, pageable, total);
    }

    @Override
    public CommunityDTO detail(CommunityVO communityVO, Map<String, String> userInfo) {
        // 목록과 같이 로그인 사용자는 모두 조회한다. 수정·삭제는 등록자만 가능하다(@OwnerCheck).
        String uniqId = userInfo != null ? userInfo.get("uniqId") : null;
        if (ObjectUtils.isEmpty(uniqId)) {
            return null;
        }

        QCmmnty cmmnty = QCmmnty.cmmnty;
        Cmmnty item = queryFactory
                .selectFrom(cmmnty)
                .where(cmmnty.cmmntyId.eq(communityVO.getCmmntyId()))
                .fetchOne();

        if (item == null) {
            return null;
        }

        // 조회 API 는 빈 결과로 Map.of() 를 반환하므로 null 키로 조회하지 않는다.
        String frstRegisterId = item.getFrstRegisterId();
        String userNm = frstRegisterId == null ? "" : userLookupApi.findUserNamesByEsntlIds(List.of(frstRegisterId))
                .getOrDefault(frstRegisterId, "");
        // 템플릿은 게시판관리 모듈이 소유하므로 템플릿명을 조회 API 로 가져온다.
        String tmplatId = item.getTmplatId();
        String tmplatNm = tmplatId == null ? "" : Objects.requireNonNullElse(
                bbsMasterApi.findTemplateNames(List.of(tmplatId)).get(tmplatId), "");
        return toDTO(item, userNm, tmplatNm);
    }

    @Transactional
    @Override
    public CommunityVO insert(CommunityVO communityVO, Map<String, String> userInfo) {
        try {
            String cmmntyId = idgenService.getNextStringId();

            communityVO.setCmmntyId(cmmntyId);
            communityVO.setRegistSeCode("REGC02");
            communityVO.setFrstRegistPnttm(LocalDateTime.now());
            communityVO.setFrstRegisterId(userInfo.get("uniqId"));
            communityVO.setLastUpdtPnttm(LocalDateTime.now());
            communityVO.setLastUpdusrId(userInfo.get("uniqId"));
            Cmmnty cmmnty = repository.save(EgovCommunityUtility.communityVOToEntity(communityVO));

            CommunityUserVO communityUserVO = getCommunityUserVO(cmmntyId, userInfo.get("uniqId"));
            userRepository.save(EgovCommunityUtility.communityUsereVOToEntity(communityUserVO));

            return EgovCommunityUtility.cmmntyEntityToVO(cmmnty);
        } catch (FdlException ex) {
            leaveaTrace("fail.common.insert");
            return null;
        }
    }

    @Transactional
    @Override
    public CommunityVO update(CommunityVO communityVO, Map<String, String> userInfo) {
        Cmmnty result = repository.findById(communityVO.getCmmntyId())
                .orElseThrow(() -> new IllegalStateException("수정 대상 커뮤니티를 찾을 수 없습니다."));

        assertUpdateAuthorized(result, userInfo);

        result.setCmmntyNm(communityVO.getCmmntyNm());
        result.setCmmntyIntrcn(communityVO.getCmmntyIntrcn());
        result.setLastUpdtPnttm(LocalDateTime.now());
        result.setLastUpdusrId(userInfo.get("uniqId"));
        return EgovCommunityUtility.cmmntyEntityToVO(repository.save(result));
    }

    /**
     * 커뮤니티 등록자와 동일한지 검사한다.
     */
    private void assertUpdateAuthorized(Cmmnty cmmnty, Map<String, String> userInfo) {
        String uniqId = userInfo != null ? userInfo.get("uniqId") : null;
        if (ObjectUtils.isEmpty(uniqId)) {
            throw new IllegalStateException("인증 정보가 없습니다.");
        }

        String authorId = cmmnty.getFrstRegisterId();
        if (ObjectUtils.isEmpty(authorId) || !Objects.equals(uniqId, authorId)) {
            throw new IllegalStateException("수정 권한이 없습니다.");
        }
    }

    private CommunityUserVO getCommunityUserVO(String cmmntyId, String uniqId) {
        CommunityUserVO communityUserVO = new CommunityUserVO();
        communityUserVO.setCmmntyId(cmmntyId);
        communityUserVO.setEmplyrId(uniqId);
        communityUserVO.setMngrAt("Y");
        communityUserVO.setMberSttus("P");
        communityUserVO.setSbscrbDe(LocalDateTime.now());
        communityUserVO.setUseAt("Y");
        communityUserVO.setFrstRegistPnttm(LocalDateTime.now());
        communityUserVO.setFrstRegisterId(uniqId);
        communityUserVO.setLastUpdtPnttm(LocalDateTime.now());
        communityUserVO.setLastUpdusrId(uniqId);
        return communityUserVO;
    }

}
