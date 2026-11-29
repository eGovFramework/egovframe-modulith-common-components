package egovframework.com.cop.bbs.service.impl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.Tuple;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Predicate;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.cop.bbs.api.*;
import egovframework.com.cop.bbs.entity.*;
import egovframework.com.cop.bbs.repository.EgovBbsMasterOptionRepository;
import egovframework.com.cop.bbs.repository.EgovBbsMasterRepository;
import egovframework.com.cop.bbs.repository.EgovTmplatInfoRepository;
import egovframework.com.cop.bbs.util.EgovBbsMasterUtility;
import egovframework.com.sym.api.CmmnDetailCodeItem;
import egovframework.com.sym.api.EgovCmmnDetailCodeLookupService;
import egovframework.com.uat.uia.api.UserLookupApi;
import org.apache.commons.lang3.RandomStringUtils;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.fdl.cmmn.exception.FdlException;
import org.egovframe.rte.fdl.idgnr.EgovIdGnrService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 게시판(마스터) API 구현. 일반 게시판, 블로그 게시판, 커뮤니티 게시판 관리가 함께 사용한다.
 */
@Service("bbsBbsMasterApi")
public class BbsMasterApiImpl extends EgovAbstractServiceImpl implements BbsMasterApi {

    private static final QBbsMaster BBS_MASTER = QBbsMaster.bbsMaster;
    private static final QBbsMasterOptn BBS_MASTER_OPTN = QBbsMasterOptn.bbsMasterOptn;
    private static final QTmplatInfo TMPLAT_INFO = QTmplatInfo.tmplatInfo;

    private final EgovBbsMasterRepository repository;
    private final EgovBbsMasterOptionRepository optionRepository;
    private final EgovTmplatInfoRepository tmplatInfoRepository;
    private final EgovIdGnrService idgenService;
    private final JPAQueryFactory queryFactory;
    private final EgovCmmnDetailCodeLookupService cmmnDetailCodeLookupService;
    private final UserLookupApi userLookupApi;

    public BbsMasterApiImpl(
            EgovBbsMasterRepository repository,
            EgovBbsMasterOptionRepository optionRepository,
            EgovTmplatInfoRepository tmplatInfoRepository,
            @Qualifier("egovBBSMstrIdGnrService") EgovIdGnrService idgenService,
            JPAQueryFactory queryFactory,
            EgovCmmnDetailCodeLookupService cmmnDetailCodeLookupService,
            UserLookupApi userLookupApi
    ) {
        this.repository = repository;
        this.optionRepository = optionRepository;
        this.tmplatInfoRepository = tmplatInfoRepository;
        this.idgenService = idgenService;
        this.queryFactory = queryFactory;
        this.cmmnDetailCodeLookupService = cmmnDetailCodeLookupService;
        this.userLookupApi = userLookupApi;
    }

    private static Predicate inScope(BbsMasterScope scope) {
        return switch (scope.type()) {
            case GENERAL -> BBS_MASTER.blogId.isNull().or(BBS_MASTER.blogId.eq(""))
                    .and(BBS_MASTER.cmmntyId.isNull().or(BBS_MASTER.cmmntyId.eq("")));
            case BLOG -> BBS_MASTER.blogId.eq(scope.id());
            case COMMUNITY -> BBS_MASTER.cmmntyId.eq(scope.id());
            case ALL -> new BooleanBuilder();
        };
    }

