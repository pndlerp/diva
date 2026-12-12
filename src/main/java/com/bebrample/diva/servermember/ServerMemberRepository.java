package com.bebrample.diva.servermember;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ServerMemberRepository extends JpaRepository<ServerMember, Long> {
    List<ServerMember> findAllByServerId(Long serverId);

    List<ServerMember> findAllByMemberId(Long memberId);
    Optional<ServerMember> findServerMemberByMemberIdAndServerId(Long memberId, Long serverId);

    boolean existsByMemberIdAndServerId(Long memberId, Long serverId);
    void deleteAllByServerId(Long serverId);
}
