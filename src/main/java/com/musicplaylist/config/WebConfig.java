package com.musicplaylist.config;

import com.musicplaylist.shuffle.ShuffleMode;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(String.class, ShuffleMode.class, ShuffleMode::fromValue);
    }
}
