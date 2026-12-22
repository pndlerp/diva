package com.bebrample.diva.server;

import com.bebrample.diva.common.security.CustomUserDetails;
import com.bebrample.diva.servermember.ServerMembersResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/servers")
@RequiredArgsConstructor
public class ServerController {
    private final ServerService serverService;
    @GetMapping("/{serverId}/users")
    public ServerMembersResponse getAllUsersFromServer(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                       @PathVariable Long serverId){
        return serverService.getUsersByServer(userDetails.getId(), serverId);
    }

    @PostMapping("")
    public Server createServer(@AuthenticationPrincipal CustomUserDetails userDetails,
                               @RequestBody String name){
        return serverService.createServer(userDetails.getId(), name);
    }



    @DeleteMapping("/{serverId}")
    public void deleteServer(@AuthenticationPrincipal CustomUserDetails userDetails,
                             @PathVariable Long serverId){
        serverService.deleteServer(userDetails.getId(), serverId);
    }

}
