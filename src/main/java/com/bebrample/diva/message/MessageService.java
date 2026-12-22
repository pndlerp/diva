package com.bebrample.diva.message;

import com.bebrample.diva.channel.Channel;
import com.bebrample.diva.channel.ChannelRepository;
import com.bebrample.diva.common.exception.NotEnoughAuthoritiesException;
import com.bebrample.diva.common.exception.ResourcesNotFoundException;
import com.bebrample.diva.message.dto.MessageRequest;
import com.bebrample.diva.message.dto.MessageResponse;
import com.bebrample.diva.servermember.ServerMemberService;
import com.bebrample.diva.user.User;
import com.bebrample.diva.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {


    private final UserRepository userRepository;
    private final ChannelRepository channelRepository;
    private final MessageRepository messageRepository;
    private final ServerMemberService serverMemberService;

    public MessageResponse sendMessageToChannel(Long userId, String text, Long channelId){
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourcesNotFoundException("User Not found"));
        Channel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new ResourcesNotFoundException("Channel doesnt exist"));
        if(serverMemberService.isNotMember(userId, channel.getServer().getId())) {
            throw new NotEnoughAuthoritiesException("You have no access to this operation");
        }
        Message message = new Message(text, user, channel);

        messageRepository.save(message);

        return MessageResponse.from(message);
    }

    public void deleteMessage(Long userId, Long messageId, Long channelId){
        Channel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new ResourcesNotFoundException("Channel doesnt exist"));
        if(serverMemberService.isNotMember(userId, channel.getServer().getId())) {
            throw new NotEnoughAuthoritiesException("You have no access to this operation");
        }
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourcesNotFoundException("Message not found"));
        if(!message.getSender().getId().equals(userId)){
            throw new AccessDeniedException("You cannot delete this message");
        }
        messageRepository.deleteById(messageId);
    }

    public MessageResponse editMessage(Long userId, Long messageId, Long channelId, String text){
        Channel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new ResourcesNotFoundException("Channel doesnt exist"));
        if(serverMemberService.isNotMember(userId, channel.getServer().getId())) {
            throw new NotEnoughAuthoritiesException("You have no access to this operation");
        }
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourcesNotFoundException("Message not found"));
        if(!message.getSender().getId().equals(userId)) {
            throw new AccessDeniedException("You cannot edit this message");
        }
        message.setText(text);
        messageRepository.save(message);
        return MessageResponse.from(message);
    }


    public Slice<MessageResponse> getChannelMessages(Long userId, Long channelId, Long cursorId){
        Channel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new ResourcesNotFoundException("Channel not found"));
        if(serverMemberService.isNotMember(userId, channel.getServer().getId())) {
            throw new NotEnoughAuthoritiesException("You are not member of server");
        }
        Pageable pageable = PageRequest.of(0, 2);
//        List<Message> messages = messageRepository.findAllByChannelId(channelId);
//        return messages.stream().map(message ->
//                new MessageResponse(
//                        message.getSender().getId(),
//                        message.getChannel().getId(),
//                        message.getText(),
//                        message.getLocalDateTime())).toList();
        Slice<MessageResponse> messages;
        if(cursorId == null){
            messages = messageRepository.findByChannelIdOrderByIdDesc(channelId, pageable)
                    .map(MessageResponse::from);
        } else {
            messages = messageRepository.findByChannelIdAndIdLessThanOrderByIdDesc(channelId, cursorId, pageable)
                    .map(MessageResponse::from);
        }
        return messages;
    }
}
