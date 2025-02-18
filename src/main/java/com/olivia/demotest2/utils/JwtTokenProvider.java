package com.olivia.demotest2.utils;

import com.olivia.demotest2.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtTokenProvider {
    private String signKey = "f3c9b6a7d4e2f5a1b3c4d7e8f9a0b2c3d1e6f4c2b9a8d7e6f5b4c3d2e1f0a9";
    private final long validityInMilliseconds = 21600000; // 1 hour

//    @PostConstruct
//    public void init() {
//        this.secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS512); // 生成一个安全密钥
//    }

    // 生成 Token
    public String createToken(User user) {
        Claims claims = Jwts.claims();
        claims.setSubject(user.getPhoneNumber());  // Set the phone number as the subject (standard claim)
        claims.put("userId", user.getId());    // Add custom claim for user ID
//        claims.put("username", user.getNickname()); // Add custom claim for username

        Date now = new Date();
        Date validity = new Date(now.getTime() + validityInMilliseconds);  // Token validity (1 hour)

        return Jwts.builder()
                .setClaims(claims)          // Set all claims (phone number + user ID + username)
                .setIssuedAt(now)           // Set the issued timestamp
                .setExpiration(validity)    // Set the expiration time
                .signWith(SignatureAlgorithm.HS256, signKey)        // Sign the token with the secret key
                .compact();                 // Build and return the compact JWT
    }

    // 验证 Token 并获取信息
    public String getPhoneNumberFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(signKey)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }
    //    public String getUsernameFromToken(String token) {
//        Claims claims = Jwts.parserBuilder()
//                .setSigningKey(signKey)
//                .build()
//                .parseClaimsJws(token)
//                .getBody();
//
//        return (String) claims.get("username");  // Extract the username claim
//    }
    public Long getUserIdFromToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(signKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
        // Extract and cast the userId to Long
        Object userIdObj = claims.get("userId");  // Extract the userId claim

        if (userIdObj instanceof Number) {
            return ((Number) userIdObj).longValue();  // Convert to long if it's a number
        } else {
            throw new IllegalArgumentException("Invalid userId type in token");
        }
    }

    // 检查 Token 是否有效
    public boolean isTokenValid(String token) {
        try {
            // Parse and validate the JWT token
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(signKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            // Check if required claims exist
            if (claims.getSubject() == null || claims.get("userId") == null) {
                return false;  // If any claim is missing, the token is invalid
            }

            // Check if the token has expired
            Date expiration = claims.getExpiration();
            if (expiration == null || expiration.before(new Date())) {
                return false;  // Token has expired
            }

            // If all checks pass, the token is valid
            return true;
        } catch (Exception e) {
            // If an exception occurs (e.g., invalid token format or signature), the token is invalid
            return false;
        }
    }
}