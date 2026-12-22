package com.bebrample.diva.user;

import com.bebrample.diva.channel.Channel;
import com.bebrample.diva.channel.ChannelRepository;
import com.bebrample.diva.channel.ChannelResponse;
import com.bebrample.diva.common.exception.DuplicateResourcesException;
import com.bebrample.diva.common.exception.NotEnoughAuthoritiesException;
import com.bebrample.diva.common.exception.ResourcesNotFoundException;
import com.bebrample.diva.invite.Invite;
import com.bebrample.diva.invite.InviteRepository;
import com.bebrample.diva.message.MessageRepository;
import com.bebrample.diva.server.Server;
import com.bebrample.diva.server.ServerRepository;
import com.bebrample.diva.servermember.Authority;
import com.bebrample.diva.servermember.ServerMember;
import com.bebrample.diva.servermember.ServerMemberRepository;
import com.bebrample.diva.user.dto.UserResponse;
import com.bebrample.diva.user.dto.UserServers;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final ServerMemberRepository serverMemberRepository;

    public UserResponse findByUsername(String username){
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourcesNotFoundException("Username not found"));
        return UserResponse.builder()
                .email(user.getMail())
                .nickname(user.getNickname())
                .username(user.getUsername())
                .build();
    }

    public UserResponse findById(Long id){
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourcesNotFoundException("Username not found"));
        return UserResponse.builder()
                .email(user.getMail())
                .nickname(user.getNickname())
                .username(user.getUsername())
                .build();
    }

    public UserServers getUserServers(Long userId){
        List<ServerMember> serverMemberList = serverMemberRepository.findAllByMemberId(userId);
        return new UserServers(userId, serverMemberList.stream()
                .map(item -> item.getServer().getId()).toList());
    }



}
