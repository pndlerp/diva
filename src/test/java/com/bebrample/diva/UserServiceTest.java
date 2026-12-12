package com.bebrample.diva;

import com.bebrample.diva.channel.Channel;
import com.bebrample.diva.channel.ChannelRepository;
import com.bebrample.diva.common.exception.NotEnoughAuthoritiesException;
import com.bebrample.diva.message.Message;
import com.bebrample.diva.message.MessageRepository;
import com.bebrample.diva.server.Server;
import com.bebrample.diva.servermember.Authority;
import com.bebrample.diva.servermember.ServerMember;
import com.bebrample.diva.servermember.ServerMemberRepository;
import com.bebrample.diva.user.User;
import com.bebrample.diva.user.UserRepository;
import com.bebrample.diva.user.UserService;
import com.bebrample.diva.user.dto.UserResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private ChannelRepository channelRepository;

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private ServerMemberRepository serverMemberRepository;

    @InjectMocks
    private UserService userService;

    private User user;
    private Channel channel;
    private Server server;
    private ServerMember serverMember;

    @BeforeEach
        void createEntities(){
             user = new User(1L, "user", "user", "bebra@gmail.com", "pass");
             server = new Server(1L,"name");
             channel = new Channel(1L, server, "name");
             serverMember = new ServerMember(1L, user, server, Authority.MEMBER);
        }

    @Test
    void findByUsername_WhenUserExists_ShouldReturnUserResponse(){

        when(userRepository.findByUsername("user"))
                .thenReturn(Optional.of(user));

        UserResponse result = userService.findByUsername("user");

        assertNotNull(result);
        assertEquals("user", result.username());
    }

    @Test
    void sendMessage_WhenIsMember_ShouldBeSaved(){
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));
        when(channelRepository.findById(1L))
                .thenReturn(Optional.of(channel));
        when(serverMemberRepository.existsByMemberIdAndServerId(1L, 1L))
                .thenReturn(true);


        userService.sendMessage(
                user.getId(), "kakashki", channel.getId());

        verify(messageRepository).save(any(Message.class));
    }

    @Test
    void sendMessage_WhenUserIsNotMember_ShouldThrowException(){
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));
        when(channelRepository.findById(1L))
                .thenReturn(Optional.of(channel));
        when(serverMemberRepository.existsByMemberIdAndServerId(1L, 1L))
                .thenReturn(false);

        assertThrows(NotEnoughAuthoritiesException.class, () ->  userService.sendMessage(
                user.getId(), "kakashki", channel.getId()));

        verify(messageRepository, never()).save(any(Message.class));
    }


}
