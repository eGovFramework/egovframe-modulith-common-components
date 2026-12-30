package egovframework.com.cop.brd.service.impl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.NumberTemplate;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.cop.bbs.api.BbsMasterApi;
import egovframework.com.cop.brd.entity.*;
import egovframework.com.cop.brd.repository.EgovBoardRepository;
import egovframework.com.cop.brd.repository.EgovCommentRepository;
import egovframework.com.cop.brd.service.*;
import egovframework.com.cop.brd.util.EgovBoardContentSanitizer;
import egovframework.com.cop.brd.util.EgovBoardUtility;
import egovframework.com.cop.brd.util.EgovFileUtility;
import egovframework.com.cop.event.BoardEvent;
import egovframework.com.cop.event.BoardEventType;
import egovframework.com.uat.uia.api.UserLookupApi;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.fdl.cmmn.exception.FdlException;
import org.egovframe.rte.fdl.idgnr.EgovIdGnrService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service("brdEgovBoardService")
@Slf4j
public class EgovBoardServiceImpl extends EgovAbstractServiceImpl implements EgovBoardService {


    private final EgovBoardRepository repository;
    private final EgovCommentRepository egovCommentRepository;
    private final EgovFileUtility egovFileUtility;
    private final EgovFileService egovFileService;
    @Qualifier("egovBoardIdGnrService")
    private final EgovIdGnrService boardIdGnrService;
    private final ApplicationEventPublisher eventPublisher;
    private final JPAQueryFactory queryFactory;
    private final BbsMasterApi bbsMasterApi;
    private final UserLookupApi userLookupApi;
    private final jakarta.persistence.EntityManager entityManager;

    @Value("${opensearch.synclog.enabled}")
    private boolean syncLogEnabled;

    public EgovBoardServiceImpl(
            EgovBoardRepository repository,
            EgovCommentRepository egovCommentRepository,
            EgovFileUtility egovFileUtility,
            EgovFileService egovFileService,
            @Qualifier("egovBoardIdGnrService") EgovIdGnrService boardIdGnrService,
            ApplicationEventPublisher eventPublisher,
            JPAQueryFactory queryFactory,
            BbsMasterApi bbsMasterApi,
            UserLookupApi userLookupApi,
            jakarta.persistence.EntityManager entityManager
    ) {
        this.repository = repository;
        this.egovCommentRepository = egovCommentRepository;
        this.egovFileUtility = egovFileUtility;
        this.egovFileService = egovFileService;
        this.boardIdGnrService = boardIdGnrService;
        this.eventPublisher = eventPublisher;
        this.queryFactory = queryFactory;
        this.bbsMasterApi = bbsMasterApi;
        this.userLookupApi = userLookupApi;
        this.entityManager = entityManager;
    }

    @Override
    public List<BoardDTO> noticeList(BbsVO bbsVO) {

        QBbs bbs = QBbs.bbs;

        List<Bbs> results = boardListQuery(bbsVO, "notice").fetch();

        Map<String, String> writerNames = writerNames(results);
        Map<String, String> bbsNames = bbsNames(results);

        List<BoardDTO> content = results.stream().map(b -> {

            String userNm = writerNames.getOrDefault(b.getFrstRegisterId(), b.getNtcrNm());
            String bbsNm = Objects.requireNonNullElse(bbsNames.get(b.getBbsId().getBbsId()), "");

            return new BoardDTO(
                    Objects.requireNonNull(b).getBbsId().getNttId(),
                    b.getBbsId().getBbsId(),
                    b.getNttNo(),
                    b.getNttSj(),
                    b.getNttCn(),
                    b.getFrstRegisterId(),
                    userNm,
                    b.getFrstRegistPnttm().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                    b.getRdcnt(),
                    b.getParntscttNo(),
                    b.getAnswerAt(),
                    b.getAnswerLc(),
                    b.getSortOrdr(),
                    b.getUseAt(),
                    b.getAtchFileId(),
                    b.getNtceBgnde(),
                    b.getNtceEndde(),
                    b.getNtcrId(),
                    b.getNtcrNm(),
                    b.getSjBoldAt(),
                    b.getNoticeAt(),
                    b.getSecretAt(),
                    0,
                    bbsNm
            );
        }).collect(Collectors.toList());
        return content;
    }

