package com.Job_Tracker.job_tracker.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtAuthFilterTest {

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private CustomUserDetailsService userDetailsService;

    @InjectMocks
    private JwtAuthFilter filter;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private MockHttpServletRequest requestWithToken() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer some-token");
        return request;
    }

    @Test
    void validTokenForDeletedUserDoesNotCrashAndStaysUnauthenticated() throws Exception {
        when(jwtUtil.isTokenValid("some-token")).thenReturn(true);
        when(jwtUtil.extractUsername("some-token")).thenReturn("ghost");
        when(userDetailsService.loadUserByUsername("ghost")).thenThrow(new UsernameNotFoundException("gone"));

        MockFilterChain chain = new MockFilterChain();
        assertDoesNotThrow(() -> filter.doFilter(requestWithToken(), new MockHttpServletResponse(), chain));

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNotNull(chain.getRequest());   // the request still moved on, so the security rules can answer 401
    }

    @Test
    void validTokenForExistingUserAuthenticatesTheRequest() throws Exception {
        UserDetails alice = org.springframework.security.core.userdetails.User
                .withUsername("alice").password("unused").authorities("ROLE_USER").build();

        when(jwtUtil.isTokenValid("some-token")).thenReturn(true);
        when(jwtUtil.extractUsername("some-token")).thenReturn("alice");
        when(userDetailsService.loadUserByUsername("alice")).thenReturn(alice);

        filter.doFilter(requestWithToken(), new MockHttpServletResponse(), new MockFilterChain());

        assertEquals("alice", SecurityContextHolder.getContext().getAuthentication().getName());
    }
}