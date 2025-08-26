package com.vakya.chatMessage.service;

import com.vakya.chatMessage.model.ChatMessage;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Service
public class ChatService {
    private final Sinks.Many<ChatMessage> sink = Sinks.many().replay().limit(20);

    public void sendMessage(ChatMessage message) {
        sink.tryEmitNext(message);
    }

    public Flux<ChatMessage> getMessages() {
        return sink.asFlux();
    }
}
