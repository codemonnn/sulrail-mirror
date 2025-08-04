package com.codemon.sulrail.chat.presentation;

import com.codemon.sulrail.chat.application.ChatService;
import com.codemon.sulrail.chat.application.result.SearchChatRoomIdsResult;
import com.codemon.sulrail.chat.presentation.response.SearchChatRoomIdsResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