    private static BbsMasterOptnVO option(BbsMasterCommand command, String bbsId, String uniqId) {
        BbsMasterOptnVO bbsMasterOptnVO = new BbsMasterOptnVO();
        bbsMasterOptnVO.setBbsId(bbsId);
        if ("2".equals(command.bbsOption())) {
            bbsMasterOptnVO.setAnswerAt("Y");
            bbsMasterOptnVO.setStsfdgAt("N");
        } else if ("3".equals(command.bbsOption())) {
            bbsMasterOptnVO.setAnswerAt("N");
            bbsMasterOptnVO.setStsfdgAt("Y");
        } else {
            bbsMasterOptnVO.setAnswerAt("N");
            bbsMasterOptnVO.setStsfdgAt("N");
        }
        bbsMasterOptnVO.setFrstRegistPnttm(LocalDateTime.now());
        bbsMasterOptnVO.setFrstRegisterId(uniqId);
        bbsMasterOptnVO.setLastUpdtPnttm(LocalDateTime.now());
        bbsMasterOptnVO.setLastUpdusrId(uniqId);
        return bbsMasterOptnVO;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BbsMasterDTO> list(BbsMasterScope scope, String searchCondition, String searchKeyword, Pageable pageable) {
        BooleanBuilder where = new BooleanBuilder(inScope(scope));
        if ("1".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            where.and(BBS_MASTER.bbsNm.contains(searchKeyword));
        } else if ("2".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            where.and(BBS_MASTER.bbsIntrcn.contains(searchKeyword));
        }
        // 일반·전체 게시판은 게시판 등록순, 블로그·커뮤니티 게시판은 옵션 등록순
        OrderSpecifier<LocalDateTime> order = scope.type() == BbsMasterScope.Type.GENERAL
                || scope.type() == BbsMasterScope.Type.ALL
                ? BBS_MASTER.frstRegistPnttm.desc()
                : BBS_MASTER_OPTN.frstRegistPnttm.desc();

        List<Tuple> results = select()
                .where(where)
                .orderBy(order)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        long total = Optional.ofNullable(
                queryFactory
                        .select(BBS_MASTER.count())
                        .from(BBS_MASTER)
                        .leftJoin(BBS_MASTER_OPTN)
                        .on(BBS_MASTER.bbsId.eq(BBS_MASTER_OPTN.bbsId))
                        .where(where)
                        .fetchOne()
        ).orElse(0L);

        return new PageImpl<>(toDTOs(results), pageable, total);
    }

    @Override
    @Transactional(readOnly = true)
    public BbsMasterDTO detail(BbsMasterScope scope, String bbsId) {
        BooleanBuilder where = new BooleanBuilder(BBS_MASTER.bbsId.eq(bbsId));
        if (scope.type() == BbsMasterScope.Type.BLOG) {
            where.and(BBS_MASTER.blogId.eq(scope.id()));
        } else if (scope.type() == BbsMasterScope.Type.COMMUNITY) {
            where.and(BBS_MASTER.cmmntyId.eq(scope.id()));
        }
        Tuple tuple = select().where(where).fetchOne();
        return tuple == null ? null : toDTOs(List.of(tuple)).get(0);
    }

    @Override
    @Transactional
    public String insert(BbsMasterCommand command, String uniqId) {
        try {
            String bbsId = idgenService.getNextStringId() + RandomStringUtils.randomAlphabetic(10);

            if (!"1".equals(command.bbsOption())) {
                optionRepository.save(EgovBbsMasterUtility.bbsMasterOptnVOEntity(option(command, bbsId, uniqId)));
            }

            LocalDateTime now = LocalDateTime.now();
            BbsMaster bbsMaster = new BbsMaster();
            bbsMaster.setBbsId(bbsId);
            bbsMaster.setBbsNm(command.bbsNm());
            bbsMaster.setBbsIntrcn(command.bbsIntrcn());
            bbsMaster.setBbsTyCode(command.bbsTyCode());
            bbsMaster.setReplyPosblAt(command.replyPosblAt());
            bbsMaster.setFileAtchPosblAt(command.fileAtchPosblAt());
            bbsMaster.setAtchPosblFileNumber(command.atchPosblFileNumber());
            bbsMaster.setAtchPosblFileSize(command.atchPosblFileSize());
            bbsMaster.setUseAt(command.useAt());
            bbsMaster.setTmplatId(command.tmplatId());
            bbsMaster.setCmmntyId(command.cmmntyId());
            bbsMaster.setBlogId(command.blogId());
            bbsMaster.setBlogAt(command.blogAt());
            bbsMaster.setFrstRegistPnttm(now);
            bbsMaster.setFrstRegisterId(uniqId);
            bbsMaster.setLastUpdtPnttm(now);
            bbsMaster.setLastUpdusrId(uniqId);
            return repository.save(bbsMaster).getBbsId();
        } catch (FdlException ex) {
            leaveaTrace("fail.common.insert");
            return null;
        }
    }

    @Override
    @Transactional
    public boolean update(BbsMasterCommand command, String uniqId) {
        if (ObjectUtils.isEmpty(uniqId)) {
            throw new IllegalStateException("인증 정보가 없습니다.");
        }

        if (!"1".equals(command.bbsOption())) {
            BbsMasterOptnVO bbsMasterOptnVO = option(command, command.bbsId(), uniqId);
            optionRepository.findById(bbsMasterOptnVO.getBbsId())
                    .map(result -> {
                        result.setAnswerAt(bbsMasterOptnVO.getAnswerAt());
                        result.setStsfdgAt(bbsMasterOptnVO.getStsfdgAt());
                        result.setLastUpdtPnttm(LocalDateTime.now());
                        result.setLastUpdusrId(uniqId);
                        return optionRepository.save(result);
                    })
                    .orElseGet(() -> optionRepository.save(EgovBbsMasterUtility.bbsMasterOptnVOEntity(bbsMasterOptnVO)));
        }

        return repository.findById(command.bbsId())
                .map(result -> {
                    // 소유자만 수정 가능
                    if (!Objects.equals(uniqId, result.getFrstRegisterId())) {
                        throw new IllegalStateException("권한이 없습니다.");
                    }
                    result.setBbsNm(command.bbsNm());
                    result.setBbsIntrcn(command.bbsIntrcn());
                    result.setBbsTyCode(command.bbsTyCode());
                    result.setReplyPosblAt(command.replyPosblAt());
                    result.setFileAtchPosblAt(command.fileAtchPosblAt());
                    result.setAtchPosblFileNumber(command.atchPosblFileNumber());
                    result.setUseAt(command.useAt());
                    result.setLastUpdtPnttm(LocalDateTime.now());
                    result.setLastUpdusrId(uniqId);
                    return repository.save(result);
                })
                .isPresent();
    }

    @Override
    @Transactional(readOnly = true)
    public BbsMasterOptnVO findOption(String bbsId) {
        return optionRepository.findById(bbsId).map(option -> {
            BbsMasterOptnVO bbsMasterOptnVO = new BbsMasterOptnVO();
            bbsMasterOptnVO.setBbsId(option.getBbsId());
            bbsMasterOptnVO.setAnswerAt(option.getAnswerAt());
            bbsMasterOptnVO.setStsfdgAt(option.getStsfdgAt());
            bbsMasterOptnVO.setFrstRegistPnttm(option.getFrstRegistPnttm());
            bbsMasterOptnVO.setFrstRegisterId(option.getFrstRegisterId());
            bbsMasterOptnVO.setLastUpdtPnttm(option.getLastUpdtPnttm());
            bbsMasterOptnVO.setLastUpdusrId(option.getLastUpdusrId());
            return bbsMasterOptnVO;
        }).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isInUse(String bbsId) {
        return repository.findById(bbsId).map(bm -> "Y".equals(bm.getUseAt())).orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, String> findNames(Collection<String> bbsIds) {
        Set<String> ids = bbsIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Map.of();
        }
        Map<String, String> names = new HashMap<>();
        for (BbsMaster bbsMaster : repository.findAllById(ids)) {
            names.put(bbsMaster.getBbsId(), bbsMaster.getBbsNm());
        }
        return names;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, String> findTemplateNames(Collection<String> tmplatIds) {
        Set<String> ids = tmplatIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Map.of();
        }
        Map<String, String> names = new HashMap<>();
        for (TmplatInfo tmplatInfo : tmplatInfoRepository.findAllById(ids)) {
            names.put(tmplatInfo.getTmplatId(), tmplatInfo.getTmplatNm());
        }
        return names;
    }

    private JPAQuery<Tuple> select() {
        return queryFactory
                .select(BBS_MASTER, BBS_MASTER_OPTN, TMPLAT_INFO)
                .from(BBS_MASTER)
                .leftJoin(BBS_MASTER_OPTN)
                .on(BBS_MASTER.bbsId.eq(BBS_MASTER_OPTN.bbsId))
                .leftJoin(TMPLAT_INFO)
                .on(BBS_MASTER.tmplatId.eq(TMPLAT_INFO.tmplatId));
    }

    private List<BbsMasterDTO> toDTOs(List<Tuple> tuples) {
        if (tuples.isEmpty()) {
            return List.of();
        }
        Map<String, String> bbsTyCodeNames = cmmnDetailCodeLookupService.list("COM101").stream()
                .collect(Collectors.toMap(CmmnDetailCodeItem::code, CmmnDetailCodeItem::codeNm));
        // 등록자명은 로그인 모듈의 사용자 조회 API 로 가져온다.
        Map<String, String> userNames = userLookupApi.findUserNamesByEsntlIds(tuples.stream()
                .map(tuple -> Objects.requireNonNull(tuple.get(BBS_MASTER)).getFrstRegisterId())
                .collect(Collectors.toSet()));

        return tuples.stream().map(tuple -> {
            BbsMaster bm = Objects.requireNonNull(tuple.get(BBS_MASTER));
            BbsMasterOptn bmop = tuple.get(BBS_MASTER_OPTN);
            TmplatInfo tmplat = tuple.get(TMPLAT_INFO);

            String answerAt = bmop != null && bmop.getAnswerAt() != null ? bmop.getAnswerAt() : "";
            String stsfdgAt = bmop != null && bmop.getStsfdgAt() != null ? bmop.getStsfdgAt() : "";
            String tmplatNm = tmplat != null && tmplat.getTmplatNm() != null ? tmplat.getTmplatNm() : "";
            String userNm = userNames.getOrDefault(bm.getFrstRegisterId(), "");
            String codeNm = bbsTyCodeNames.getOrDefault(bm.getBbsTyCode(), "");

            return new BbsMasterDTO(
                    bm.getBbsId(),
                    bm.getBbsNm(),
                    bm.getBbsIntrcn(),
                    bm.getBbsTyCode(),
                    bm.getReplyPosblAt(),
                    bm.getFileAtchPosblAt(),
                    bm.getAtchPosblFileNumber(),
                    bm.getAtchPosblFileSize(),
                    bm.getUseAt(),
                    bm.getTmplatId(),
                    bm.getCmmntyId(),
                    bm.getFrstRegisterId(),
                    bm.getFrstRegistPnttm().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                    bm.getLastUpdusrId(),
                    bm.getLastUpdtPnttm() != null
                            ? bm.getLastUpdtPnttm().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                            : "",
                    bm.getBlogId(),
                    bm.getBlogAt(),
                    answerAt,
                    stsfdgAt,
                    tmplatNm,
                    userNm,
                    codeNm
            );
        }).collect(Collectors.toList());
    }

}
