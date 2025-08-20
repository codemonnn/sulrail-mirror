package com.codemon.sulrail.feature.chat.presentation;

import com.codemon.sulrail.feature.chat.application.ChatService;
import com.codemon.sulrail.feature.chat.application.command.EditChatRoomCommand;
import com.codemon.sulrail.feature.chat.application.command.SearchChatMessageCommand;
import com.codemon.sulrail.feature.chat.application.command.SearchChatRoomCommand;
import com.codemon.sulrail.feature.chat.application.result.SearchChatDetailResult;
import com.codemon.sulrail.feature.chat.application.result.SearchChatMessageResult;
import com.codemon.sulrail.feature.chat.application.result.SearchChatRoomIdsResult;
import com.codemon.sulrail.feature.chat.application.result.SearchChatRoomResult;
import com.codemon.sulrail.feature.chat.presentation.request.EditChatRoomRequest;
import com.codemon.sulrail.feature.chat.presentation.response.CountUnreadMessageResponse;
import com.codemon.sulrail.feature.chat.presentation.response.ExitChatRoomResponse;
import com.codemon.sulrail.feature.chat.presentation.response.EditChatRoomResponse;
import com.codemon.sulrail.feature.chat.presentation.response.SearchChatMessageResponse;
import com.codemon.sulrail.feature.chat.presentation.response.SearchChatDetailResponse;
import com.codemon.sulrail.feature.chat.presentation.response.SearchChatRoomIdsResponse;
import com.codemon.sulrail.feature.chat.presentation.response.SearchChatRoomResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@Tag(name = "채팅 (REST)")
@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class ChatController {
    private final ChatService chatService;

    @GetMapping("/id")
    public ResponseEntity<SearchChatRoomIdsResponse> searchChatRoomIds() {
        SearchChatRoomIdsResult result = chatService.searchChatRoomIds();

        return ResponseEntity.ok(SearchChatRoomIdsResponse.from(result));
    }

    @GetMapping
    public ResponseEntity<SearchChatRoomResponse> searchChatRooms(@RequestParam(name = "filter") String filter) {
        SearchChatRoomCommand command = SearchChatRoomCommand.of(filter);

        SearchChatRoomResult result = chatService.searchChatRoom(command);

        return ResponseEntity.ok(SearchChatRoomResponse.from(result));
    }

    @GetMapping("/{chat-room-id}/detail")
    public ResponseEntity<SearchChatDetailResponse> searchChatDetail(@PathVariable("chat-room-id") Long chatRoomId) {
        SearchChatDetailResult result = chatService.searchChatDetail(chatRoomId);

        return ResponseEntity.ok(SearchChatDetailResponse.from(result));
    }

    @GetMapping("/{chat-room-id}/message")
    public ResponseEntity<SearchChatMessageResponse> searchChatMessages(
            @PathVariable("chat-room-id") Long chatRoomId,
            @RequestParam(name = "last-sent-at", required = false) LocalDateTime lastSentAt,
            @RequestParam(name = "size", required = false) Integer size) {
        SearchChatMessageCommand command = new SearchChatMessageCommand(chatRoomId, lastSentAt, size);

        SearchChatMessageResult result = chatService.searchChatMessage(command);

        return ResponseEntity.ok(SearchChatMessageResponse.from(result));
    }

    @GetMapping("/count/unread")
    public ResponseEntity<CountUnreadMessageResponse> countUnreadMessage() {
        Integer count = chatService.countUnreadMessage();

        return ResponseEntity.ok(new CountUnreadMessageResponse(true, count));
    }

    @PatchMapping("/{chat-room-id}")
    public ResponseEntity<EditChatRoomResponse> updateChatRoom(
            @PathVariable("chat-room-id") Long chatRoomId,
            @RequestBody @Valid EditChatRoomRequest request) {
        EditChatRoomCommand command = request.toCommand(chatRoomId);

        chatService.editChatRoom(command);

        return ResponseEntity.ok(new EditChatRoomResponse(true));
    }

    @DeleteMapping("/{chat-room-id}")
    public ResponseEntity<ExitChatRoomResponse> exitFrom(@PathVariable("chat-room-id") Long chatRoomId) {
        chatService.exitFrom(chatRoomId);

        return ResponseEntity.ok(new ExitChatRoomResponse(true));
    }
}
