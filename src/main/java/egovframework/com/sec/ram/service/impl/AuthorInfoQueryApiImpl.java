package egovframework.com.sec.ram.service.impl;

import egovframework.com.sec.ram.api.AuthorInfoQueryApi;
import egovframework.com.sec.ram.api.AuthorSummary;
import egovframework.com.sec.ram.repository.EgovAuthorInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service("ramAuthorInfoQueryApi")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthorInfoQueryApiImpl implements AuthorInfoQueryApi {

    private final EgovAuthorInfoRepository repository;

    @Override
    public List<AuthorSummary> findAll() {
        return repository.findAll().stream()
                .map(author -> new AuthorSummary(author.getAuthorCode(), author.getAuthorNm(), author.getAuthorDc(),
                        author.getAuthorCreatDe()))
                .collect(Collectors.toList());
    }

}
