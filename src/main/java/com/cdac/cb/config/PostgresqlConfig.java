package com.cdac.cb.config;
//This is the Postgresql Configuration class


import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

//import jakarta.persistence.EntityManagerFactory;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
entityManagerFactoryRef = "postgresEntityManagerFactory",
transactionManagerRef = "postgresTransactionManager",
basePackages = {"com.cdac.cb.repository.postgres","com.cdac.cb.jwt.Dao"}
)
public class PostgresqlConfig {

	
	@Bean
	@ConfigurationProperties(prefix = "spring.datasource.postgres") // Update the prefix for PostgreSQL datasource properties
	public DataSourceProperties postgresDataSourceProperties() {
		return new DataSourceProperties();
	}

	
	@Bean
	public DataSource postgresDataSource(@Qualifier("postgresDataSourceProperties") DataSourceProperties dataSourceProperties) {
		return dataSourceProperties.initializeDataSourceBuilder().build();
	}
	
	
	@Bean
	public LocalContainerEntityManagerFactoryBean postgresEntityManagerFactory(
	@Qualifier("postgresDataSource") DataSource postgresDataSource,
	EntityManagerFactoryBuilder builder
	) {
		return builder.dataSource(postgresDataSource)
				.packages("com.cdac.cb.model.postgres","com.cdac.cb.jwt.entity") 
				.persistenceUnit("postgres")
				.build();
	}
	
	
	@Bean
	public PlatformTransactionManager postgresTransactionManager(
	@Qualifier("postgresEntityManagerFactory") EntityManagerFactory factory
	) {
		return new JpaTransactionManager(factory);
	}
}
