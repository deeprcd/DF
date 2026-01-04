package com.tangerine.dfs.provisioning.account;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = "com.tangerine.dfs.provisioning.account")
@EnableJpaRepositories(basePackages = {
        "com.tangerine.dfs.provisioning.account.repository"
})
@EntityScan(basePackages = {
        "com.tangerine.dfs.provisioning.account.domain"
})
public class AccountProvisioningApplication {

    public static void main(String[] args) {
        SpringApplication.run(AccountProvisioningApplication.class, args);
    }

}
