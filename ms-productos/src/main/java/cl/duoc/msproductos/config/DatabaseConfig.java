package cl.duoc.msproductos.config;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.flyway.autoconfigure.FlywayConnectionDetails;
import org.springframework.boot.jdbc.autoconfigure.JdbcConnectionDetails;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DatabaseConfig {

    @Bean
    public static BeanPostProcessor databaseRedirectPostProcessor() {
        return new BeanPostProcessor() {
            @Override
            public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
                // Redirige la conexión de JPA / HikariCP
                if (bean instanceof JdbcConnectionDetails details) {
                    return new JdbcConnectionDetails() {
                        @Override
                        public String getUsername() { return details.getUsername(); }
                        @Override
                        public String getPassword() { return details.getPassword(); }
                        @Override
                        public String getJdbcUrl() {
                            String url = details.getJdbcUrl();
                            return url.substring(0, url.lastIndexOf("/") + 1) + "db_productos";
                        }
                    };
                }
                // Redirige la conexión de Flyway
                if (bean instanceof FlywayConnectionDetails details) {
                    return new FlywayConnectionDetails() {
                        @Override
                        public String getUsername() { return details.getUsername(); }
                        @Override
                        public String getPassword() { return details.getPassword(); }
                        @Override
                        public String getJdbcUrl() {
                            String url = details.getJdbcUrl();
                            return url.substring(0, url.lastIndexOf("/") + 1) + "db_productos";
                        }
                        @Override
                        public String getDriverClassName() {
                            return details.getDriverClassName();
                        }
                    };
                }
                return bean;
            }
        };
    }
}