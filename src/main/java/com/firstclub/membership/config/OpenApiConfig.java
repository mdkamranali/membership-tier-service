package com.firstclub.membership.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI firstClubOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("FirstClub Membership Tier Service")
                        .description("""
                                Backend system for FirstClub's tiered membership program.
                                
                                Features:
                                - Monthly / Quarterly / Yearly plans with configurable pricing
                                - Silver / Gold / Platinum tiers with configurable benefits
                                - Automatic tier evaluation based on order count, monthly spend, and cohort
                                - Subscribe, upgrade, downgrade, and cancel flows
                                - Optimistic locking for concurrent request safety
                                - Subscription expiry via scheduled job
                                """)
                        .version("1.0.0")
                        .contact(new Contact().name("FirstClub Engineering")));
    }
}
