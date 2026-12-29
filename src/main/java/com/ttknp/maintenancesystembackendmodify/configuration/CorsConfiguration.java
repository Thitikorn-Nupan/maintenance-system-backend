package com.ttknp.maintenancesystembackendmodify.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfiguration {
    // work instead @CrossOrigin(origins = "http://localhost:4200")
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            // allow preflight to check which origin is allowed and how do i whitelist “http://localhost:4200” as a qualified origin
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/invoice/**")
                        .allowedOrigins("http://localhost:4200","http://thitikorn-nupan.com","http://www.thitikorn-nupan.com") // work instead @CrossOrigin(origins = "http://localhost:4200")
                        .allowedMethods("GET", "POST", "DELETE")
                        .exposedHeaders("Content-Disposition"); // the ui reads the name of the income report from it

                registry.addMapping("/api/company/**")
                        .allowedOrigins("http://localhost:4200","http://thitikorn-nupan.com","http://www.thitikorn-nupan.com")
                        .allowedMethods("GET", "POST", "PUT","DELETE");

                registry.addMapping("/api/invoiceDetail/**")
                        .allowedOrigins("http://localhost:4200","http://thitikorn-nupan.com","http://www.thitikorn-nupan.com")
                        .allowedMethods("GET", "PUT")
                        .exposedHeaders("Content-Disposition"); // the ui reads the pdf file name from it

                registry.addMapping("/api/user/**")
                        .allowedOrigins("http://localhost:4200","http://thitikorn-nupan.com","http://www.thitikorn-nupan.com")
                        .allowedMethods("GET","POST" ,"PUT","DELETE");

                registry.addMapping("/api/room/**")
                        .allowedOrigins("http://localhost:4200","http://thitikorn-nupan.com","http://www.thitikorn-nupan.com")
                        .allowedMethods("GET","POST" ,"PUT","DELETE");

                registry.addMapping("/api/account/**")
                        .allowedOrigins("http://localhost:4200","http://thitikorn-nupan.com","http://www.thitikorn-nupan.com")
                        .allowedMethods("GET","POST","PUT","DELETE");

                registry.addMapping("/api/register/**")
                        .allowedOrigins("http://localhost:4200","http://thitikorn-nupan.com","http://www.thitikorn-nupan.com")
                        .allowedMethods("POST","PUT","GET");

                registry.addMapping("/api/problem/**")
                        .allowedOrigins("http://localhost:4200","http://thitikorn-nupan.com","http://www.thitikorn-nupan.com") // work instead @CrossOrigin(origins = "http://localhost:4200")
                        .allowedMethods("GET");
            }
        };
    }
}