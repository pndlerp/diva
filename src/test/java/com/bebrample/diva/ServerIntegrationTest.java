package com.bebrample.diva;

import com.bebrample.diva.channel.ChannelRepository;
import com.bebrample.diva.common.security.CustomUserDetails;
import com.bebrample.diva.message.MessageRepository;
import com.bebrample.diva.server.Server;
import com.bebrample.diva.server.ServerRepository;
import com.bebrample.diva.servermember.ServerMemberRepository;
import com.bebrample.diva.user.User;
import com.bebrample.diva.user.UserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "jwt.secret=abcd-test-secret-key-at-least-32-bytes-long")
@Testcontainers
@AutoConfigureMockMvc
class ServerIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ServerRepository serverRepository;
    @Autowired
    private ServerMemberRepository serverMemberRepository;
    @Autowired
    private MessageRepository messageRepository;
    @Autowired
    private ChannelRepository channelRepository;


    @BeforeEach
    void createEssentials(){
        messageRepository.deleteAll();
        channelRepository.deleteAll();
        serverMemberRepository.deleteAll();
        serverRepository.deleteAll();
        userRepository.deleteAll();
        SecurityContextHolder.clearContext();
    }


    @Test
    void shouldCreateServer() throws Exception {

        userRepository.save(User.builder()
                .username("user")
                .nickname("user")
                .mail("user@gmail.com")
                .password("password")
                .build());
        Collection<? extends GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));
        CustomUserDetails userDetails =
                new CustomUserDetails(1L, "user", "password", authorities);
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);


        mockMvc.perform(post("/api/server/create")
                        .with(testSecurityContext())
                        .contentType(MediaType.APPLICATION_JSON)
//                        .content("""
//                        {
//                            "name": "Server Name"
//                        }
//                        """))
                        .content("Server Name"))
                .andExpect(status().isOk());
                //.andExpect(jsonPath("name").value("Server Name"));

        List<Server> servers = serverRepository.findAll();

        assertThat(servers).hasSize(1);
        assertThat(servers.get(0).getName()).isEqualTo("Server Name");
    }
    @Test
    void shouldCreateUserAndCreateServerJoinAndSendMessage() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "username": "user",
                            "mail": "user@gmail.com",
                            "password": "password"
                        }
                        """))
                .andExpect(status().isOk());

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "mail": "user@gmail.com",
                            "password": "password"
                        }
                        """))
                .andExpect(status().isOk())
                .andReturn();

        Cookie token = loginResult.getResponse().getCookie("access_token");
        mockMvc.perform(post("/api/server/create")
                        .cookie(token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("Server Name"))
                .andExpect(status().isOk());
        //.andExpect(jsonPath("name").value("Server Name"));

        List<Server> servers = serverRepository.findAll();

        assertThat(servers).hasSize(1);
        assertThat(servers.getFirst().getName()).isEqualTo("Server Name");


        mockMvc.perform(get("/api/user/servers")
                        .cookie(token))
                .andExpect(status().isOk());
    }
}
