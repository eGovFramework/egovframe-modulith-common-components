package egovframework.com.cop.bls.service.impl;

import egovframework.com.cop.bls.api.BlogNameApi;
import egovframework.com.cop.bls.repository.EgovBlogRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BlogNameApiImpl implements BlogNameApi {

    private final EgovBlogRepository repository;

    @Override
    @Transactional(readOnly = true)
    public Optional<String> findNameInUse(String blogId) {
        if (StringUtils.isBlank(blogId)) {
            return Optional.empty();
        }
        return repository.findById(blogId)
                .filter(e -> "Y".equals(StringUtils.trim(e.getUseAt())))
                .map(e -> StringUtils.trimToEmpty(e.getBlogNm()));
    }

}