    @Override
    public Map<String, Object> list(BbsVO bbsVO) {
        Pageable pageable = PageRequest.of(bbsVO.getPageIndex() > 0 ? bbsVO.getFirstIndex() : 0, bbsVO.getPageUnit());
        String searchCondition = bbsVO.getSearchCondition();
        String searchKeyword = bbsVO.getSearchKeyword();

        QBbs bbs = QBbs.bbs;

        BooleanBuilder where = new BooleanBuilder();
        if ("1".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            where.and(bbs.nttSj.contains(searchKeyword));
        } else if ("2".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            where.and(bbs.nttCn.contains(searchKeyword));
        } else if ("3".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            where.and(writerNameCondition(searchKeyword));
        }
        where.and(bbs.useAt.eq("Y")).and(bbs.noticeAt.isNull());

        JPAQuery<Bbs> query = boardListQuery(bbsVO, "list");

        List<Bbs> results = query.offset(pageable.getOffset()).limit(pageable.getPageSize()).fetch();

        long total = Optional.ofNullable(
                queryFactory
                        .select(bbs.count()).
                        from(bbs)
                        .where(bbs.bbsId.bbsId.eq(bbsVO.getBbsId())
                                .and(bbs.useAt.eq("Y")).and(bbs.noticeAt.isNull())
                                .and(where))
                        .fetchOne()
        ).orElse(0L);

        Map<String, String> writerNames = writerNames(results);
        Map<String, String> bbsNames = bbsNames(results);

        List<BoardDTO> content = results.stream().map(b -> {

            String userNm = writerNames.getOrDefault(b.getFrstRegisterId(), b.getNtcrNm());
            String bbsNm = Objects.requireNonNullElse(bbsNames.get(b.getBbsId().getBbsId()), "");

            return new BoardDTO(
                    Objects.requireNonNull(b).getBbsId().getNttId(),
                    b.getBbsId().getBbsId(),
                    b.getNttNo(),
                    b.getNttSj(),
                    b.getNttCn(),
                    b.getFrstRegisterId(),
                    userNm,
                    b.getFrstRegistPnttm().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                    b.getRdcnt(),
                    b.getParntscttNo(),
                    b.getAnswerAt(),
                    b.getAnswerLc(),
                    b.getSortOrdr(),
                    b.getUseAt(),
                    b.getAtchFileId(),
                    b.getNtceBgnde(),
                    b.getNtceEndde(),
                    b.getNtcrId(),
                    b.getNtcrNm(),
                    b.getSjBoldAt(),
                    b.getNoticeAt(),
                    b.getSecretAt(),
                    0,
                    bbsNm
            );
        }).collect(Collectors.toList());

        Page<BoardDTO> list = new PageImpl<>(content, pageable, total);

        Map<String, Object> response = new HashMap<>();
        response.put("content", list.getContent());
        response.put("number", list.getNumber());
        response.put("size", list.getSize());
        response.put("totalElements", list.getTotalElements());
        response.put("totalPages", list.getTotalPages());

        return response;
    }

    @Transactional
    @Override
    public BoardDTO detail(BbsVO bbsVO, Map<String, String> userInfo) {

        QBbs bbs = QBbs.bbs;

        NumberTemplate<Integer> incrementedRdcnt = Expressions.numberTemplate(Integer.class,
                "COALESCE({0}, 0) + 1",
                bbs.rdcnt);

        LocalDateTime date = LocalDateTime.now().withNano(0);

        // 조회수 증가를 한 문으로 실행해 동시 요청이 같은 값을 읽은 뒤
        // 갱신하는 interleaving 을 막는다.
        queryFactory.update(bbs)
                .set(bbs.rdcnt, incrementedRdcnt)
                .set(bbs.lastUpdusrId, userInfo.get("uniqId"))
                .set(bbs.lastUpdtPnttm, date)
                .where(bbs.bbsId.bbsId.eq(bbsVO.getBbsId()).and(bbs.bbsId.nttId.eq(bbsVO.getNttId())))
                .execute();

        // JPQL/QueryDSL UPDATE 는 영속성 컨텍스트를 우회하므로, 같은 트랜잭션에서
        // 이어서 조회할 때 캐시된 구버전 엔티티가 아니라 갱신된 값을 읽도록 비운다.
        entityManager.clear();

        bbsVO.setRdcnt(Optional.ofNullable(
                queryFactory
                        .select(bbs.rdcnt)
                        .from(bbs)
                        .where(bbs.bbsId.bbsId.eq(bbsVO.getBbsId())
                                .and(bbs.bbsId.nttId.eq(bbsVO.getNttId()))).fetchOne()
        ).orElse(1));
        bbsVO.setLastUpdusrId(userInfo.get("uniqId"));

        return selectboardDetail(bbsVO);
    }

