package com.tangerine.dfs.provisioning.card;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = "com.tangerine.dfs.provisioning.card")
@EnableJpaRepositories(basePackages = {
        "com.tangerine.dfs.provisioning.card.repository"
})
@EntityScan(basePackages = {
        "com.tangerine.dfs.provisioning.card.domain"
})
public class CardProvisioningApplication {

    public static void main(String[] args) {
        SpringApplication.run(CardProvisioningApplication.class, args);
    }

}
