package com.codemon.sulrail.feature.chat.persistence;

import com.codemon.sulrail.feature.chat.domain.Participant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ParticipantRepository extends JpaRepository<Participant, Long> {

    Boolean existsByChatRoomIdAndMemberIdAndIsLeftFalse(Long chatRoomId, Long memberId);

    Optional<Participant> findByMemberIdAndChatRoomId(Long memberId, Long chatRoomId);

}
