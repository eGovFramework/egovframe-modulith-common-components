package egovframework.com.uss.olp.qtm.service.impl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.uat.uia.api.UserLookupApi;
import egovframework.com.uss.olp.qtm.entity.QQustnrTmplat;
import egovframework.com.uss.olp.qtm.entity.QustnrTmplat;
import egovframework.com.uss.olp.qtm.event.QustnrTmplatDeletingEvent;
import egovframework.com.uss.olp.qtm.repository.EgovQustnrTmplatRepository;
import egovframework.com.uss.olp.qtm.service.EgovQustnrTmplatService;
import egovframework.com.uss.olp.qtm.service.QustnrTmplatDTO;
import egovframework.com.uss.olp.qtm.service.QustnrTmplatVO;
import egovframework.com.uss.olp.qtm.util.EgovQustnrTmplatUtility;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.fdl.cmmn.exception.FdlException;
import org.egovframe.rte.fdl.idgnr.EgovIdGnrService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service("qtmEgovQustnrTmplatService")
public class EgovQustnrTmplatServiceImpl extends EgovAbstractServiceImpl implements EgovQustnrTmplatService {

    // 업로드된 이미지의 매직바이트를 검증하여 위장된 파일(HTML/스크립트) 저장을 방지
    private static final byte[] JPEG_MAGIC = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG_MAGIC = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
    private static final byte[] GIF_MAGIC = {0x47, 0x49, 0x46, 0x38};
    private final EgovQustnrTmplatRepository repository;
    private final EgovIdGnrService idgenService;
    private final JPAQueryFactory queryFactory;
    private final ApplicationEventPublisher eventPublisher;
    private final UserLookupApi userLookupApi;

    public EgovQustnrTmplatServiceImpl(
            EgovQustnrTmplatRepository repository,
            @Qualifier("egovQustnrTmplatManageIdGnrService") EgovIdGnrService idgenService,
            JPAQueryFactory queryFactory,
            ApplicationEventPublisher eventPublisher,
            UserLookupApi userLookupApi) {
        this.repository = repository;
        this.idgenService = idgenService;
        this.queryFactory = queryFactory;
        this.eventPublisher = eventPublisher;
        this.userLookupApi = userLookupApi;
    }

    /**
     * 상세 조회는 로그인 사용자 누구나 가능하다. 수정·삭제는 등록자만 가능(@OwnerCheck, assertOwner).
     */
    private static void assertAuthenticated(Map<String, String> userInfo) {
        if (userInfo == null || ObjectUtils.isEmpty(userInfo.get("uniqId"))) {
            throw new IllegalStateException("인증 정보가 없습니다.");
        }
    }

