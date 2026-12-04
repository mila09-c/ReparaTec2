package com.example.reparatec2.security;

import com.example.reparatec2.models.Usuario;
import com.example.reparatec2.services.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final AuthService authService;

    public AuthInterceptor(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        Usuario usuario = authService.validarYRecuperarUsuario(request.getHeader(HttpHeaders.AUTHORIZATION));
        request.setAttribute("usuarioAutenticado", usuario);
        request.setAttribute("usuarioId", usuario.getId());
        request.setAttribute("usuarioRol", usuario.getRol());
        return true;
    }
}