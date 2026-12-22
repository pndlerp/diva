package com.bebrample.diva.friendship;

import com.bebrample.diva.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "friendships")
public class Friendship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "requester_id")
    private User requester;

    @ManyToOne
    @JoinColumn(name = "reciever_id")
    private User reciever;

    @Enumerated(EnumType.STRING)
    private RequestStatus requestStatus;


    public Friendship(User requester, User reciever, RequestStatus requestStatus) {
        this.requester = requester;
        this.reciever = reciever;
        this.requestStatus = requestStatus;
    }
}
