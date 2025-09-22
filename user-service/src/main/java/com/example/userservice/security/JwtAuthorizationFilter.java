package com.example.userservice.security;

import com.example.userservice.service.UserService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthorizationFilter extends OncePerRequestFilter {

    private final Environment env;
    private final UserService userService;


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();

        System.out.println("User-Service - path: " + request.getRequestURI());
        System.out.println("User-Service - Authorization header: " + request.getHeader("Authorization"));

        System.out.println("path = " + path);
        // 회원가입/로그인 요청은 필터 건너뜀
        if (path.equals("/users/join") || path.equals("/login")) {
            System.out.println("회원가입/로그인 경로라 건너뜀");
            filterChain.doFilter(request, response);
            return;
        }

        String header = request.getHeader("Authorization");
        System.out.println("header = " + header);

        if (header == null || !header.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        try {
            String token = header.replace("Bearer ", "");
            byte[] secretKeyBytes = env.getProperty("token.secret").getBytes(StandardCharsets.UTF_8);
            SecretKey signingKey = new SecretKeySpec(secretKeyBytes, SignatureAlgorithm.HS512.getJcaName());

            // JWT 파싱
            Claims claims = Jwts.parser()
                    .setSigningKey(signingKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            System.out.println("JWT claims: " + claims);
            String userId = claims.getSubject();
            String role = claims.get("role", String.class);
            System.out.println("Parsed userId: " + userId + ", role: " + role);

            if (!role.startsWith("ROLE_")) {
                role = "ROLE_" + role;
            }

            System.out.println("role = " + role);

            System.out.println("userId!!!! = " + userId);

            UserDetails userDetails = userService.loadUserByUsername(userId);

            // 권한 세팅
            List<GrantedAuthority> authorities = Collections.singletonList(new SimpleGrantedAuthority(role));
            Authentication auth = new UsernamePasswordAuthenticationToken(userId, null, authorities);

            // SecurityContextHolder에 Authentication 세팅
            SecurityContextHolder.getContext().setAuthentication(auth);

            // --- 로그 확인용 ---
            Authentication currentAuth = SecurityContextHolder.getContext().getAuthentication();
            if (currentAuth != null) {
                System.out.println("Principal: " + currentAuth.getPrincipal());
                System.out.println("Authorities: " + currentAuth.getAuthorities());
                System.out.println("Authenticated: " + currentAuth.isAuthenticated());
            } else {
                System.out.println("Authentication is null!");
            }

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        // 다음 필터로 진행
        filterChain.doFilter(request, response);
    }

}
