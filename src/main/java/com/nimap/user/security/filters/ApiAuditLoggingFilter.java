//package com.nimap.user.security.filters;
//
//import org.springframework.stereotype.Component;
//import java.io.*;
//import java.net.*;
//import java.time.LocalDateTime;
//import java.util.*;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.scheduling.annotation.Async;
//import org.springframework.web.filter.OncePerRequestFilter;
//import org.springframework.web.util.ContentCachingRequestWrapper;
//import org.springframework.web.util.ContentCachingResponseWrapper;
//import com.google.gson.Gson;
//import com.google.gson.GsonBuilder;
//import com.nimap.user.dto.StandardResponse;
//import com.nimap.user.model.ApiAuditLog;
//import com.nimap.user.repository.ApiAuditLogRepository;
//
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//
//@Component
//public class ApiAuditLoggingFilter extends OncePerRequestFilter {
//	Gson gson = new Gson();
//
//	@Autowired
//	private ApiAuditLogRepository auditLogRepository;
//
//	@Override
//	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
//			throws ServletException, IOException {
//
//		ContentCachingRequestWrapper cachedRequest = new ContentCachingRequestWrapper(request);
//		ContentCachingResponseWrapper cachedResponse = new ContentCachingResponseWrapper(response);
//
//		long startTime = System.currentTimeMillis();
//		String ipAddress = resolveClientIp(request);
//		String macAddress = getMacAddress(ipAddress); // Optional, may return "UNKNOWN"
//
//		try {
//			filterChain.doFilter(cachedRequest, cachedResponse);
//			long responseTime = System.currentTimeMillis() - startTime;
//			ApiAuditLog log = new ApiAuditLog();
//			log.setMethod(request.getMethod());
//			String fullUrl = request.getRequestURL().toString();
//			String queryString = request.getQueryString();
//			if (queryString != null) {
//				fullUrl += "?" + queryString;
//			}
//			log.setUrl(fullUrl);
//			log.setRequestHeaders(getHeaders(request));
//			log.setRequestBody(getRequestBody(cachedRequest));
//			log.setResponseBody(getResponseBody(cachedResponse));
//			log.setStatusCode(response.getStatus());
//			log.setIpAddress(ipAddress);
//			log.setMacAddress(macAddress);
//			log.setResponseTime(responseTime);
//			log.setTimestamp(LocalDateTime.now());
//			
//			StandardResponse standardResponse = gson.fromJson(getResponseBody(cachedResponse), StandardResponse.class);
//
//			if ("FAIL".equalsIgnoreCase(standardResponse.getStatusdescription())) {
//			    String errorMessage = standardResponse.getMessage();
//			    Object errorData = standardResponse.getData() != null ? standardResponse.getData() : "";
//			    log.setError(errorMessage + "\n" + errorData);
//			} else {
//			    log.setError(standardResponse.getStatusdescription());
//			}
//
//
//			logAsync(log);
//		} catch (Exception ex) {
//			ApiAuditLog errorLog = new ApiAuditLog();
//			errorLog.setMethod(request.getMethod());
//			String fullUrl = request.getRequestURL().toString();
//			String queryString = request.getQueryString();
//			if (queryString != null) {
//				fullUrl += "?" + queryString;
//			}
//			errorLog.setUrl(fullUrl);
//			errorLog.setRequestHeaders(getHeaders(request));
//			errorLog.setRequestBody(getRequestBody(cachedRequest));
//			errorLog.setIpAddress(ipAddress);
//			errorLog.setMacAddress(macAddress);
//			errorLog.setError(ex.getMessage());
//			errorLog.setResponseTime(System.currentTimeMillis() - startTime);
//			errorLog.setTimestamp(LocalDateTime.now());
//
//			logAsync(errorLog);
//			throw ex;
//		} finally {
//			cachedResponse.copyBodyToResponse(); // Required to flush response body to client
//		}
//	}
//
//	@Async
//	public void logAsync(ApiAuditLog log) {
//		try {
//			auditLogRepository.save(log);
//		} catch (Exception e) {
//			System.err.println("Audit log failed: " + e.getMessage());
//		}
//	}
//
//	private String getRequestBody(ContentCachingRequestWrapper request) {
//		byte[] content = request.getContentAsByteArray();
//		return content.length > 0 ? new String(content) : "";
//	}
//
//	private String getResponseBody(ContentCachingResponseWrapper response) {
//		byte[] content = response.getContentAsByteArray();
//		return content.length > 0 ? new String(content) : "";
//	}
//
//	private String getHeaders(HttpServletRequest request) {
//		Enumeration<String> headerNames = request.getHeaderNames();
//		StringBuilder sb = new StringBuilder();
//		while (headerNames.hasMoreElements()) {
//			String header = headerNames.nextElement();
//			sb.append(header).append(": ").append(request.getHeader(header)).append("; ");
//		}
//		return sb.toString();
//	}
//
//	private String resolveClientIp(HttpServletRequest request) {
//		String ip = request.getHeader("X-Forwarded-For");
//		if (ip == null || ip.isBlank()) {
//			ip = request.getRemoteAddr();
//		}
//		return ip.equals("0:0:0:0:0:0:0:1") ? "127.0.0.1" : ip;
//	}
//
//	private String getMacAddress(String ip) {
//		try {
//
//			InetAddress address = InetAddress.getByName(ip);
//			NetworkInterface ni;
//			if (ip.equals("127.0.0.1")) {
//				InetAddress localHost = InetAddress.getLocalHost();
//				ni = NetworkInterface.getByInetAddress(localHost);
//			} else {
//				ni = NetworkInterface.getByInetAddress(address);
//			}
//			if (ni != null) {
//				byte[] mac = ni.getHardwareAddress();
//				if (mac != null) {
//					StringBuilder sb = new StringBuilder();
//					for (int i = 0; i < mac.length; i++) {
//						sb.append(String.format("%02X%s", mac[i], (i < mac.length - 1) ? "-" : ""));
//					}
//					return sb.toString();
//				}
//			}
//		} catch (Exception ignored) {
//		}
//		return "UNKNOWN";
//	}
//
//}
