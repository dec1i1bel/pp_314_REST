package ru.kata.spring.boot_security.demo.configs;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;

@Component
public class SuccessUserHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        Set<String> roles = AuthorityUtils.authorityListToSet(authentication.getAuthorities());
        String ctx = request.getContextPath();

        if (roles.contains("ROLE_ADMIN")) {
            response.sendRedirect(ctx + "/admin");
        } else if (roles.contains("ROLE_USER")) {
            response.sendRedirect(ctx + "/user");
        } else {
            // Без роли: аутентификацию не оставляем, возвращаем на форму входа. Иначе пользователь без роли остаётся аутентифицированным и благодаря anyRequest().authenticated() проходит на любые страницы, не закрытые ролями
            new SecurityContextLogoutHandler().logout(request, response, authentication);
            response.sendRedirect(ctx + "/login");
        }
    }
}