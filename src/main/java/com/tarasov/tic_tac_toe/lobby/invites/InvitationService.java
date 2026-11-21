package com.tarasov.tic_tac_toe.lobby.invites;

import com.tarasov.tic_tac_toe.lobby.dto.InviteRequest;
import java.util.List;
import java.util.UUID;


public interface InvitationService {
    Invite sendInvite(Long fromUserId, Long toUserId);
    Invite acceptInvite(UUID inviteId, long acceptingUserId);
    Invite declineInvite(UUID inviteId, long decliningUserId);
    List<Invite> getInvites(long userId);
}