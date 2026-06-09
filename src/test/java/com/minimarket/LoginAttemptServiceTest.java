package com.minimarket;

import com.minimarket.repository.UsuarioRepository;
import com.minimarket.security.service.LoginAttemptService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LoginAttemptServiceTest {

    private static final String TEST_USER = "cliente1";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LoginAttemptService loginAttemptService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @BeforeEach
    void resetCliente1() {
        loginAttemptService.loginSucceeded(TEST_USER);
        usuarioRepository.findByUsername(TEST_USER).ifPresent(u -> {
            u.setFailedLoginAttempts(0);
            u.setAccountLocked(false);
            u.setLockedUntil(null);
            usuarioRepository.save(u);
        });
    }

    @Test
    void cincoIntentosFallidos_sextoRetorna429() throws Exception {
        String body = "{\"username\":\"cliente1\",\"password\":\"wrong\"}";
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isUnauthorized());
        }
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isTooManyRequests());
    }
}
