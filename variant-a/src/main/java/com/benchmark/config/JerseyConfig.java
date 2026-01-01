package com.benchmark.config;

import com.benchmark.resource.CategoryResource;
import com.benchmark.resource.ItemResource;
import jakarta.ws.rs.ApplicationPath;
import org.glassfish.jersey.server.ResourceConfig;

@ApplicationPath("/")
public class JerseyConfig extends ResourceConfig {
    public JerseyConfig() {
        register(CategoryResource.class);
        register(ItemResource.class);
        packages("com.benchmark");
    }
}

