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
                                        .requestMatchers(HttpMethod.POST, "/api/register/signIn").permitAll() // **
                                        .requestMatchers( "/api/problem/**").hasAuthority("admin") // ** the ui is admin only

                                        // ** Use Authority instead Rule becasue i don't need prefix as ROLE_
                                        .requestMatchers(HttpMethod.GET, "/api/register/selectOne").hasAnyAuthority("user","admin") // **

                                        // **
                                        .requestMatchers( "/api/invoice/**").hasAuthority("admin")
                                        .requestMatchers( "/api/invoiceDetail/**").hasAuthority("admin")

                                        // **
                                        .requestMatchers( HttpMethod.GET,"/api/company/selectAll").hasAnyAuthority("user","admin")
                                        .requestMatchers( HttpMethod.GET,"/api/company/selectOne").hasAuthority("admin")
                                        .requestMatchers( HttpMethod.GET,"/api/company/selectAllOnlyCid").hasAuthority("admin")
                                        .requestMatchers( HttpMethod.POST,"/api/company/insertOne").hasAuthority("admin")
                                        .requestMatchers( HttpMethod.PUT,"/api/company/updateOne").hasAuthority("admin")


                                        // **
                                        .requestMatchers( HttpMethod.GET,"/api/member/selectAll").hasAnyAuthority("user","admin")
                                        .requestMatchers( HttpMethod.GET,"/api/member/selectOne").hasAuthority("admin")
                                        .requestMatchers( HttpMethod.GET,"/api/member/selectAllOnlyMid").hasAuthority("admin")
                                        .requestMatchers( HttpMethod.GET,"/api/member/selectOneIncludeInvoicesDetailAndProblem").hasAuthority("admin")
                                        .requestMatchers( HttpMethod.POST,"/api/member/insertOne").hasAuthority("admin")
                                        .requestMatchers( HttpMethod.PUT,"/api/member/updateOne").hasAuthority("admin")
                                        .requestMatchers( HttpMethod.PUT,"/api/member/updateOne").hasAuthority("admin")

                                        // **
                                        .anyRequest()
                                        .authenticated()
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
