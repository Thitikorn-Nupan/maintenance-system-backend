package com.ttknp.maintenancesystembackendmodify.exception;

import io.jsonwebtoken.ExpiredJwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.file.AccessDeniedException;
import java.security.SignatureException;

/**
There are different authentications we want to return a more explicit message. Let’s enumerates them:
Bad login credentials: thrown by the exception BadCredentialsException, we must return the HTTP Status code 401.
Account locked: thrown by the exception AccountStatusException, we must return the HTTP Status code 403.
Not authorized to access a resource: thrown by the exception AccessDeniedException, we must return the HTTP Status code 403.
Invalid JWT: thrown by the exception SignatureException, we must return the HTTP Status code 401.
JWT has expired: thrown by the exception ExpiredJwtException, we must return the HTTP Status code 401.
To handle these errors, we must use the Spring global exception handler to catch the exception thrown and customize the response to send to the client.
*/
@RestControllerAdvice // for response as Entity of Rest Api
public class GlobalException {

    private static final Logger log = LoggerFactory.getLogger(GlobalException.class);

    // works as @Override  public void commence(...)
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleSecurityException(Exception exception) {

        // log.debug("e mesage {} {}",exception.getCause(), exception.getLocalizedMessage());

        ProblemDetail errorDetail = null;

        if (exception instanceof BadCredentialsException) {
            errorDetail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(401), exception.getMessage());
            errorDetail.setProperty("description", "The username or password is incorrect");

            return errorDetail;
        }

        if (exception instanceof AccountStatusException) {
            errorDetail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(403), exception.getMessage());
            errorDetail.setProperty("description", "The account is locked");
        }
/*
        if (exception instanceof AccessDeniedException) {
            errorDetail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(403), exception.getMessage());
            errorDetail.setProperty("description", "You are not authorized to access this resource");
        }*/


        if (exception instanceof ExpiredJwtException) {
            errorDetail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(403), exception.getMessage());
            errorDetail.setProperty("description", "The JWT token has expired");
        }


        if (errorDetail == null) { // cause wrong ***  internal server={ path,username & password , http method , modify token , parameter url}
            errorDetail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(500), exception.getMessage());
            errorDetail.setProperty("description", "Internal server error.");
        }

        return errorDetail;

    }
}