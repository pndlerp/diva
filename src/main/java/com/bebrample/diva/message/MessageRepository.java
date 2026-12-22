package com.bebrample.diva.message;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findAllByChannelId(Long channelId);

    void deleteAllByChannelServerId(Long serverId);

    Slice<Message> findByChannelIdOrderByIdDesc(Long channelId,Pageable pageable);

    Slice<Message> findByChannelIdAndIdLessThanOrderByIdDesc(Long channelId, Long cursorId, Pageable pageable);
}
