package com.bebrample.diva.common.security.websocket;

import com.bebrample.diva.channel.Channel;
import com.bebrample.diva.channel.ChannelRepository;
import com.bebrample.diva.common.security.CustomUserDetails;
import com.bebrample.diva.servermember.ServerMemberRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationResult;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChannelAuthorizationManager {

    private final ChannelRepository channelRepository;
    private final ServerMemberRepository serverMemberRepository;

    public boolean canSubscribe(
            Authentication auth,
            Message<?> object) {


        if(auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken){
            return false;
        }

        String destination = SimpMessageHeaderAccessor.getDestination(object.getHeaders());

        if(destination == null){
            return false;
        }
        //TODO: verify variable type
        Long channelId = Long.valueOf(destination.substring("/topic/channels/".length()));

        Channel channel = channelRepository.findById(channelId)
                .orElse(null);

        if(channel == null){
            return false;
        }

        CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();

        return serverMemberRepository
                .existsByMemberIdAndServerId(user.getId(), channel.getServer().getId());
    }
}
