package com.bebrample.diva.servermember;

import com.bebrample.diva.common.exception.NotEnoughAuthoritiesException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ServerMemberService {

    private final ServerMemberRepository serverMemberRepository;
    public boolean isNotMember(Long userId, Long serverId){
        return !serverMemberRepository.existsByMemberIdAndServerId(userId, serverId);
    }

    public boolean isNotOwner(Long userId, Long serverId){
        ServerMember serverMember = serverMemberRepository
                .findServerMemberByMemberIdAndServerId(userId, serverId)
                .orElseThrow(() -> new NotEnoughAuthoritiesException("User is not in this server"));

        return !serverMember.getAuthority().equals(Authority.OWNER);
    }
}
