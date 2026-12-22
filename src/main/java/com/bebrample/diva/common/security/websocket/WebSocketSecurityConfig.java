package com.bebrample.diva.common.security.websocket;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.socket.EnableWebSocketSecurity;
import org.springframework.security.messaging.access.intercept
        .MessageMatcherDelegatingAuthorizationManager;

@Configuration
@EnableWebSocketSecurity
@RequiredArgsConstructor
public class WebSocketSecurityConfig {

    private final ChannelAuthorizationManager channelAuthorizationManager;

    @Bean
    AuthorizationManager<Message<?>> messageAuthorizationManager(
            MessageMatcherDelegatingAuthorizationManager.Builder messages){

        messages
                .nullDestMatcher().authenticated()
                .simpDestMatchers("/app/**").authenticated()
                .simpSubscribeDestMatchers("/user/**").authenticated()

                .simpSubscribeDestMatchers("/topic/channels/**")
                .access((authentication, message) ->
                        new AuthorizationDecision(channelAuthorizationManager
                                .canSubscribe(authentication.get(), message.getMessage())))

                .simpSubscribeDestMatchers("/topic/**").authenticated()
                .simpTypeMatchers(SimpMessageType.DISCONNECT).permitAll()
                .anyMessage().denyAll();

        return messages.build();
    }

}
