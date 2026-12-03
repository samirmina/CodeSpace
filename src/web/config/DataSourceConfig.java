package web.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

import services.Config;

@Configuration
@EnableTransactionManagement
public class DataSourceConfig {

    @Value("${db.sslmode:require}")
    private String sslMode;

    @Bean
    public DataSource dataSource() {
        HikariConfig config = new HikariConfig();
        String url = Config.getDbUrl();
        if (url != null && !url.contains("sslmode")) {
            String separator = url.contains("?") ? "&" : "?";
            url = url + separator + "sslmode=" + sslMode;
        }
        config.setJdbcUrl(url);
        config.setUsername(Config.getDbUser());
        config.setPassword(Config.getDbPassword());
        config.setDriverClassName("org.postgresql.Driver");
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(5000);
        config.setIdleTimeout(300000);
        config.setMaxLifetime(1800000);
        config.setValidationTimeout(5000);
        config.setLeakDetectionThreshold(60000);
        // Wrap so DAOs using dataSource.getConnection() participate in @Transactional boundaries
        return new TransactionAwareDataSourceProxy(new HikariDataSource(config));
    }

    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        DataSource unwrapped = dataSource instanceof TransactionAwareDataSourceProxy proxy
            ? proxy.getTargetDataSource()
            : dataSource;
        return new DataSourceTransactionManager(unwrapped);
    }
}
