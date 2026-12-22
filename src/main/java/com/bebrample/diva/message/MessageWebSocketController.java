package com.bebrample.diva.message;

import com.bebrample.diva.common.security.CustomUserDetails;
import com.bebrample.diva.message.dto.EventType;
import com.bebrample.diva.message.dto.MessageRequest;
import com.bebrample.diva.message.dto.MessageResponse;
import com.bebrample.diva.message.dto.WebSocketEvent;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class MessageWebSocketController {

    private final MessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;
    @MessageMapping("/{channelId}/message.send")
    public void sendMessageToChannel(Principal principal, //@AuthenticationPrincipal CustomUserDetails user,
                            @Valid @Payload MessageRequest messageRequest, @DestinationVariable Long channelId){
       CustomUserDetails user = checkAndReturnUserDetails(principal);

        MessageResponse response = messageService.sendMessageToChannel(
                user.getId(),
                messageRequest.text(),
                channelId);
        messagingTemplate.convertAndSend("/topic/channels/" + channelId,
                new WebSocketEvent<>(EventType.MESSAGE_SEND, response));
    }

    @MessageMapping("/{channelId}/messages/{messageId}/delete")
    public void deleteMessage(Principal principal, @DestinationVariable Long messageId, @DestinationVariable Long channelId){
        CustomUserDetails user = checkAndReturnUserDetails(principal);
        messageService.deleteMessage(user.getId(),messageId, channelId);

        messagingTemplate.convertAndSend("/topic/channels/" + channelId,
                new WebSocketEvent<>(EventType.MESSAGE_DELETED, messageId));
    }

    @MessageMapping("/{channelId}/messages/{messageId}/change")
    public void editMessage(Principal principal, @DestinationVariable Long messageId,
                            @DestinationVariable Long channelId, @Payload MessageRequest messageRequest){
        CustomUserDetails user = checkAndReturnUserDetails(principal);

        MessageResponse message = messageService.editMessage(user.getId(), messageId, channelId, messageRequest.text());
        messagingTemplate.convertAndSend("/topic/channels/" + channelId,
                new WebSocketEvent<>(EventType.MESSAGE_CHANGED, message));
    }

    private CustomUserDetails checkAndReturnUserDetails(Principal principal) {
        Authentication authentication = (Authentication) principal;

        if (!(authentication.getPrincipal() instanceof CustomUserDetails)) {
            throw new RuntimeException(
                    "I dont know why, but principal is not a CustomUserDetails"
            );
        }
        return (CustomUserDetails) authentication.getPrincipal();
    }
}
