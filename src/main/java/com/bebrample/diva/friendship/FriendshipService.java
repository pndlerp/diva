package com.bebrample.diva.friendship;

import com.bebrample.diva.common.exception.ResourcesNotFoundException;
import com.bebrample.diva.user.User;
import com.bebrample.diva.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Request;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FriendshipService {

    private final FriendshipRepository friendshipRepository;
    private final UserRepository userRepository;
    @Transactional
    public void sendFriendRequest(Long userAId, Long userBId){
        User requester = userRepository.findById(userAId)
                .orElseThrow( () -> new ResourcesNotFoundException("Sender not found"));
        User reciever = userRepository.findById(userBId)
                .orElseThrow( () -> new ResourcesNotFoundException("Receiver not found"));

        Friendship friendship = new Friendship(requester, reciever, RequestStatus.PENDING);
        friendshipRepository.save(friendship);
    }

    @Transactional
    public void deleteFriend(Long userAId, Long userBId){
        Friendship friendship = friendshipRepository.findByIdBetweenUsers(userAId, userBId)
                .orElseThrow( () -> new ResourcesNotFoundException("You are not friends with this user"));

        friendshipRepository.delete(friendship);
    }
    @Transactional
    public void blockUser(Long userAId, Long userBId){
        User requester = userRepository.findById(userAId)
                .orElseThrow( () -> new ResourcesNotFoundException("Sender not found"));
        User receiver = userRepository.findById(userBId)
                .orElseThrow( () -> new ResourcesNotFoundException("Receiver not found"));

        Friendship friendship = new Friendship(requester, receiver, RequestStatus.BLOCKED);

    }

    public RequestStatus getFriendshipStatus(Long userAId, Long userBId){
        Friendship friendship = friendshipRepository.findByIdBetweenUsers(userAId, userBId)
                .orElseThrow( () -> new ResourcesNotFoundException("You are not friends with this user"));;
        return friendship.getRequestStatus();
    }
}
