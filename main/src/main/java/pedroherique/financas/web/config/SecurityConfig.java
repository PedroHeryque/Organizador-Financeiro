package pedroherique.financas.web.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configuração de segurança da API.
 *
 * CSRF é desativado propositalmente: essa proteção existe para aplicações
 * que usam sessão de navegador com cookies (formulários HTML tradicionais).
 * Nossa API é stateless e usa Basic Auth em cada requisição — não há sessão
 * para um ataque CSRF explorar, então a proteção não se aplica e só bloquearia
 * requisições legítimas de ferramentas como Postman ou um front-end via fetch/axios.
 *
 * CORS é restrito às origens que você realmente vai usar (ex.: o front-end da
 * Fase 2, quando existir). Sem essa restrição, qualquer site na internet
 * poderia tentar chamar essa API a partir do navegador de quem estiver logado.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuracao = new CorsConfiguration();

        // Ajuste essa lista para as origens reais do seu front-end quando ele existir.
        // Por enquanto, cobre desenvolvimento local em portas comuns de front-end.
        configuracao.setAllowedOrigins(List.of(
                "http://localhost:3000",
                "http://localhost:5173",
                "http://127.0.0.1:5500",
                "http://localhost:5500"
        ));
        configuracao.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuracao.setAllowedHeaders(List.of("*"));
        configuracao.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuracao);
        return source;
    }
}