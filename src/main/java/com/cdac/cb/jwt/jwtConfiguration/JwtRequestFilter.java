package com.cdac.cb.jwt.jwtConfiguration;

import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.cdac.cb.jwt.service.JwtService;
import com.cdac.cb.jwt.util.JwtUtil;

//import com.codebook.jwt.service.JwtService;
//import com.codebook.jwt.util.JwtUtil;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
    		FilterChain filterChain) throws ServletException, IOException {

        final String requestTokenHeader = request.getHeader("Authorization");

        String username = null;
        String jwtToken = null;
        
        
        // extracting JWT Token From incoming "Authorization" key and checking 
        // if the token starts with 'Bearer ' also 
        // if the token is expired
        if (requestTokenHeader != null && requestTokenHeader.startsWith("Bearer ")) {
            	
        	jwtToken = requestTokenHeader.substring(7);
            
        	try {
                username = jwtUtil.getUsernameFromToken(jwtToken);
                
            } catch (IllegalArgumentException e) {
                System.out.println("Unable to get JWT Token");
                
            } catch (ExpiredJwtException e) {
                System.out.println("JWT Token has expired");
            }
        } else {
        	//System.out.print("......token = "+requestTokenHeader);//AVK
            //System.out.println("JWT token does not start with Bearer");//AVK
        }
        
        
        
        
        
        // extracting user's details from user table by using loadUserByUsername()
        // inside this we just extract whole data about the particular user 
        // now the 'loadUserByUsername()' return UserDetails object so 
        // we parse the normal 'user' object with the 'UserDetails' object 
        // this is done because we have to call 'validateToken()' inside 'JwtUtil' class
        // that function takes 'UserDetails' object as parameter
        // in short all the above steps to just call 'isValidateToken()' that is inside 'JwtUtil'
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            UserDetails userDetails = jwtService.loadUserByUsername(username);

            if (jwtUtil.validateToken(jwtToken, userDetails)) {
            	
            	// below given functions are inbuilt functions...
            	
                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = 
                		new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                // the below line accepts one parameter 'requests' that we have recieved from front-end 
                usernamePasswordAuthenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                
                SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
            }
            
            
        }
        
        
//        once the token is validated or passes through all above conditions it allows
//		  access by sending 'request' and 'response' to 'doFilter()' method        
        filterChain.doFilter(request, response);

        
        
        
        
    }

    
    
    
    
}


