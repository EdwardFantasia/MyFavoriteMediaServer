package com.example.myfavoritemediaserver;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import javax.crypto.SecretKey;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.SignatureAlgorithm;
import java.security.Key;
import java.util.Date;

@Component
public class JwtTokenProvider {
    private final SecretKey key;
    private final long jwtExpMs; //24 hrs

    public JwtTokenProvider(
            @Value("${jwt.secret}") String secretKeyString,
            @Value("${jwt.exp}") long jwtExp
    ){
        System.out.println("exp: " + jwtExp);
        System.out.println("secret: " + secretKeyString);
        byte[] keyBytes = Decoders.BASE64.decode(secretKeyString);
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.jwtExpMs = jwtExp;
    }

    public String generateUserToken(Long uid){
        return Jwts.builder()
                .claim("userId", uid)
                .audience().add("frontend").and()
                .issuer("MyFavoriteMedia")
                .claim("isGuest", false)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + this.jwtExpMs))
                .signWith(key)
                .compact();
    }

    public String generateGuestToken(){
        return Jwts.builder()
                .subject(null)
                .audience().add("frontend").and()
                .issuer("MyFavoriteMedia")
                .claim("userId", null)
                .claim("isGuest", true)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + this.jwtExpMs))
                .signWith(key)
                .compact();
    }

    public Claims getClaimsFromToken(String token){
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}
