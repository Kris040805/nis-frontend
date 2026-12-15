package com.example.nisfrontend.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(HttpClientErrorException.NotFound.class)
    public String handleNotFound(HttpServletResponse response, Model model) {
        return errorPage(response,model, HttpStatus.NOT_FOUND,
                "The requested item was not found.");
    }

    @ExceptionHandler(ResourceAccessException.class)
    public String handleBackendUnavailable(HttpServletResponse response, Model model) {
        return errorPage(response,model, HttpStatus.SERVICE_UNAVAILABLE,
                "The backend service is not available. Please try again later.");
    }

    @ExceptionHandler(RestClientException.class)
    public String handleBackendError(RestClientException e, HttpServletResponse response, Model model) {
        log.error("Unexpected response from backend", e);
        return errorPage(response, model, HttpStatus.BAD_GATEWAY,
                "The backend returned an unexpected response.");
    }

    @ExceptionHandler(HttpClientErrorException.Unauthorized.class)
    public String handleUnauthorized(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login?expired";
    }

    private String errorPage(HttpServletResponse response, Model model, HttpStatus status, String message) {
        response.setStatus(status.value());
        model.addAttribute("status", status.value());
        model.addAttribute("error", status.getReasonPhrase());
        model.addAttribute("message", message);
        return "error";
    }

}
