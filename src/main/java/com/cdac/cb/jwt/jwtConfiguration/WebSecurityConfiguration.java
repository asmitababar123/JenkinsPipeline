package com.cdac.cb.jwt.jwtConfiguration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

//import com.codebook.jwt.service.JwtService;

@SuppressWarnings("deprecation")
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
// the above annotations will take care of the role based authentication as we have multiple roles
public class WebSecurityConfiguration extends WebSecurityConfigurerAdapter {

    @Autowired
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Autowired
    private JwtRequestFilter jwtRequestFilter;


    @Autowired
    private UserDetailsService jwtService;

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Override
    protected void configure(HttpSecurity httpSecurity) throws Exception {
        httpSecurity.cors();
        httpSecurity.csrf().disable()
//                .authorizeRequests().antMatchers("/authenticate", "/registerNewUser").permitAll()
                .authorizeRequests().antMatchers("/verifyOtp","/registerNewUser","/login","/webSocketNotification",
                		"/viewReceivedRequestsAndAllFunctionalitiesWHandler",
                		"/viewReceivedRequestsForApprovedRevivalCodeGenerationWHandler",
                		"/emergencyOutageHomepageTableHandler",
                		"/trippingAndReclosureRequests",
                		"/pendingVoltageRegulationRequestsFromStakeholder",
                		"/viewTodaysIssuedCodesOprPageWSHandler","/misReportsHandler","/misLiveDashboardHandler",
                		"/fetchElementCodeRequestsFromSTWebSocketHandler").permitAll()
                // below line is added for User access only 
//                .antMatchers("/stakeholder").hasAuthority("User")
//                .antMatchers("/operator").hasAuthority("Stakeholder")
                .antMatchers("/operator/**").hasRole("Operator")
                .antMatchers("/admin/**").hasRole("Admin")
                .antMatchers(HttpHeaders.ALLOW).permitAll()
                .anyRequest().authenticated()
                .and()
                .exceptionHandling().authenticationEntryPoint(jwtAuthenticationEntryPoint)
                .and()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                // this statement is used, as we dont want to store any username or password in session
        ;

        httpSecurity.addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    
    
    // the jwtService is used to handle all the jwt related bussiness logic
    // it is created in jwt.Service package
    @Autowired
    public void configureGlobal(AuthenticationManagerBuilder authenticationManagerBuilder) throws Exception {
        authenticationManagerBuilder.userDetailsService(jwtService).passwordEncoder(passwordEncoder());
    }
}

