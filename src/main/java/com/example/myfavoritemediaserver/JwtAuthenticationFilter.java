package com.example.myfavoritemediaserver;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    @Autowired
    private JwtTokenProvider tokenProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        /*System.out.println("internal filter hit");
        System.out.println("request: "+ request.getRequestURI());*/
        String header = request.getHeader("Authorization");
        //System.out.println("header: "+ header);

        if(header != null && header.startsWith("Bearer ")){
            String token = header.substring(7);
            try{
                Claims claims = tokenProvider.getClaimsFromToken(token);
                Boolean isGuest = claims.get("isGuest", Boolean.class);
                //System.out.println("isGuest: "+ isGuest);
                UsernamePasswordAuthenticationToken auth;

                if(Boolean.TRUE.equals(isGuest)){
                    auth = new UsernamePasswordAuthenticationToken("guest", null, Collections.emptyList());
                }
                else{
                    /*System.out.println("not a guest, printing claims below");
                    System.out.println(claims);
                    System.out.println("userId claim: " + claims.get("userId", Long.class) + ". Now printing the class of userId claim");
                    System.out.println(claims.get("userId").getClass());*/
                    Long userId = claims.get("userId", Long.class);
                    //System.out.println("user id: " + userId);
                    auth = new UsernamePasswordAuthenticationToken(userId, null, Collections.singleton(new SimpleGrantedAuthority("ROLE_USER")));
                }
                //System.out.println("auth: " + auth);
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
            catch(Exception e){
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid JWT Token");
            }
        }
        filterChain.doFilter(request, response);
    }
}
