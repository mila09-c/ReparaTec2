package com.example.reparatec2.services;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.reparatec2.dto.LoginRequest;
import com.example.reparatec2.dto.LoginResponse;
import com.example.reparatec2.dto.RegistroRequest;
import com.example.reparatec2.dto.UsuarioResponse;
import com.example.reparatec2.models.Usuario;
import com.example.reparatec2.repositories.UsuarioRepository;
import com.example.reparatec2.security.JwtService;
import com.example.reparatec2.security.Roles;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public UsuarioResponse registrar(RegistroRequest request) {
        String correoNormalizado = request.email().trim().toLowerCase();
        String nombreLimpio = request.name().trim();
        String rolElegido = (request.role() == null || request.role().isBlank())
                ? Roles.POR_DEFECTO
                : request.role().trim().toLowerCase();

        if (rolElegido.equals(Roles.ADMIN)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No se puede registrar una cuenta de admin");
        }

        if (usuarioRepository.existeCorreo(correoNormalizado)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya esta registrado");
        }

        String hash = passwordEncoder.encode(request.password());
        int idGenerado = usuarioRepository.crear(nombreLimpio, correoNormalizado, hash, rolElegido);

        Usuario creado = usuarioRepository.buscarPorId(idGenerado)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo recuperar el usuario creado"));

        return UsuarioResponse.from(creado);
    }

    public LoginResponse login(LoginRequest request) {
        String correoNormalizado = request.email().trim().toLowerCase();

        Usuario usuario = usuarioRepository.buscarPorCorreo(correoNormalizado)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Credenciales invalidas"));

        if (!"activo".equalsIgnoreCase(usuario.getEstado())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La cuenta no esta activa");
        }

        if (!passwordEncoder.matches(request.password(), usuario.getContrasenaHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales invalidas");
        }

        String rolPedido = request.role();
        if (rolPedido != null && !rolPedido.isBlank() && !rolPedido.trim().equalsIgnoreCase(usuario.getRol())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Esta cuenta no tiene el rol " + rolPedido.trim());
        }

        String token = jwtService.generarToken(usuario);

        return new LoginResponse(
                token,
                UsuarioResponse.from(usuario)
        );
    }

    public Usuario validarYRecuperarUsuario(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token Bearer requerido");
        }

        String token = authorizationHeader.substring(7).trim();
        if (token.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token vacio");
        }

        DecodedJWT decoded;
        try {
            decoded = jwtService.verificarToken(token);
        } catch (JWTVerificationException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token invalido o expirado");
        }

        int usuarioId;
        try {
            usuarioId = Integer.parseInt(decoded.getSubject());
        } catch (NumberFormatException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token con sujeto invalido");
        }

        Usuario usuario = usuarioRepository.buscarPorId(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));

        if (!"activo".equalsIgnoreCase(usuario.getEstado())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La cuenta no esta activa");
        }

        return usuario;
    }

    public UsuarioResponse obtenerUsuarioActual(String authorizationHeader) {
        return UsuarioResponse.from(validarYRecuperarUsuario(authorizationHeader));
    }
}