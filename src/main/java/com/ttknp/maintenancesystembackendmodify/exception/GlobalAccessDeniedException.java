package com.ttknp.maintenancesystembackendmodify.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;

@Component
public class GlobalAccessDeniedException implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException{
       //  log.debug("Access denied for user: {} to URL: {}" , request.getRemoteUser() ,request.getRequestURI());
        // Send a custom error response (e.g., JSON)
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        // response.getWriter().write(getErrorStringBuilder(request,accessDeniedException,403,accessDeniedException.getMessage()).toString());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(403), accessDeniedException.getMessage());
        problemDetail.setInstance(URI.create(request.getRequestURI()));
        problemDetail.setDetail(accessDeniedException.getMessage());
        // Convert the object to JSON using a library (e.g., Jackson)
        ObjectMapper objectMapper = new ObjectMapper();
        String json = objectMapper.writeValueAsString(problemDetail);
        json = json.replace(",\"properties\":null","");
        response
                .getWriter()
                .write(json);
    }

    /*private static StringBuilder getErrorStringBuilder(HttpServletRequest request, Exception e,int status , String message) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("{");
        stringBuilder.append("\"type\": \""+"Forbidden"+ "\",");
        stringBuilder.append("\"title\": \"" + e.getMessage() + "\",");
        stringBuilder.append("\"status\":" + status + ",");
        stringBuilder.append("\"detail\": \"" + "Your role are not allowed" + "\",");
        stringBuilder.append("\"instance\": \"" + request.getRequestURI() + "\"");
        stringBuilder.append("}");
        return stringBuilder;
    }*/
}