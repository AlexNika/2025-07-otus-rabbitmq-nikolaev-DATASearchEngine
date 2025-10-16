package ru.pricat.datasearchengine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import ru.pricat.datasearchengine.config.EnvLoader;

@SpringBootApplication
@ConfigurationPropertiesScan
public class DataSearchEngineApplication {

    public static void main(String[] args) {
        EnvLoader.loadEnvFile();
        SpringApplication.run(DataSearchEngineApplication.class, args);
    }
}
