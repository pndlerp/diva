package com.bebrample.diva.channel;

import com.bebrample.diva.common.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ChannelController {

    private final ChannelService channelService;
    @GetMapping("/servers/{serverId}/channels")
    public List<ChannelResponse> getChannels(@AuthenticationPrincipal CustomUserDetails userDetails,
                                             @PathVariable Long serverId){
        return channelService.getUserChannels(userDetails.getId(), serverId);
    }

    @PostMapping("/servers/{serverId}/channels/create")
    public void createChannel(@AuthenticationPrincipal CustomUserDetails userDetails,
                              @PathVariable Long serverId,
                              @RequestBody String name){
        channelService.createChannel(userDetails.getId(), serverId, name);
    }
}
