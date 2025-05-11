package dev.matswuuu.wada;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.module.paramnames.ParameterNamesModule;
import com.fasterxml.jackson.module.paranamer.ParanamerModule;
import dev.matswuuu.sprukkit.mapper.ObjectMapperMixin;
import dev.matswuuu.sprukkit.paper.SprukkitServer;
import dev.matswuuu.wada.menu.donate.data.price.ItemPrice;
import org.springframework.boot.jackson.JsonComponentModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ObjectMapperConfiguration {

    @Bean
    public ObjectMapper objectMapper(JsonComponentModule jsonComponentModule) {
        var objectMapper = new ObjectMapper();
        for (var classInfo : SprukkitServer.SCAN_RESULT.getClassesWithAnnotation(ObjectMapperMixin.class)) {
            var mixinSource = classInfo.loadClass();
            var target = mixinSource.getAnnotation(ObjectMapperMixin.class).value();
            objectMapper.addMixIn(target, mixinSource);
        }
        return objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .registerModule(jsonComponentModule)
                .registerModule(new ParameterNamesModule(JsonCreator.Mode.PROPERTIES))
                .registerModule(new ParanamerModule())
                .registerModule(new Jdk8Module())
                .registerModule(new JavaTimeModule());
    }

}
