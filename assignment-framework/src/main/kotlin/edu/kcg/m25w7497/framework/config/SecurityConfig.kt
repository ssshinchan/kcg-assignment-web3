package edu.kcg.m25w7497.framework.config

import edu.kcg.m25w7497.framework.security.filter.JwtAuthenticationTokenFilter
import edu.kcg.m25w7497.framework.security.handle.AuthenticationEntryPointImpl
import edu.kcg.m25w7497.framework.security.handle.LogoutSuccessHandlerImpl
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Bean
import org.springframework.http.HttpMethod
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.security.web.authentication.logout.LogoutFilter
import org.springframework.web.filter.CorsFilter

/**
 * Spring Security configuration
 *
 */
@EnableGlobalMethodSecurity(prePostEnabled = true, securedEnabled = true)
class SecurityConfig : WebSecurityConfigurerAdapter() {
    /**
     * Custom user authentication logic
     */
    @Autowired
    private val userDetailsService: UserDetailsService? = null

    /**
     * Authentication failure handler
     */
    @Autowired
    private val unauthorizedHandler: AuthenticationEntryPointImpl? = null

    /**
     * Logout handler
     */
    @Autowired
    private val logoutSuccessHandler: LogoutSuccessHandlerImpl? = null

    /**
     * Token authentication filter
     */
    @Autowired
    private val authenticationTokenFilter: JwtAuthenticationTokenFilter? = null

    /**
     * CORS filter
     */
    @Autowired
    private val corsFilter: CorsFilter? = null

    /**
     * Solve unable to inject AuthenticationManager directly
     *
     * @return
     * @throws Exception
     */
    @Bean
    @Throws(Exception::class)
    override fun authenticationManagerBean(): AuthenticationManager? {
        return super.authenticationManagerBean()
    }

    /**
     * anyRequest          |   Match all request paths
     * access              |   Can access when SpringEl expression result is true
     * anonymous           |   Anonymous can access
     * denyAll             |   User cannot access
     * fullyAuthenticated  |   User fully authenticated can access (non remember-me auto login)
     * hasAnyAuthority     |   If has parameters representing permissions, any of them can access
     * hasAnyRole          |   If has parameters representing roles, any of them can access
     * hasAuthority        |   If has parameters representing permissions, that permission can access
     * hasIpAddress        |   If has parameters representing IP address, can access if user IP matches
     * hasRole             |   If has parameters representing roles, that role can access
     * permitAll           |   User can access arbitrarily
     * rememberMe          |   Allow users logged in via remember-me to access
     * authenticated       |   User can access after login
     */
    @Throws(Exception::class)
    override fun configure(httpSecurity: HttpSecurity) {
        httpSecurity // Disable CSRF because session is not used
            .csrf().disable() // Authentication failure handler
            .exceptionHandling().authenticationEntryPoint(unauthorizedHandler).and() // Based on token, so session is not needed
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and() // Filter requests
            .authorizeRequests() // Allow anonymous access for login and captchaImage
            .antMatchers("/login", "/captchaImage").anonymous()
            .antMatchers(
                HttpMethod.GET,
                "/*.html",
                "/**/*.html",
                "/**/*.css",
                "/**/*.js"
            ).permitAll()
            .antMatchers("/profile/**").anonymous()
            .antMatchers("/common/download**").anonymous()
            .antMatchers("/common/download/resource**").anonymous()
            .antMatchers("/swagger-ui.html").anonymous()
            .antMatchers("/swagger-resources/**").anonymous()
            .antMatchers("/webjars/**").anonymous()
            .antMatchers("/*/api-docs").anonymous()
            .antMatchers("/druid/**").anonymous() // All requests except above require authentication
            .anyRequest().authenticated()
            .and()
            .headers().frameOptions().disable()
        httpSecurity.logout().logoutUrl("/logout").logoutSuccessHandler(logoutSuccessHandler)
        // Add JWT filter
        httpSecurity.addFilterBefore(authenticationTokenFilter, UsernamePasswordAuthenticationFilter::class.java)
        // Add CORS filter
        httpSecurity.addFilterBefore(corsFilter, JwtAuthenticationTokenFilter::class.java)
        httpSecurity.addFilterBefore(corsFilter, LogoutFilter::class.java)
    }


    /**
     * Strong hash encryption implementation
     */
    @Bean
    fun bCryptPasswordEncoder(): BCryptPasswordEncoder {
        return BCryptPasswordEncoder()
    }

    /**
     * Authentication interface
     */
    @Throws(Exception::class)
    override fun configure(auth: AuthenticationManagerBuilder) {
        auth.userDetailsService<UserDetailsService?>(userDetailsService).passwordEncoder(bCryptPasswordEncoder())
    }
}
