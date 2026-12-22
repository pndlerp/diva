package com.bebrample.diva.invite;

import com.bebrample.diva.common.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class InviteController {

    private final InviteService inviteService;

    @PostMapping("/invite/{link}")
    public void joinByCode(@AuthenticationPrincipal CustomUserDetails user, @PathVariable String link){
        inviteService.joinByInviteCode(user.getId(), link);
    }

    @GetMapping("/servers/{serverId}/invites")
    public List<String> getInvites(@AuthenticationPrincipal CustomUserDetails userDetails,
                                   @PathVariable Long serverId){
        return inviteService.getInviteCodes(userDetails.getId(), serverId);
    }

    @PostMapping("/servers/{serverId}/invites")
    public String createInviteCode(@AuthenticationPrincipal CustomUserDetails userDetails,
                                   @PathVariable Long serverId){
        return inviteService.createInviteCode(userDetails.getId(), serverId);
    }
}
