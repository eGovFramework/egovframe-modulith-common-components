package egovframework.com.uat.uia.service.impl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.uat.uia.api.*;
import egovframework.com.uat.uia.entity.QUserMaster;
import egovframework.com.uat.uia.entity.UserMaster;
import egovframework.com.uat.uia.repository.EgovUserMasterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserLookupApiImpl implements UserLookupApi {

    private final EgovUserMasterRepository userMasterRepository;
    private final JPAQueryFactory queryFactory;

    @Override
    public Optional<UserBasicInfo> findByUserId(String userId) {
        return userMasterRepository.findById(userId)
                .map(this::toUserBasicInfo);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, String> findUserNamesByEsntlIds(Collection<String> esntlIds) {
        Set<String> ids = esntlIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Map.of();
        }
        Map<String, String> userNames = new HashMap<>();
        for (UserMaster userMaster : userMasterRepository.findByEsntlIdIn(ids)) {
            if (userMaster.getUserNm() != null) {
                userNames.putIfAbsent(userMaster.getEsntlId(), userMaster.getUserNm());
            }
        }
        return userNames;
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> findEsntlIdsByUserNmContaining(String keyword) {
        return userMasterRepository.findByUserNmContaining(keyword).stream()
                .map(UserMaster::getEsntlId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> findEsntlIdsByUserNm(String userNm) {
        return userMasterRepository.findByUserNm(userNm).stream()
                .map(UserMaster::getEsntlId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserSummary> searchUsers(UserSearch search, Pageable pageable, UserSort sort) {
        QUserMaster user = QUserMaster.userMaster;

        BooleanBuilder where = new BooleanBuilder();
        if (!ObjectUtils.isEmpty(search.userIdKeyword())) {
            where.and(user.userId.contains(search.userIdKeyword()));
        }
        if (!ObjectUtils.isEmpty(search.userNmKeyword())) {
            where.and(user.userNm.contains(search.userNmKeyword()));
        }
        if (!ObjectUtils.isEmpty(search.groupId())) {
            where.and(user.groupId.eq(search.groupId()));
        }

        OrderSpecifier<String> order = sort == UserSort.USER_SE
                ? Expressions.stringTemplate(
                "(CASE WHEN {0} = 'GNR' THEN 'USR01' WHEN {0} = 'ENT' THEN 'USR02' ELSE 'USR03' END)",
                user.userSe).asc()
                : user.userId.asc();

        List<UserSummary> content = queryFactory.selectFrom(user)
                .where(where)
                .orderBy(order)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch()
                .stream()
                .map(u -> new UserSummary(u.getUserId(), u.getUserNm(), u.getUserSe(), u.getGroupId(), u.getEsntlId()))
                .collect(Collectors.toList());
        long total = Optional.ofNullable(queryFactory.select(user.count()).from(user).where(where).fetchOne()).orElse(0L);
        return new PageImpl<>(content, pageable, total);
    }

    private UserBasicInfo toUserBasicInfo(UserMaster userMaster) {
        return new UserBasicInfo(userMaster.getUserId(), userMaster.getUserNm(), userMaster.getEsntlId());
    }

}
