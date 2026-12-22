package com.bebrample.diva.server;

import com.bebrample.diva.channel.Channel;
import com.bebrample.diva.channel.ChannelRepository;
import com.bebrample.diva.common.exception.NotEnoughAuthoritiesException;
import com.bebrample.diva.common.exception.ResourcesNotFoundException;
import com.bebrample.diva.invite.Invite;
import com.bebrample.diva.invite.InviteRepository;
import com.bebrample.diva.message.MessageRepository;
import com.bebrample.diva.servermember.*;
import com.bebrample.diva.user.User;
import com.bebrample.diva.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServerService {

    private final ServerRepository serverRepository;
    private final ChannelRepository channelRepository;
    private final UserRepository userRepository;
    private final ServerMemberRepository serverMemberRepository;
    private final InviteRepository inviteRepository;
    private final MessageRepository messageRepository;
    private final ServerMemberService serverMemberService;
    @Transactional
    public Server createServer(Long userId, String serverName){
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourcesNotFoundException("User not found"));

        Server server =  new Server(serverName);
        Channel channel = new Channel(server, "general");
        ServerMember serverMember = new ServerMember(user, server, Authority.OWNER);

        serverRepository.save(server);
        channelRepository.save(channel);
        serverMemberRepository.save(serverMember);

        return server;
    }

    @Transactional
    public void deleteServer(Long userId, Long serverId){
        if(serverMemberService.isNotOwner(userId, serverId)) {
            throw new NotEnoughAuthoritiesException("Not enough authorities");
        }
        messageRepository.deleteAllByChannelServerId(serverId);
        inviteRepository.deleteAllByServerId(serverId);
        serverMemberRepository.deleteAllByServerId(serverId);
        channelRepository.deleteAllByServerId(serverId);
        serverRepository.deleteById(serverId);
    }

    public ServerMembersResponse getUsersByServer(Long userId, Long serverId){
        if(serverMemberService.isNotMember(userId, serverId)){
            throw new NotEnoughAuthoritiesException("You dont have access to this operation");
        }
        List<ServerMember> serverMembers = serverMemberRepository.findAllByServerId(serverId);
        return new ServerMembersResponse(serverId,
                serverMembers.stream().map(user -> user.getMember().getId()).toList());
    }
}
