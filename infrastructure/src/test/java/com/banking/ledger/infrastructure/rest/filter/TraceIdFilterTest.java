package com.banking.ledger.infrastructure.rest.filter;

import io.micrometer.tracing.CurrentTraceContext;
import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class TraceIdFilterTest {

    @Mock
    private Tracer tracer;

    @Mock
    private CurrentTraceContext currentTraceContext;

    @Mock
    private TraceContext traceContext;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    private TraceIdFilter traceIdFilter;

    @BeforeEach
    void setUp() {
        traceIdFilter = new TraceIdFilter(tracer);
    }

    @Test
    void shouldAddTraceIdHeaderWhenTraceContextExists() throws ServletException, IOException {
        String expectedTraceId = "abc123def456";
        when(tracer.currentTraceContext()).thenReturn(currentTraceContext);
        when(currentTraceContext.context()).thenReturn(traceContext);
        when(traceContext.traceId()).thenReturn(expectedTraceId);

        traceIdFilter.doFilterInternal(request, response, filterChain);

        verify(response).setHeader("X-Trace-Id", expectedTraceId);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldNotAddTraceIdHeaderWhenTraceContextIsNull() throws ServletException, IOException {
        when(tracer.currentTraceContext()).thenReturn(currentTraceContext);
        when(currentTraceContext.context()).thenReturn(null);

        traceIdFilter.doFilterInternal(request, response, filterChain);

        verify(response, never()).setHeader(eq("X-Trace-Id"), anyString());
        verify(filterChain).doFilter(request, response);
    }
}
