package com.example.gateway;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;

@RestController
public class GatewayProxyController {

    private final RestTemplate restTemplate;

    public GatewayProxyController(@LoadBalanced RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @RequestMapping(value = "/companies/**", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<?> proxyToCompanyms(HttpServletRequest request) throws IOException {
        // Using Eureka service discovery with lb:// scheme
        return proxyRequest("lb://companyms", request);
    }

    @RequestMapping(value = "/jobs/**", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<?> proxyToJobms(HttpServletRequest request) throws IOException {
        // Using Eureka service discovery: lb://jobms-dev (note: service is registered as JOBMS-DEV due to dev profile)
        return proxyRequest("lb://jobms-dev", request);
    }

    @RequestMapping(value = "/reviews/**", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<?> proxyToReviewms(HttpServletRequest request) throws IOException {
        // Using Eureka service discovery with lb:// scheme
        return proxyRequest("lb://reviewms", request);
    }

    private ResponseEntity<?> proxyRequest(String baseUrl, HttpServletRequest request) throws IOException {
        // Get the path (remove the gateway context if any)
        String path = request.getRequestURI();
        String queryString = request.getQueryString();
        
        // Handle lb:// scheme - RestTemplate with @LoadBalanced uses service name directly
        // Extract service name from lb:// scheme (e.g., "lb://companyms" -> "companyms")
        String serviceName = baseUrl;
        if (baseUrl.startsWith("lb://")) {
            serviceName = baseUrl.substring(5); // Remove "lb://" prefix
        }
        
        // @LoadBalanced RestTemplate will resolve service name through Eureka
        // Format: http://service-name/path
        String url = "http://" + serviceName + path + (queryString != null ? "?" + queryString : "");

        // Copy headers
        HttpHeaders headers = new HttpHeaders();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            // Skip host header and connection headers
            if (!headerName.equalsIgnoreCase("host") && 
                !headerName.equalsIgnoreCase("connection") &&
                !headerName.equalsIgnoreCase("content-length")) {
                Enumeration<String> headerValues = request.getHeaders(headerName);
                while (headerValues.hasMoreElements()) {
                    headers.add(headerName, headerValues.nextElement());
                }
            }
        }

        // Read request body if present
        String body = null;
        if (request.getContentLength() > 0 && 
            request.getContentType() != null && 
            request.getContentType().contains("application/json")) {
            body = StreamUtils.copyToString(request.getInputStream(), StandardCharsets.UTF_8);
        }

        HttpMethod method = HttpMethod.valueOf(request.getMethod());
        HttpEntity<String> entity = new HttpEntity<>(body != null ? body : "", headers);

        // Use String.class for response to handle any JSON response
        return restTemplate.exchange(url, method, entity, String.class);
    }
}
