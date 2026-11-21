package com.tarasov.tic_tac_toe.lobby.invites;

import com.tarasov.tic_tac_toe.lobby.dto.InviteRequest;
import lombok.RequiredArgsConstructor;
//import lombok.Synchronized;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Objects;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class InvitationServiceImpl implements InvitationService {

    @Override
    synchronized
    public Invite sendInvite(Long fromUserId, Long toUserId) {
        if (Objects.equals(fromUserId, toUserId)) return null;
        if (checkActiveInvite(fromUserId, toUserId) ||
            checkActiveInvite(toUserId, fromUserId)
        ) return null;

        return null;
    }

    @Override
    synchronized
    public Invite acceptInvite(UUID inviteId, long acceptingUserId) {
        return null;
    }

    @Override
    synchronized
    public Invite declineInvite(UUID inviteId, long acceptingUserId) {
        return null;
    }

    @Override
    public List<Invite> getInvites(long userId) {
        return List.of();
    }

    private Boolean checkActiveInvite(Long fromUserId, Long toUserId) {
        return false;
    }
}