    @Transactional
    @Override
    public BbsVO insert(BbsVO bbsVO, List<MultipartFile> files, Map<String, String> userInfo) throws IOException, FdlException {

        bbsVO.setNttCn(EgovBoardContentSanitizer.sanitize(bbsVO.getNttCn()));

        String attachFileId = null;
        if (!files.isEmpty()) {
            List<FileVO> filsVOList = egovFileUtility.parseFile(files);
            attachFileId = egovFileService.insertFiles(filsVOList);
        }

        bbsVO.setAtchFileId(attachFileId);
        bbsVO.setFrstRegisterId(userInfo.get("uniqId"));
        bbsVO.setLastUpdusrId(userInfo.get("uniqId"));
        bbsVO.setUseAt("Y");

        /* 답글 처리 */
        if ("Y".equals(bbsVO.getAnswerAt())) {
            bbsVO.setParntscttNo(Math.toIntExact(bbsVO.getNttId()));
            BoardDTO boardDTO = selectboardDetail(bbsVO);

            if (boardDTO == null) {
                throw new IllegalStateException("답글 대상 원글을 찾을 수 없습니다.");
            }

            long nttId = boardIdGnrService.getNextLongId();
            bbsVO.setNttNo(boardDTO.getNttNo() + 1);
            bbsVO.setAnswerLc(boardDTO.getAnswerLc() + 1);
            bbsVO.setRdcnt(0);
            bbsVO.setNttId(nttId);
            bbsVO.setSortOrdr(boardDTO.getSortOrdr());
        } else {
            bbsVO.setParntscttNo(0);
            bbsVO.setAnswerLc(0);
            bbsVO.setNttNo(1);
            bbsVO.setAnswerAt("N");
            bbsVO.setNttId(boardIdGnrService.getNextLongId());
            bbsVO.setSortOrdr(Math.toIntExact(bbsVO.getNttId()));
        }

        /* 익명글 처리 */
        if (!ObjectUtils.isEmpty(bbsVO.getAnonymousAt())) {
            bbsVO.setNtcrId("annoymous");
            bbsVO.setNtcrNm("익명");
            bbsVO.setFrstRegisterId("annoymous");
        } else {
            bbsVO.setNtcrId(userInfo.get("uniqId"));
            bbsVO.setNtcrNm(userInfo.get("userName"));
        }

        bbsVO = EgovBoardUtility.bbsEntityToVO(repository.save(EgovBoardUtility.bbsVOToEntity(bbsVO)));

        syncLogProcess(bbsVO);

        return bbsVO;
    }

