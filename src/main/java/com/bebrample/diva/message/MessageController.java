package com.bebrample.diva.message;

import com.bebrample.diva.common.security.CustomUserDetails;
import com.bebrample.diva.message.dto.MessageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Slice;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @GetMapping("/channels/{channelId}/messages/")
    public Slice<MessageResponse> getMessagesByChannel(@AuthenticationPrincipal CustomUserDetails user,
                                                       @PathVariable Long channelId,
                                                       @RequestParam(required = false) Long cursorId){
        return messageService.getChannelMessages(user.getId(), channelId, cursorId);
    }
}
