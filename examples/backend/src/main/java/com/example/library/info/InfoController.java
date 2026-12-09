package com.example.library.info;

import io.micronaut.context.annotation.Value;
import io.micronaut.context.env.Environment;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** GET /api/info – application name, version, authors and the active configuration environments. */
@Controller("/api/info")
public class InfoController {

    private final String name;
    private final String version;
    private final String studentIds;
    private final Set<String> environments;

    public InfoController(@Value("${app.name}") String name,
                          @Value("${app.version}") String version,
                          @Value("${app.student-ids}") String studentIds,
                          Environment environment) {
        this.name = name;
        this.version = version;
        this.studentIds = studentIds;
        this.environments = environment.getActiveNames();
    }

    @Get
    public Map<String, Object> info() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("applicationName", name);
        info.put("version", version);
        info.put("studentIds", studentIds);
        info.put("environments", environments);
        return info;
    }
}
