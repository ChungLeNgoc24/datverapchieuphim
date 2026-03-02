package com.example.datvexemphim.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtTokenProvider {
    // Secret Key an toàn cho thuật toán HS256 (tối thiểu 32 ký tự)
    private final String JWT_SECRET = "BiMatNhungKhongDuocTietLoCuaDuAnPhim2026";
    private final long JWT_EXPIRATION = 86400000L; // Hiệu lực 24 giờ

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(JWT_SECRET.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Authentication authentication) {
        // Lấy thông tin user từ đối tượng Authentication
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        // 1. Lấy danh sách quyền (Authorities) từ UserDetails
        // Tại đây đã có tiền tố ROLE_ từ CustomUserDetails
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + JWT_EXPIRATION);

        // 2. Đưa roles vào Claims để Filter bóc tách
        return Jwts.builder()
                .setSubject(userDetails.getUsername())
                .claim("roles", roles)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String getUsernameFromJWT(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.getSubject();
    }

    /**
     * Lấy Roles từ JWT để nạp trực tiếp vào SecurityContextHolder trong Filter
     */
    @SuppressWarnings("unchecked")
    public List<String> getRolesFromJWT(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            // Trả về danh sách roles dưới dạng List String
            return (List<String>) claims.get("roles");
        } catch (Exception e) {
            return null;
        }
    }

    public boolean validateToken(String authToken) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(authToken);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}