    @Override
    public Page<QustnrTmplatDTO> list(QustnrTmplatVO qustnrTmplatVO) {
        Pageable pageable = PageRequest.of(qustnrTmplatVO.getFirstIndex(), qustnrTmplatVO.getRecordCountPerPage());
        String searchCondition = qustnrTmplatVO.getSearchCondition();
        String searchKeyword = qustnrTmplatVO.getSearchKeyword();

        QQustnrTmplat qustnrTmplat = QQustnrTmplat.qustnrTmplat;

        BooleanBuilder where = new BooleanBuilder();
        if ("1".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            where.and(qustnrTmplat.qustnrTmplatDc.contains(searchKeyword));
        } else if ("2".equals(searchCondition) && searchKeyword != null && !searchKeyword.isEmpty()) {
            where.and(qustnrTmplat.qustnrTmplatTy.contains(searchKeyword));
        }

        List<QustnrTmplat> results = queryFactory
                .selectFrom(qustnrTmplat)
                .where(where)
                .orderBy(qustnrTmplat.frstRegistPnttm.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        long total = Optional.ofNullable(
                queryFactory
                        .select(qustnrTmplat.count())
                        .from(qustnrTmplat)
                        .where(where)
                        .fetchOne()
        ).orElse(0L);

        return new PageImpl<>(toDTOs(results), pageable, total);
    }

    @Override
    public QustnrTmplatDTO detail(QustnrTmplatVO qustnrTmplatVO, Map<String, String> userInfo) {
        QustnrTmplat template = repository.findById(qustnrTmplatVO.getQustnrTmplatId()).orElse(null);
        if (template == null) {
            return null;
        }
        assertAuthenticated(userInfo);

        return toDTOs(List.of(template)).get(0);
    }

    private List<QustnrTmplatDTO> toDTOs(List<QustnrTmplat> templates) {
        // 등록자명은 로그인 모듈의 사용자 조회 API 로 가져온다.
        Map<String, String> userNames = userLookupApi.findUserNamesByEsntlIds(templates.stream()
                .map(QustnrTmplat::getFrstRegisterId)
                .collect(Collectors.toSet()));

        return templates.stream().map(qtm -> new QustnrTmplatDTO(
                qtm.getQustnrTmplatId(),
                qtm.getQustnrTmplatTy(),
                qtm.getQustnrTmplatDc(),
                qtm.getQustnrTmplatPathNm(),
                qtm.getFrstRegistPnttm().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                qtm.getFrstRegisterId(),
                qtm.getLastUpdtPnttm().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                qtm.getLastUpdusrId(),
                qtm.getQustnrTmplatImageInfo(),
                userNames.getOrDefault(qtm.getFrstRegisterId(), "")
        )).collect(Collectors.toList());
    }

    @Transactional
    @Override
    public QustnrTmplatVO insert(QustnrTmplatVO qustnrTmplatVO, Map<String, String> userInfo) {
        try {
            String qustnrTmplatId = idgenService.getNextStringId();
            qustnrTmplatVO.setQustnrTmplatId(qustnrTmplatId);

            QustnrTmplat qustnrTmplat = EgovQustnrTmplatUtility.qustnrTmplatVOToEntity(qustnrTmplatVO);
            qustnrTmplat.setQustnrTmplatImageInfo(validateAndGetImageBytes(qustnrTmplatVO.getQustnrTmplatImageInfo()));
            qustnrTmplat.setFrstRegistPnttm(LocalDateTime.now());
            qustnrTmplat.setFrstRegisterId(userInfo.get("uniqId"));
            qustnrTmplat.setLastUpdtPnttm(LocalDateTime.now());
            qustnrTmplat.setLastUpdusrId(userInfo.get("uniqId"));
            return EgovQustnrTmplatUtility.qustnrTmplatEntityToVO(repository.save(qustnrTmplat));
        } catch (FdlException | IOException ex) {
            leaveaTrace("fail.common.insert");
            return null;
        }
    }

    @Transactional
    @Override
    public QustnrTmplatVO update(QustnrTmplatVO qustnrTmplatVO, Map<String, String> userInfo) {
        String qustnrTmplatId = qustnrTmplatVO.getQustnrTmplatId();
        return repository.findById(qustnrTmplatId)
                .map(item -> {
                    assertOwner(item.getFrstRegisterId(), userInfo);
                    try {
                        return updateItem(item, qustnrTmplatVO, userInfo.get("uniqId"));
                    } catch (IOException e) {
                        return null;
                    }
                })
                .map(EgovQustnrTmplatUtility::qustnrTmplatEntityToVO)
                .orElse(null);
    }

    @Transactional
    @Override
    public boolean delete(QustnrTmplatVO qustnrTmplatVO, Map<String, String> userInfo) {
        String qustnrTmplatId = qustnrTmplatVO.getQustnrTmplatId();
        return repository.findById(qustnrTmplatId)
                .map(result -> {
                    assertOwner(result.getFrstRegisterId(), userInfo);
                    // 하위 데이터(설문지 > 문항·응답자 > 항목·응답결과)는 각 소유 모듈이 동기 리스너로 먼저 삭제
                    eventPublisher.publishEvent(new QustnrTmplatDeletingEvent(qustnrTmplatId));
                    repository.deleteById(qustnrTmplatId);
                    return true;
                })
                .orElse(false);
    }

    @Override
    public byte[] getImage(String qustnrTmplatId, Map<String, String> userInfo) {
        // 템플릿 이미지는 목록/설문지 선택 화면에서 공유 조회되므로 소유권 대신 로그인 여부만 확인한다.
        String uniqId = userInfo != null ? userInfo.get("uniqId") : null;
        if (ObjectUtils.isEmpty(uniqId)) {
            throw new IllegalStateException("인증 정보가 없습니다.");
        }
        return repository.findById(qustnrTmplatId)
                .map(QustnrTmplat::getQustnrTmplatImageInfo)
                .orElseThrow(() -> new IllegalStateException("템플릿을 찾을 수 없습니다."));
    }

    private QustnrTmplat updateItem(QustnrTmplat qustnrTmplat, QustnrTmplatVO qustnrTmplatVO, String uniqId) throws IOException {
        if (!"update".equals(qustnrTmplatVO.getQustnrTmplatImageState())) {
            qustnrTmplat.setQustnrTmplatImageInfo(validateAndGetImageBytes(qustnrTmplatVO.getQustnrTmplatImageInfo()));
        }
        qustnrTmplat.setQustnrTmplatTy(qustnrTmplatVO.getQustnrTmplatTy());
        qustnrTmplat.setQustnrTmplatDc(qustnrTmplatVO.getQustnrTmplatDc());
        qustnrTmplat.setQustnrTmplatPathNm(qustnrTmplatVO.getQustnrTmplatPathNm());
        qustnrTmplat.setLastUpdtPnttm(LocalDateTime.now());
        qustnrTmplat.setLastUpdusrId(uniqId);
        return qustnrTmplat;
    }

    private byte[] validateAndGetImageBytes(org.springframework.web.multipart.MultipartFile file) throws IOException {
        byte[] bytes = file.getBytes();
        if (!isValidImageContent(bytes)) {
            throw new IOException("업로드된 파일이 유효한 이미지(JPEG/PNG/GIF) 형식이 아닙니다.");
        }
        return bytes;
    }

    private boolean isValidImageContent(byte[] bytes) {
        return startsWith(bytes, JPEG_MAGIC) || startsWith(bytes, PNG_MAGIC) || startsWith(bytes, GIF_MAGIC);
    }

    private boolean startsWith(byte[] data, byte[] prefix) {
        if (data == null || data.length < prefix.length) {
            return false;
        }
        for (int i = 0; i < prefix.length; i++) {
            if (data[i] != prefix[i]) {
                return false;
            }
        }
        return true;
    }

    private void assertOwner(String frstRegisterId, Map<String, String> userInfo) {
        String uniqId = userInfo != null ? userInfo.get("uniqId") : null;
        if (ObjectUtils.isEmpty(uniqId)) {
            throw new IllegalStateException("인증 정보가 없습니다.");
        }
        if (!Objects.equals(uniqId, frstRegisterId)) {
            throw new IllegalStateException("권한이 없습니다.");
        }
    }

}