    @Transactional
    @Override
    public BbsVO update(BbsVO bbsVO, List<MultipartFile> files, Map<String, String> userInfo) throws IOException, FdlException {

        assertUpdateAuthorized(bbsVO, userInfo);

        if (!files.isEmpty()) {
            List<FileVO> filsVOList = egovFileUtility.parseFile(files);
            for (int i = 0; i < filsVOList.size(); i++) {
                filsVOList.get(i).setAtchFileId(bbsVO.getAtchFileId());
            }
            egovFileService.insertFiles(filsVOList);
        }

//            BoardDTO dto = repository.selectBbsDetail(bbsVO.getBbsId(), bbsVO.getNttId());
        BoardDTO dto = selectboardDetail(bbsVO);
        if (dto == null) {
            throw new IllegalStateException("수정 대상 글을 찾을 수 없습니다.");
        }
        dto.setNoticeAt(bbsVO.getNoticeAt());
        dto.setSecretAt(bbsVO.getSecretAt());
        dto.setSjBoldAt(bbsVO.getSjBoldAt());
        dto.setNttCn(EgovBoardContentSanitizer.sanitize(bbsVO.getNttCn()));
        dto.setNttSj(bbsVO.getNttSj());
        dto.setNtceBgnde(bbsVO.getNtceBgnde());
        dto.setNtceEndde(bbsVO.getNtceEndde());
        if (StringUtils.isNotBlank(bbsVO.getAtchFileId())) {
            dto.setAtchFileId(bbsVO.getAtchFileId());
        }
        BeanUtils.copyProperties(dto, bbsVO);

        bbsVO.setLastUpdtPnttm(String.valueOf(LocalDateTime.now()));
        bbsVO.setLastUpdusrId(userInfo.get("uniqId"));

        repository.save(EgovBoardUtility.bbsVOToEntity(bbsVO));

        bbsVO = EgovBoardUtility.bbsEntityToVO(repository.save(EgovBoardUtility.bbsVOToEntity(bbsVO)));

        syncLogProcess(bbsVO);
        return bbsVO;
    }

    @Transactional
    @Override
    public BbsVO delete(BbsVO bbsVO, Map<String, String> userInfo) {
        BbsId bbsId = new BbsId();
        bbsId.setBbsId(bbsVO.getBbsId());
        bbsId.setNttId(bbsVO.getNttId());

        Bbs bbs = repository.findById(bbsId).orElseThrow(() ->
                new IllegalStateException("삭제 대상 글을 찾을 수 없습니다."));
        if (!"Y".equals(bbs.getUseAt())) {
            throw new IllegalStateException("삭제 대상 글을 찾을 수 없습니다.");
        }

        assertDeleteAuthorized(bbs, userInfo);

        // 클라이언트 입력 대신 DB 기준으로 분기에 필요한 필드를 채운다.
        bbsVO.setNoticeAt(bbs.getNoticeAt());
        bbsVO.setSortOrdr(bbs.getSortOrdr());
        bbsVO.setAnswerAt(bbs.getAnswerAt());

        // 메인(최상위)게시글인 경우
        if ("N".equals(bbsVO.getNoticeAt())) {
            List<Bbs> bbsList = repository.findAllByBbsIdAndSortOrdr(bbsId, (long) bbsVO.getSortOrdr());
            List<Comment> commentList = egovCommentRepository.findAllByCommentId_BbsIdAndCommentId_NttId(bbsVO.getBbsId(), bbsVO.getNttId());
            if (bbsList != null) {
                for (int i = 0; i < bbsList.size(); i++) {
                    bbsList.get(i).setUseAt("N");
                    repository.save(bbsList.get(i));
                }
            }

            if (commentList != null) {
                for (Comment comment : commentList) {
                    comment.setUseAt("N");
                    egovCommentRepository.save(comment);
                }
            }
        } else {  // 답글인 경우
            List<Comment> commentList = egovCommentRepository.findAllByCommentId_BbsIdAndCommentId_NttId(bbsId.getBbsId(), bbsId.getNttId());
            bbs.setUseAt("N");
            for (Comment comment : commentList) {
                comment.setUseAt("N");
                egovCommentRepository.save(comment);
            }
            repository.save(bbs);
            parntsItem(bbs.getBbsId().getBbsId(), bbs.getBbsId().getNttId());
        }

        syncLogProcess(bbsVO);

        return bbsVO;
    }

    private void assertDeleteAuthorized(Bbs bbs, Map<String, String> userInfo) {
        assertAuthorActionAuthorized(bbs, userInfo, BoardAuthorAction.DELETE);
    }

    @Override
    public void assertUpdateAuthorized(BbsVO bbsVO, Map<String, String> userInfo) {
        BbsId bbsId = new BbsId();
        bbsId.setBbsId(bbsVO.getBbsId());
        bbsId.setNttId(bbsVO.getNttId());

        Bbs bbs = repository.findById(bbsId).orElseThrow(() ->
                new IllegalStateException("수정 대상 글을 찾을 수 없습니다."));
        if (!"Y".equals(bbs.getUseAt())) {
            throw new IllegalStateException("수정 대상 글을 찾을 수 없습니다.");
        }

        assertAuthorActionAuthorized(bbs, userInfo, BoardAuthorAction.UPDATE);
    }

