package com.example.ticketing.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger UI가 JWT를 붙여 보낼 수 있도록 인증 방식을 문서에 선언한다.
 *
 * <p>이 설정이 없으면 문서에 {@code securitySchemes}가 비어 UI에 Authorize 버튼이
 * 생기지 않는다. 그러면 인증이 필요한 엔드포인트는 화면에서 실행할 수 없다.</p>
 *
 * <p>{@code addSecurityItem}은 모든 엔드포인트에 이 인증을 적용한다는 선언이다.
 * 회원가입과 로그인은 토큰이 필요 없지만 헤더가 함께 가도 무해하다. 엔드포인트마다
 * 다르게 두려면 컨트롤러 메서드에 {@code @SecurityRequirement}를 붙인다.</p>
 */
@Configuration
public class OpenApiConfig {

    private static final String SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI openAPI() {
        SecurityScheme bearer = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");

        return new OpenAPI()
                .info(new Info()
                        .title("Ticketing API")
                        .version("v1")
                        .description("공연 예매 시스템 API"))
                .components(new Components().addSecuritySchemes(SCHEME_NAME, bearer))
                .addSecurityItem(new SecurityRequirement().addList(SCHEME_NAME));
    }
}
