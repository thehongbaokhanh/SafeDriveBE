package com.project.safedrive.config.security;

import com.project.safedrive.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtUtil jwtUtil;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        log.info("🎯 OAuth2LoginSuccessHandler called!");

        CustomOAuth2User oAuth2User = (CustomOAuth2User) authentication.getPrincipal();
        User user = oAuth2User.getUser();

        log.info("👤 User: {}", user.getEmail());

        // Tạo JWT token
        String token = jwtUtil.generateToken(user.getEmail());
        String refreshToken = jwtUtil.generateRefreshToken(user.getEmail());

        // Encode các params
        String encodedFullName = URLEncoder.encode(user.getFullName() != null ? user.getFullName() : "", StandardCharsets.UTF_8);

        // Redirect về React login page với params
        StringBuilder targetUrl = new StringBuilder(frontendUrl + "/login?oauth2_success=true");
        targetUrl.append("&token=").append(token);
        targetUrl.append("&refreshToken=").append(refreshToken);
        targetUrl.append("&userId=").append(user.getId());
        targetUrl.append("&fullName=").append(encodedFullName);
        targetUrl.append("&email=").append(user.getEmail());
        targetUrl.append("&role=").append(user.getRole().name());

        // Thêm phone nếu có
        if (user.getPhone() != null) {
            targetUrl.append("&phone=").append(user.getPhone());
        }

        // Thêm avatar nếu có
        if (user.getAvatarUrl() != null) {
            String encodedAvatar = URLEncoder.encode(user.getAvatarUrl(), StandardCharsets.UTF_8);
            targetUrl.append("&avatarUrl=").append(encodedAvatar);
        }

        log.info("🔀 Redirecting to: {}", targetUrl.toString());

        response.sendRedirect(targetUrl.toString());
    }
}