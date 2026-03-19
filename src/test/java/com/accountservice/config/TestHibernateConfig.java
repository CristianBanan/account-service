package com.accountservice.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * Test Hibernate configuration for H2 database.
 */
@TestConfiguration
@Profile("test")
public class TestHibernateConfig {

    @Bean
    public LocalContainerEntityManagerFactoryBean testEntityManagerFactory(DataSource testDataSource) {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource((javax.sql.DataSource) testDataSource);
        em.setPackagesToScan("com.accountservice.model");
        em.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        
        Map<String, Object> properties = new HashMap<>();
        properties.put("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
        properties.put("hibernate.ddl-auto", "create-drop");
        properties.put("hibernate.format_sql", true);
        properties.put("hibernate.show_sql", false);
        properties.put("spring.jpa.database-platform", "org.hibernate.dialect.H2Dialect");
        
        em.setJpaPropertyMap(properties);
        
        return em;
    }
}
