package com.bebrample.diva.invite;

import com.bebrample.diva.common.exception.DuplicateResourcesException;
import com.bebrample.diva.common.exception.NotEnoughAuthoritiesException;
import com.bebrample.diva.common.exception.ResourcesNotFoundException;
import com.bebrample.diva.server.Server;
import com.bebrample.diva.server.ServerRepository;
import com.bebrample.diva.servermember.Authority;
import com.bebrample.diva.servermember.ServerMember;
import com.bebrample.diva.servermember.ServerMemberRepository;
import com.bebrample.diva.servermember.ServerMemberService;
import com.bebrample.diva.user.User;
import com.bebrample.diva.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InviteService {

    private final InviteRepository inviteRepository;
    private final UserRepository userRepository;
    private final ServerMemberRepository serverMemberRepository;
    private final ServerRepository serverRepository;
    private final ServerMemberService serverMemberService;

    @Transactional
    public void joinByInviteCode(Long userId, String link){
        Invite invite = inviteRepository.findByLink(link)
                .orElseThrow( () -> new ResourcesNotFoundException("Invite link is no longer accessible"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourcesNotFoundException("User not found"));
        Server server = serverRepository.findById(invite.getServer().getId())
                .orElseThrow(() -> new ResourcesNotFoundException("Server not found"));

        if(serverMemberRepository.existsByMemberIdAndServerId(userId, server.getId())){
            throw new DuplicateResourcesException("You already joined to this server");
        }
        ServerMember serverMember = new ServerMember(user, server, Authority.MEMBER);

        serverMemberRepository.save(serverMember);
    }

    public List<String> getInviteCodes(Long userId, Long serverId){
        if(serverMemberService.isNotOwner(userId, serverId)) {
            throw new NotEnoughAuthoritiesException("You dont have access to this operation");
        }
        List<Invite> invites = inviteRepository.findByServerId(serverId);

        return invites
                .stream()
                .map(Invite::getLink)
                .toList();
    }

    public String createInviteCode(Long userId, Long serverId){
        if(serverMemberService.isNotMember(userId, serverId)){
            throw new NotEnoughAuthoritiesException("You dont have access to this operation");
        }
        Server server = serverRepository.findById(serverId)
                .orElseThrow(() -> new ResourcesNotFoundException("Server not found"));
        Invite invite = null;
        boolean unique = false;
        while(!unique){
            invite = new Invite(server);
            unique = !(inviteRepository.existsByLink(invite.getLink()));
        }
        inviteRepository.save(invite);
        return invite.getLink();
    }
}
