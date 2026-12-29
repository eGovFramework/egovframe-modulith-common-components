package egovframework.com.cmm.config;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Table;
import jakarta.persistence.metamodel.EntityType;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class JpaTableNameTests {

    @Autowired
    EntityManagerFactory entityManagerFactory;

    @Test
    void selectsPreserveMappedTableNamesForCaseSensitiveDatabases() {
        SessionFactory factory = entityManagerFactory.unwrap(SessionFactory.class);
        for (EntityType<?> entity : factory.getMetamodel().getEntities()) {
            String table = entity.getJavaType().getAnnotation(Table.class).name();
            // HSQLDB는 식별자의 대소문자를 구분하지 않으므로 실행할 SQL의 표기도 확인한다.
            try (Session session = factory.withOptions().statementInspector(sql -> {
                assertThat(sql).as(entity.getName()).contains(table);
                return sql;
            }).openSession()) {
                session.createSelectionQuery("from " + entity.getName() + " where 1 = 0", entity.getJavaType())
                        .getResultList();
            }
        }
    }
}
