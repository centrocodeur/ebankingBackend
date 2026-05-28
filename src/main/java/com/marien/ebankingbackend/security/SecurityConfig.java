package com.marien.ebankingbackend.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.crypto.spec.SecretKeySpec;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = false)
public class SecurityConfig {


    @Value("${jwt.secret}")
    private String secretKey;

      @Bean
      public InMemoryUserDetailsManager inMemoryUserDetailsManager(){
          PasswordEncoder passwordEncoder = passwordEncoder();

          return new InMemoryUserDetailsManager(
                  User.withUsername("user1").password(passwordEncoder.encode("1234")).authorities("USER").build(),
                  User.withUsername("admin").password(passwordEncoder.encode("1234")).authorities("USER", "ADMIN").build()
          );
      }


      @Bean
      public PasswordEncoder passwordEncoder(){
          return new BCryptPasswordEncoder();
      }

      @Bean
     public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity){
          return httpSecurity
                  .sessionManagement(sm ->sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                  .csrf(csrf->csrf.disable())
                  .cors(Customizer.withDefaults())
                  .authorizeHttpRequests(ar->ar.requestMatchers("/auth/login/**").permitAll())
                  .authorizeHttpRequests(ar->ar.anyRequest().authenticated())
                  //.httpBasic(Customizer.withDefaults())
                  .oauth2ResourceServer(oa->oa.jwt(Customizer.withDefaults()))
                  .build();
      }



      @Bean
     public JwtEncoder jwtEncoder(){
         // String secretKey= "f81a83a8df17e88ba3e2c84491530dcb23f913f62fea6ef1da2be2e4491291cf";
          return new NimbusJwtEncoder(new ImmutableSecret<>(secretKey.getBytes()));
      }


      @Bean
   public JwtDecoder jwtDecoder(){
          //String secretKey= "f81a83a8df17e88ba3e2c84491530dcb23f913f62fea6ef1da2be2e4491291cf"; // 64 octets

          SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey.getBytes(), "RSA");
          return NimbusJwtDecoder.withSecretKey(secretKeySpec).macAlgorithm(MacAlgorithm.HS512).build();
      }


      @Bean
      public AuthenticationManager authenticationManager(UserDetailsService userDetailsService){
          DaoAuthenticationProvider daoAuthenticationProvider= new DaoAuthenticationProvider(userDetailsService);
          daoAuthenticationProvider.setPasswordEncoder(passwordEncoder());
          //daoAuthenticationProvider.setUs

          return new ProviderManager(daoAuthenticationProvider);

      }


      @Bean
      CorsConfigurationSource corsConfigurationSource(){
          CorsConfiguration corsConfiguration= new CorsConfiguration();
          corsConfiguration.addAllowedOrigin("*");
          corsConfiguration.addAllowedHeader("*");
          corsConfiguration.addAllowedMethod("*");
          //corsConfiguration.setExposedHeaders(List.of("x-auth-token"));
          UrlBasedCorsConfigurationSource source= new UrlBasedCorsConfigurationSource();
          source.registerCorsConfiguration("/**", corsConfiguration);

          return source;
      }



}
