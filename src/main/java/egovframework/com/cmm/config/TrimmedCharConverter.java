package egovframework.com.cmm.config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.apache.commons.lang3.StringUtils;

/**
 * CHAR 컬럼 값의 앞뒤 공백을 제거한다.
 * HSQLDB 등은 CHAR(n) 값을 공백으로 채워 반환하므로(예: '2026-11-01          ', 'Y ') 기간·여부 컬럼에 사용한다.
 * 빈 값은 null 로 저장·조회한다.
 */
@Converter
public class TrimmedCharConverter implements AttributeConverter<String, String> {

    @Override
    public String convertToDatabaseColumn(String attribute) {
        return StringUtils.trimToNull(attribute);
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        return StringUtils.trimToNull(dbData);
    }

}
