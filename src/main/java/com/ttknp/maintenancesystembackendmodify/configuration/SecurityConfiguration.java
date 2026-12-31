package com.ttknp.maintenancesystembackendmodify.configuration;

import com.ttknp.maintenancesystembackendmodify.configuration.jwt.JwtRequestFilterConfiguration;
import com.ttknp.maintenancesystembackendmodify.exception.GlobalAccessDeniedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

@Configuration
@EnableWebSecurity(debug = true)
public class SecurityConfiguration {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfiguration.class);
    private final JwtRequestFilterConfiguration jwtRequestFilterConfiguration;
    private final GlobalAccessDeniedException globalAccessDeniedException;

    @Autowired
    public SecurityConfiguration(JwtRequestFilterConfiguration jwtRequestFilterConfiguration,GlobalAccessDeniedException globalAccessDeniedException) { //CustomAuthenticationProvider customAuthenticationProvider
        this.jwtRequestFilterConfiguration = jwtRequestFilterConfiguration;
        this.globalAccessDeniedException = globalAccessDeniedException;
    }


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {
        // work after run auth micro
        httpSecurity
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS);

        // all req authen
        httpSecurity
                .authorizeHttpRequests((authenticate) ->
                                authenticate
                                        // permitAll() it won't authenticates
                                        .requestMatchers(HttpMethod.POST, "/api/register/login").permitAll() // ** login and get jwt
                                        .requestMatchers(HttpMethod.POST, "/api/register/signUp", "/api/register/social/**").permitAll() // **
                                        .requestMatchers(HttpMethod.POST, "/api/account/email/confirm", "/api/account/invitation", "/api/account/invitation/accept").permitAll() // ** the link in the email is the proof
                                        .requestMatchers("/api/account/**").hasAnyAuthority("user","admin") // ** everybody's own account

                                        // ** Use Authority instead Rule becasue i don't need prefix as ROLE_
                                        // ** a user may only look at the companies and at their own invoices
                                        .requestMatchers( HttpMethod.GET,"/api/company/selectAll").hasAnyAuthority("user","admin")
                                        .requestMatchers( HttpMethod.GET,"/api/invoice/selectAllMine").hasAuthority("user")

                                        // ** everything else is for the admin, also any api added later
                                        .anyRequest().hasAuthority("admin")
                        // *** we can pass user , password on header
                        // Basic <Base64 encoded username:password> (value) in Authorization key
                        // encode to base64 by www.base64encode.org
                );

        // set access denied
        httpSecurity.exceptionHandling(exception -> {
            exception.accessDeniedHandler(globalAccessDeniedException);
        });

        httpSecurity.csrf().disable();

        httpSecurity.httpBasic(); // httpBasic() -> tells spring security that clients are going to authenticate the requests through basic authentication method.
        /*
         CORS is a way for browsers to understand if a particular javascript code running on it(http://localhost:3000)
         if allowed to request a resource from the server(http://localhost:8000) . If they are not allowed by servers,
         then browsers simply throw a CORS exception.
        */
        httpSecurity.cors(); // cors() -> tells spring security to enable cors. So Now server is ready to whitelist/filter the origins. So be mindful that we are still going to set the origins list

        httpSecurity.addFilterBefore(this.jwtRequestFilterConfiguration, BasicAuthenticationFilter.class); // Add a filter to validate the tokens with every request
        return httpSecurity.build();
    }


}