    /**
     * 작성자와 동일한지 검사. 메시지만 삭제/수정에 따라 다름.
     */
    private void assertAuthorActionAuthorized(Bbs bbs, Map<String, String> userInfo, BoardAuthorAction action) {
        String uniqId = userInfo != null ? userInfo.get("uniqId") : null;
        if (ObjectUtils.isEmpty(uniqId)) {
            throw new IllegalStateException("인증 정보가 없습니다.");
        }

        String authorId = bbs.getFrstRegisterId();
        if (ObjectUtils.isEmpty(authorId)) {
            throw new IllegalStateException(action.getForbiddenMessage());
        }

        // 익명 게시글은 작성자 식별자가 고정 문자열이라 본인 확인 불가
        if ("annoymous".equals(authorId)) {
            throw new IllegalStateException(action.getAnonymousNotAllowedMessage());
        }

        if (!Objects.equals(uniqId, authorId)) {
            throw new IllegalStateException(action.getForbiddenMessage());
        }
    }

    // 스택 기반 반복 처리로 재귀 깊이·순환 참조 차단
    private void parntsItem(String bbsId, long nttId) {
        Deque<String> stack = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();

        stack.push(bbsId + ":" + nttId);
        visited.add(bbsId + ":" + nttId);

        while (!stack.isEmpty()) {
            String[] current = stack.pop().split(":", 2);
            String curBbsId = current[0];
            long curNttId = Long.parseLong(current[1]);

            List<Bbs> rList = repository.findAllByParntscttNo((int) curNttId);
            List<Comment> commentList = egovCommentRepository.findAllByCommentId_BbsIdAndCommentId_NttId(curBbsId, curNttId);

            if (rList.isEmpty()) {
                log.debug("더 이상 답글 없음");
            } else {
                for (Bbs child : rList) {
                    child.setUseAt("N");
                    repository.save(child);

                    String childBbsId = child.getBbsId().getBbsId();
                    long childNttId = child.getBbsId().getNttId();
                    String childKey = childBbsId + ":" + childNttId;

                    // 순환 참조(자기 자신을 상위/하위로 다시 참조) 감지 시 스킵하여 무한루프 방지
                    if (visited.add(childKey)) {
                        stack.push(childKey);
                    } else {
                        log.warn("순환 참조가 감지되어 처리를 건너뜁니다. bbsId={}, nttId={}", childBbsId, childNttId);
                    }
                }
            }

            for (Comment comment : commentList) {
                comment.setUseAt("N");
                egovCommentRepository.save(comment);
            }
        }
    }

    private void syncLogProcess(BbsVO bbsVO) {
        if (syncLogEnabled) {
            try {
                BoardEvent event = BoardEvent.builder()
                        .eventType(BoardEventType.CREATE)
                        .nttId(bbsVO.getNttId())
                        .bbsId(bbsVO.getBbsId())
                        .nttSj(bbsVO.getNttSj())
                        .nttCn(bbsVO.getNttCn())
                        .eventDateTime(LocalDateTime.now())
                        .build();

                // 검색엔진 연계 대기 로그는 search 모듈이 같은 트랜잭션에서 기록하고, 커밋 후 비동기로 색인한다.
                eventPublisher.publishEvent(event);
            } catch (Exception e) {
                log.warn("Failed to process syncLog or publish board event: {}", e.getMessage());
            }
        }
    }

    /**
     * 작성자명 검색. 작성자명은 로그인 모듈이 소유하므로 이름이 일치하는 사용자의 고유ID 를 받아 조건으로 사용한다.
     */
    private Predicate writerNameCondition(String searchKeyword) {
        QBbs bbs = QBbs.bbs;
        List<String> esntlIds = userLookupApi.findEsntlIdsByUserNm(searchKeyword);
        // 일치하는 사용자가 없으면 결과가 없도록 항상 거짓인 조건(게시글ID 는 NULL 일 수 없음)
        return esntlIds.isEmpty() ? bbs.bbsId.nttId.isNull() : bbs.frstRegisterId.in(esntlIds);
    }

