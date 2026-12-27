package com.ttknp.maintenancesystembackendmodify.configuration.jwt;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ttknp.maintenancesystembackendmodify.entities.security.UserForRegister;
import com.ttknp.maintenancesystembackendmodify.services.jwt.JwtService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.util.Map;

/**
    The JwtRequestFilter extends the Spring Web Filter OncePerRequestFilter class.
    For any incoming request this Filter class gets executed.
    It checks if the request has a valid JWT token.
    If it has a valid JWT Token then it sets the Authentication in the context,
    to specify that the current user is authenticated.
*/
// Here, this filter class extends the OncePerRequestFilter class to guarantee(v. รับประกัน) a single execution per request.
@Component
public class JwtRequestFilterConfiguration extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtRequestFilterConfiguration.class);
    // The JWT exceptions are caught by the global exception handler because
    // we used the Handler exception resolver in the file JwtAuthenticationFilter.java to forward them. The other exceptions come from Spring security.
    private final HandlerExceptionResolver handlerExceptionResolver;
    private final JwtService jwtService;

    @Autowired
    public JwtRequestFilterConfiguration(JwtService jwtService,HandlerExceptionResolver handlerExceptionResolver) {
        this.jwtService = jwtService;
        this.handlerExceptionResolver = handlerExceptionResolver;
    }

    // do every time in security's api (include permitAll())
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        String token = request.getHeader("Authorization");
        Map<String,Object> user = null;
        Claims claims = null;


        if (token != null ) {

            if (token.startsWith("Bearer ")) {

                token = token.substring(7); // split Bearer

                try {
                    claims = jwtService.getClaimsFromToken(token);
                    // log.debug("claims: {}", claims.get("user")); // {uid=59aef92e-3d50-45d2-bdfb-19051c6df16f, password=MQ==, createBy=Admin, role=ADMIN, email=Admin@hotmail.com, username=Admin}
                    user  = convertObjectToMap(claims.get("user"));
                    // log.debug("user {}",user);

                    Integer uid = (Integer) user.get("id");
                    String username = (String) user.get("fullname");
                    String authorities = (String) user.get("authorities");
                    String email = (String) user.get("email");

                    UserForRegister userForRegister = new UserForRegister();
                    userForRegister.setId(Long.valueOf(uid));
                    userForRegister.setFullname(username);
                    userForRegister.setAuthorities(authorities);
                    userForRegister.setEmail(email);


                    // *** JwtAuthenticateToken very useful with abs clas
                    // abs class work will be a data after SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticateToken(loginModel,null,claims,token));
                    // JwtAuthenticateToken authentication = new JwtAuthenticateToken(loginModel,null,claims,token);
                    // can reduce
                    SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticateTokenConfiguration(userForRegister,null,claims,token));

                } catch (Exception e) {
                    handlerExceptionResolver.resolveException(request, response, null, e);
                    return;
                }
            }

        }

        // continute req/res
        if ( SecurityContextHolder.getContext().getAuthentication() == null ) {
            log.debug("*** JwtAuthenticateToken is null");
        } else {
            log.debug("*** JwtAuthenticateToken isn't null");
        }

        chain.doFilter(request, response);
    }


    // When converting an Object into a Map, Jackson provides multiple approaches. Jackson is a versatile library renowned for its excellent support of various conversion types, such as JSON or XML.
    public static Map<String, Object> convertObjectToMap(Object object) throws IllegalAccessException {
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.convertValue(object, new TypeReference<Map<String, Object>>() {});
    }

}