package egovframework.com.cmm.pagination;

import org.thymeleaf.context.IExpressionContext;
import org.thymeleaf.dialect.AbstractDialect;
import org.thymeleaf.dialect.IExpressionObjectDialect;
import org.thymeleaf.expression.IExpressionObjectFactory;

import java.util.Collections;
import java.util.Set;

/**
 * EgovSearch 전용 구버전 pagination dialect. {@link EgovPaginationDialect}(egovKrdsPaginationRenderer 기반)와
 * 같은 클래스명("EgovPaginationDialect")을 썼으나 표현 객체 이름(egovPaginationFormat)이 달라 병합 시
 * 이름을 바꿔 별도 dialect로 유지하고, {@link EgovPortalWebCommon}의 templateEngine에 두 dialect를 함께 등록한다.
 */
public class EgovLegacyPaginationDialect extends AbstractDialect implements IExpressionObjectDialect {

    public EgovLegacyPaginationDialect() {
        super("EgovLegacyPaginationDialect");
    }

    @Override
    public IExpressionObjectFactory getExpressionObjectFactory() {
        return new IExpressionObjectFactory() {
            @Override
            public Set<String> getAllExpressionObjectNames() {
                return Collections.singleton("egovPaginationFormat");
            }

            @Override
            public Object buildObject(IExpressionContext context, String expressionObjectName) {
                return new EgovPaginationFormat();
            }

            @Override
            public boolean isCacheable(String expressionObjectName) {
                return true;
            }
        };
    }

}
