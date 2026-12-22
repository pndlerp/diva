package com.bebrample.diva.server;

import jakarta.persistence.*;
import lombok.*;


@Table(name = "servers")
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Server {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "name", nullable = false)
    private String name;

    public Server(String name) {
        this.name = name;
    }
}
