package egovframework.com.cop.cmy.service.impl;

import egovframework.com.cop.cmy.api.CommunityNameApi;
import egovframework.com.cop.cmy.repository.EgovCommunityRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CommunityNameApiImpl implements CommunityNameApi {

    private final EgovCommunityRepository repository;

    @Override
    @Transactional(readOnly = true)
    public Optional<String> findNameInUse(String cmmntyId) {
        if (StringUtils.isBlank(cmmntyId)) {
            return Optional.empty();
        }
        return repository.findById(cmmntyId)
                .filter(e -> "Y".equals(StringUtils.trim(e.getUseAt())))
                .map(e -> StringUtils.trimToEmpty(e.getCmmntyNm()));
    }

}
