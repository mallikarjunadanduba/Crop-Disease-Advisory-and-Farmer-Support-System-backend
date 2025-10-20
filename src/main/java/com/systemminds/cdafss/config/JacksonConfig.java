package com.systemminds.cdafss.config;

import com.fasterxml.jackson.core.StreamWriteConstraints;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.hibernate5.jakarta.Hibernate5JakartaModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

/**
 * Jackson Configuration for handling Hibernate entities and JSON serialization
 * 
 * This configuration addresses common issues with Hibernate lazy loading and circular references:
 * - Handles Hibernate proxy objects during JSON serialization
 * - Prevents circular reference issues
 * - Configures proper date/time serialization
 * - Sets appropriate serialization features
 */
@Configuration
public class JacksonConfig {

    /**
     * Configures ObjectMapper with Hibernate support and proper serialization settings
     * 
     * @return Configured ObjectMapper instance
     */
    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        Hibernate5JakartaModule hibernateModule = new Hibernate5JakartaModule();
        hibernateModule.disable(Hibernate5JakartaModule.Feature.USE_TRANSIENT_ANNOTATION);
        hibernateModule.disable(Hibernate5JakartaModule.Feature.FORCE_LAZY_LOADING);
        
        ObjectMapper mapper = Jackson2ObjectMapperBuilder.json()
                .modules(hibernateModule, new JavaTimeModule())
                .featuresToDisable(
                    SerializationFeature.WRITE_DATES_AS_TIMESTAMPS,
                    SerializationFeature.FAIL_ON_EMPTY_BEANS
                )
                .featuresToEnable(
                    SerializationFeature.WRITE_DATES_WITH_ZONE_ID
                )
                .build();
        
        // Configure stream write constraints to handle deep nesting
        mapper.getFactory().setStreamWriteConstraints(
            StreamWriteConstraints.builder()
                .maxNestingDepth(2000) // Increase from default 1000
                .build()
        );
        
        return mapper;
    }
}
