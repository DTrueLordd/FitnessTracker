package org.example.sport_app.Security;

import org.example.sport_app.Controller.AnonymousSessionController;
import org.example.sport_app.Controller.AuthController;
import org.example.sport_app.Controller.UserController;
import org.example.sport_app.Controller.WorkoutController;
import org.example.sport_app.DTO.Response.AnonymousSessionResponse;
import org.example.sport_app.DTO.Response.FullWorkoutResponse;
import org.example.sport_app.Enum.UserRole;
import org.example.sport_app.Exception.GlobalExceptionHandler;
import org.example.sport_app.JWT.JwtAuthenticationFilter;
import org.example.sport_app.JWT.JwtUtils;
import org.example.sport_app.Service.AnonymousSessionService;
import org.example.sport_app.Service.AuthService;
import org.example.sport_app.Service.UserService;
import org.example.sport_app.Service.WorkoutService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        AnonymousSessionController.class,
        AuthController.class,
        UserController.class,
        WorkoutController.class
})
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, JwtUtils.class, GlobalExceptionHandler.class})
@TestPropertySource(properties = {
        "app.jwt.secret=mySuperSecretKeyThatIsAtLeast256BitsLong!",
        "app.jwt.anonymous-expiration=3600000",
        "app.jwt.user-expiration=86400000"
})
class SecurityAndValidationWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtils jwtUtils;

    @MockitoBean
    private AnonymousSessionService anonymousSessionService;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private WorkoutService workoutService;

    @Test
    void createAnonymousSessionIsPublicAndReturns201() throws Exception {
        when(anonymousSessionService.createAnonymousSession())
                .thenReturn(new AnonymousSessionResponse("jwt", UUID.randomUUID().toString(), "ok"));

        mockMvc.perform(post("/api/v1/anon/session"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("jwt"));
    }

    @Test
    void workoutsEndpointRequiresAuthenticationAndReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/workouts"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void convertEndpointAllowsTempUserAndForbidsFullUser() throws Exception {
        UUID tempId = UUID.randomUUID();
        String tempToken = jwtUtils.generateAnonymousToken(tempId);
        String fullToken = jwtUtils.generateUserToken(UUID.randomUUID(), UserRole.ROLE_USER);

        when(userService.convertToFullUser(eq(tempId), any()))
                .thenReturn(Map.of("token", "new-jwt", "message", "ok"));

        String body = """
                {"email":"user@example.com","password":"password123"}""";

        mockMvc.perform(post("/api/v1/user/convert")
                        .header("Authorization", "Bearer " + tempToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("new-jwt"));

        mockMvc.perform(post("/api/v1/user/convert")
                        .header("Authorization", "Bearer " + fullToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void loginRejectsInvalidEmailAndEmptyPasswordWithProblemDetail400() throws Exception {
        String invalidBody = """
                {"email":"not-an-email","password":""}""";

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void accessDeniedFromServiceReturns403ProblemDetail() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID workoutId = UUID.randomUUID();
        String token = jwtUtils.generateUserToken(userId, UserRole.ROLE_USER);

        when(workoutService.getWorkoutDetails(workoutId))
                .thenThrow(new AccessDeniedException("Access Denied"));

        mockMvc.perform(get("/api/v1/workouts/{uuid}", workoutId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Forbidden"));
    }
}

