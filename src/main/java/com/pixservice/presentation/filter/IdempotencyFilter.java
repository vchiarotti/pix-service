package com.pixservice.presentation.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pixservice.application.dto.WebhookRequest;
import com.pixservice.domain.idempotency.IdempotencyKey;
import com.pixservice.domain.idempotency.repository.IdempotencyKeyRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class IdempotencyFilter extends OncePerRequestFilter {

    private final IdempotencyKeyRepository idempotencyKeyRepository;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String idempotencyKey = request.getHeader("Idempotency-Key");
        String requestPath = request.getRequestURI();
        String method = request.getMethod();

        if (idempotencyKey != null && "POST".equals(method) && requestPath.equals("/pix/transfers")) {
            MDC.put("idempotencyKey", idempotencyKey);
            log.info("Verificando idempotência para chave: {}", idempotencyKey);

            Optional<IdempotencyKey> existing = idempotencyKeyRepository.findByScopeAndKeyValue("pix_transfer", idempotencyKey);

            if (existing.isPresent()) {
                log.info("Requisição idempotente detectada. Retornando resposta armazenada.");
                IdempotencyKey stored = existing.get();
                
                if (stored.getResponseData() != null) {
                    response.setStatus(HttpStatus.CREATED.value());
                    response.setContentType("application/json");
                    response.getWriter().write(stored.getResponseData());
                    response.getWriter().flush();
                    MDC.clear();
                    return;
                }
            }
        }

        if ("POST".equals(method) && requestPath.equals("/pix/webhook")) {
            ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
            ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

            filterChain.doFilter(wrappedRequest, wrappedResponse);

            byte[] requestBody = wrappedRequest.getContentAsByteArray();
            if (requestBody.length > 0) {
                try {
                    String body = new String(requestBody, StandardCharsets.UTF_8);
                    WebhookRequest webhookRequest = objectMapper.readValue(body, WebhookRequest.class);
                    
                    Optional<IdempotencyKey> existing = idempotencyKeyRepository.findByScopeAndKeyValue(
                            "webhook", webhookRequest.getEventId());

                    if (existing.isEmpty() && wrappedResponse.getStatus() == HttpStatus.OK.value()) {
                        IdempotencyKey webhookIdempotencyKey = new IdempotencyKey("webhook", webhookRequest.getEventId(), "{}");
                        idempotencyKeyRepository.save(webhookIdempotencyKey);
                    }
                } catch (Exception e) {
                    log.warn("Erro ao processar idempotência de webhook", e);
                }
            }

            wrappedResponse.copyBodyToResponse();
            MDC.clear();
            return;
        }

        if (idempotencyKey != null && "POST".equals(method) && requestPath.equals("/pix/transfers")) {
            ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
            ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

            filterChain.doFilter(wrappedRequest, wrappedResponse);

            if (wrappedResponse.getStatus() == HttpStatus.CREATED.value()) {
                byte[] responseBody = wrappedResponse.getContentAsByteArray();
                if (responseBody.length > 0) {
                    String responseData = new String(responseBody, StandardCharsets.UTF_8);
                    IdempotencyKey idempotencyKeyEntity = new IdempotencyKey("pix_transfer", idempotencyKey, responseData);
                    try {
                        idempotencyKeyRepository.save(idempotencyKeyEntity);
                        log.info("Resposta armazenada para idempotência");
                    } catch (Exception e) {
                        log.warn("Erro ao armazenar resposta para idempotência (pode ser duplicata)", e);
                    }
                }
            }

            wrappedResponse.copyBodyToResponse();
            MDC.clear();
            return;
        }

        filterChain.doFilter(request, response);
        MDC.clear();
    }
}

