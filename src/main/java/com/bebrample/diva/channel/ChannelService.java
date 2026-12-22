package com.bebrample.diva.channel;

import com.bebrample.diva.common.exception.NotEnoughAuthoritiesException;
import com.bebrample.diva.server.Server;
import com.bebrample.diva.servermember.ServerMemberService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChannelService {

    private final ServerMemberService serverMemberService;
    private final ChannelRepository channelRepository;

    public List<ChannelResponse> getUserChannels(Long userId, Long serverId){
        if(serverMemberService.isNotMember(userId, serverId)) {
            throw new NotEnoughAuthoritiesException("You are not member of server");
        }
        List<Channel> channels = channelRepository.findAllByServerId(serverId);

        return channels.stream()
                .map(channel -> new ChannelResponse(
                        channel.getId(), channel.getName()))
                .toList();

    }

    @Transactional
    public void createChannel(Long userId, Long serverId, String name) {
        if(serverMemberService.isNotOwner(userId, serverId)) {
            throw new NotEnoughAuthoritiesException("Not enough authorities");
        }
        Server server = new Server(name);
        Channel channel = new Channel(server, name);
        channelRepository.save(channel);

    }
}
