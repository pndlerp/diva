package com.bebrample.diva.user;

import com.bebrample.diva.channel.ChannelResponse;
import com.bebrample.diva.common.security.CustomUserDetails;
import com.bebrample.diva.user.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public UserResponse getMe(@AuthenticationPrincipal CustomUserDetails user){
        return userService.findById(user.getId());
    }

//    @PostMapping("/message/send")
//    public ResponseEntity<Void> sendMessage(@AuthenticationPrincipal CustomUserDetails user,
//                                            @Valid @RequestBody MessageRequest message){
//        userService.sendMessage(user.getId(), message.text(), message.channelId());
//        return ResponseEntity.ok().build();
//    }

    @GetMapping("/servers")
    public UserServers getUserServers(@AuthenticationPrincipal CustomUserDetails user){
        return userService.getUserServers(user.getId());
    }
}
