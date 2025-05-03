package dev.matswuuu.wada;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "dev.matswuuu")
@ConfigurationPropertiesScan("dev.matswuuu")
@EnableAsync
@EnableScheduling
public class WadaAddonsApplication {
}
