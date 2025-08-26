package com.vakya.chatMessage.controller;

import com.vakya.chatMessage.model.ChatMessage;
import com.vakya.chatMessage.service.ChatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import reactor.core.publisher.Flux;

@Controller
public class ChatController {
    private final ChatService chatService;
    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/")
    public String chatPage(Model model) {
        return "chat";
    }

    @PostMapping(value = "/chat/send", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public String sendMessage(@org.springframework.web.bind.annotation.ModelAttribute ChatMessage chatMessage,
                              ServerHttpRequest request) {
        String contentType = request.getHeaders().getFirst("Content-Type");
        log.info("Form submit to /chat/send contentType={} username='{}' messagePresent={}",
                contentType, chatMessage.getUsername(), chatMessage.getMessage() != null);
        if (chatMessage.getUsername() != null && chatMessage.getMessage() != null
                && !chatMessage.getUsername().isBlank() && !chatMessage.getMessage().isBlank()) {
            chatService.sendMessage(chatMessage);
            log.info("Emitted chat message from form for user '{}'", chatMessage.getUsername());
        } else {
            log.warn("Form submit missing parameters; usernamePresent={} messagePresent={}",
                    chatMessage.getUsername() != null, chatMessage.getMessage() != null);
        }
        return "redirect:/";
    }

    @GetMapping("/chat/send")
    public String sendMessageGetFallback() {
        log.info("GET /chat/send requested; redirecting to /");
        return "redirect:/";
    }

//    @PostMapping(value = "/chat/send", consumes = MediaType.APPLICATION_JSON_VALUE)
//    @ResponseBody
//    public ResponseEntity<Void> sendMessageJson(@org.springframework.web.bind.annotation.RequestBody ChatMessage chatMessage) {
//        log.info("JSON submit to /chat/send username='{}' messagePresent={}",
//        chatMessage != null ? chatMessage.getUsername() : null, chatMessage != null && chatMessage.getMessage() != null);
//        if (chatMessage == null || chatMessage.getUsername() == null || chatMessage.getMessage() == null) {
//            log.warn("JSON submit missing fields");
//            return ResponseEntity.badRequest().build();
//        }
//        chatService.sendMessage(chatMessage);
//        log.info("Emitted chat message from JSON for user '{}'", chatMessage.getUsername());
//        return ResponseEntity.ok().build();
//    }

    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @ResponseBody
    public Flux<ChatMessage> streamMessages() {
        return chatService.getMessages();
    }

//    @GetMapping("/chat/ping")
//    @ResponseBody
//    public String ping() {
//        log.info("Ping requested");
//        return "ok";
//    }
}