    /**
     * 작성자명은 로그인 모듈의 사용자 조회 API 로 가져온다.
     */
    private Map<String, String> writerNames(List<Bbs> posts) {
        return userLookupApi.findUserNamesByEsntlIds(posts.stream().map(Bbs::getFrstRegisterId).collect(Collectors.toSet()));
    }

    /**
     * 게시판명은 게시판관리 모듈의 API 로 가져온다.
     */
    private Map<String, String> bbsNames(List<Bbs> posts) {
        return bbsMasterApi.findNames(posts.stream().map(b -> b.getBbsId().getBbsId()).collect(Collectors.toSet()));
    }

    private JPAQuery<Bbs> boardListQuery(BbsVO bbsVO, String listNm) {

        String searchCondition = bbsVO.getSearchCondition();
        String searchKeyword = bbsVO.getSearchKeyword();

        QBbs bbs = QBbs.bbs;

        BooleanBuilder where = new BooleanBuilder();
        if ("1".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            where.and(bbs.nttSj.contains(searchKeyword));
        } else if ("2".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            where.and(bbs.nttCn.contains(searchKeyword));
        } else if ("3".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            where.and(writerNameCondition(searchKeyword));
        }

        if (listNm.equals("notice")) {
            where.and(bbs.useAt.eq("Y")).and(bbs.noticeAt.eq("Y"));
        } else {
            where.and(bbs.useAt.eq("Y")).and(bbs.noticeAt.isNull());
        }

        return queryFactory
                .selectFrom(bbs)
                .where(bbs.bbsId.bbsId.eq(bbsVO.getBbsId())
                        .and(where))
                .orderBy(bbs.sortOrdr.desc(), bbs.parntscttNo.asc(), bbs.answerLc.asc(), bbs.nttNo.asc(), bbs.frstRegistPnttm.desc());
    }

    private BoardDTO selectboardDetail(BbsVO bbsVO) {

        QBbs bbs = QBbs.bbs;

        Bbs b = queryFactory
                .selectFrom(bbs)
                .where(bbs.bbsId.bbsId.eq(bbsVO.getBbsId())
                        .and(bbs.bbsId.nttId.eq(bbsVO.getNttId()))
                        .and(bbs.useAt.eq("Y")))
                .fetchOne();

        if (b == null) return null;

        Map<String, String> writerNames = writerNames(List.of(b));
        Map<String, String> bbsNames = bbsNames(List.of(b));

        String userNm = writerNames.getOrDefault(b.getFrstRegisterId(), b.getNtcrNm());
        String bbsNm = Objects.requireNonNullElse(bbsNames.get(b.getBbsId().getBbsId()), "");

        return new BoardDTO(
                Objects.requireNonNull(b).getBbsId().getNttId(),
                b.getBbsId().getBbsId(),
                b.getNttNo(),
                b.getNttSj(),
                b.getNttCn(),
                b.getFrstRegisterId(),
                userNm,
                b.getFrstRegistPnttm().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                b.getRdcnt(),
                b.getParntscttNo(),
                b.getAnswerAt(),
                b.getAnswerLc(),
                b.getSortOrdr(),
                b.getUseAt(),
                b.getAtchFileId(),
                b.getNtceBgnde(),
                b.getNtceEndde(),
                b.getNtcrId(),
                b.getNtcrNm(),
                b.getSjBoldAt(),
                b.getNoticeAt(),
                b.getSecretAt(),
                0,
                bbsNm
        );
    }

    private enum BoardAuthorAction {
        DELETE("삭제 권한이 없습니다.", "익명 게시글은 이 경로에서 삭제할 수 없습니다."),
        UPDATE("수정 권한이 없습니다.", "익명 게시글은 이 경로에서 수정할 수 없습니다.");

        private final String forbiddenMessage;
        private final String anonymousNotAllowedMessage;

        BoardAuthorAction(String forbiddenMessage, String anonymousNotAllowedMessage) {
            this.forbiddenMessage = forbiddenMessage;
            this.anonymousNotAllowedMessage = anonymousNotAllowedMessage;
        }

        String getForbiddenMessage() {
            return forbiddenMessage;
        }

        String getAnonymousNotAllowedMessage() {
            return anonymousNotAllowedMessage;
        }
    }

}
