package com.bebrample.diva.message;

import com.bebrample.diva.user.User;
import com.bebrample.diva.channel.Channel;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "messages")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long Id;

    private String text;
    @ManyToOne
    @JoinColumn(name = "sender_id")
    private User sender;
    @ManyToOne
    @JoinColumn(name = "channel_id")
    private Channel channel;
    @Column(name = "date")
    private LocalDateTime localDateTime = LocalDateTime.now();
//    @Column(name = "redacted")
//    private boolean isRedacted;

    public Message(String text, User sender, Channel channel) {
        this.text = text;
        this.sender = sender;
        this.channel = channel;
    }
}
