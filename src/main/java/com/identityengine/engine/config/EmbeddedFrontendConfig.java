package com.identityengine.engine.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.ResourceResolver;
import org.springframework.web.servlet.resource.ResourceResolverChain;

import java.util.List;

/**
 * Serves embedded Vite builds under /developer/, /demo/, /admin/ with SPA fallback to index.html.
 */
@Configuration
public class EmbeddedFrontendConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Do not raise resource-handler precedence above @RequestMapping: paths like /developer must hit
        // EmbeddedUiTrailingSlashRedirectController (302 → /developer/) instead of failing static lookup.
        addSpa(registry, "/developer/**", "classpath:/static/developer/");
        addSpa(registry, "/demo/**", "classpath:/static/demo/");
        addSpa(registry, "/admin/**", "classpath:/static/admin/");
    }

    private static void addSpa(ResourceHandlerRegistry registry, String pattern, String location) {
        registry.addResourceHandler(pattern)
                .addResourceLocations(location)
                .resourceChain(true)
                .addResolver(new SpaIndexFallbackResolver());
    }

    private static final class SpaIndexFallbackResolver implements ResourceResolver {

        @Override
        public Resource resolveResource(
                HttpServletRequest request,
                String requestPath,
                List<? extends Resource> locations,
                ResourceResolverChain chain) {
            String path = normalizeSegmentRoot(requestPath);
            Resource resource = chain.resolveResource(request, path, locations);
            if (resource != null) {
                return resource;
            }
            return chain.resolveResource(request, "index.html", locations);
        }

        @Override
        public String resolveUrlPath(
                String resourcePath,
                List<? extends Resource> locations,
                ResourceResolverChain chain) {
            String path = normalizeSegmentRoot(resourcePath);
            String resolved = chain.resolveUrlPath(path, locations);
            if (resolved != null) {
                return resolved;
            }
            return chain.resolveUrlPath("index.html", locations);
        }

        /**
         * {@code GET /segment/} is resolved as relative path {@code "."}, which breaks classpath
         * resolution and yields {@code No static resource .}. Treat it like {@code index.html}.
         */
        private static String normalizeSegmentRoot(String path) {
            if (path == null || path.isEmpty() || ".".equals(path) || "/".equals(path)) {
                return "index.html";
            }
            return path;
        }
    }
}
