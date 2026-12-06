package com.jecrc.Filters.filter;

import jakarta.servlet.*;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class LoggingFilter implements Filter{

    @Override
    public void doFilter(
            ServletRequest servletRequest,
            ServletResponse servletResponse,
            FilterChain filterChain)
            throws IOException,ServletException{

        System.out.println("Entering in filter packaging ");
        filterChain.doFilter(servletRequest,servletResponse);
        System.out.println("Exiting filter packaging");

        //Request Log
        HttpServletRequest httpRequest =
                (HttpServletRequest) servletRequest;
        HttpServletResponse httpResponse =
                (HttpServletResponse) servletResponse;
        System.out.println("Incoming Request: "+ httpRequest.getMethod()+ " " + httpRequest.getRequestURI());

        //Response log
        System.out.println("response status "+httpResponse.getStatus());
    }
}
