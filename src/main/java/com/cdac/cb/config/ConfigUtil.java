package com.cdac.cb.config;

// Utility class to read the JSON file: 


import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PropertiesLoaderUtils;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.Properties;

public class ConfigUtil {

    public static Properties loadPropertiesFromJson(String filePath) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        Map<String, String> configMap = mapper.readValue(new File(filePath), Map.class);

        Properties properties = new Properties();
        properties.putAll(configMap);

        return properties;
    }
}
