package br.com.literalura;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.util.Arrays;
import javax.sql.DataSource;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@org.springframework.context.annotation.Import(br.com.literalura.security.LegacyRegressionSecurity.class)
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:literalura_isolation",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.kafka.bootstrap-servers=127.0.0.1:1",
    "spring.kafka.listener.auto-startup=false"
})
@ActiveProfiles("test")
class IntegrationIsolationTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private Environment environment;

    @Test
    void shouldActivateOnlyTestProfile() {
        String[] profiles = environment.getActiveProfiles();

        assertTrue(
            Arrays.asList(profiles).contains("test")
        );

        assertEquals(1, profiles.length);
    }

    @Test
    void shouldUseInMemoryH2Database() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();

            assertEquals(
                "H2",
                metadata.getDatabaseProductName()
            );

            assertTrue(
                metadata.getURL().startsWith(
                    "jdbc:h2:mem:literalura_isolation"
                )
            );
        }
    }

    @Test
    void shouldNeverUseOperationalPostgres() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            String url = connection.getMetaData().getURL();

            assertFalse(
                url.toLowerCase().contains("postgresql")
            );

            assertTrue(
                url.startsWith("jdbc:h2:mem:")
            );
        }
    }

    @Test
    void shouldUseH2JdbcDriver() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            String driver = connection.getMetaData().getDriverName();

            assertTrue(
                driver.toLowerCase().contains("h2")
            );
        }
    }

    @Test
    void shouldConfigureDedicatedTestSchemaLifecycle() {
        assertEquals(
            "create-drop",
            environment.getProperty(
                "spring.jpa.hibernate.ddl-auto"
            )
        );
    }

    @Test
    void shouldConfigureKafkaWithoutOperationalBroker() {
        assertEquals(
            "127.0.0.1:1",
            environment.getProperty(
                "spring.kafka.bootstrap-servers"
            )
        );

        assertFalse(
            environment.getProperty(
                "spring.kafka.listener.auto-startup",
                Boolean.class,
                true
            )
        );
    }
}