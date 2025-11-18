package com.spring.ia.mcpclient.mcpclient;

import java.io.IOException;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.core.io.Resource;
import org.springframework.util.MimeType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;


@RestController
public class ChatController {

    private final ChatClient chatClient;

    public ChatController(ChatClient.Builder builder, ToolCallbackProvider tools) {

        this.chatClient = builder
                .defaultToolCallbacks(tools).build();
    }

    @GetMapping("/chat")
    public String chat(
        @RequestParam( required = true) String message,
        @RequestParam(required = false) MultipartFile image) {

        return chatClient.prompt()
            .user(
                userSpec -> {
                userSpec.text(message);

                if (image != null && !image.isEmpty()) {
                    try {
                        Resource imageResource = image.getResource();
                        
                        MimeType mimeType = MimeType.valueOf(image.getContentType());
                        
                        userSpec.media(mimeType, imageResource);
                        
                        System.out.println("-> [INFO] Imagen procesada con MimeType: " + mimeType);
                        
                    } catch (Exception e) {
                        System.err.println("Error al procesar la imagen: " + e.getMessage());
                    }
                }
            }
            ).call().content();
        
    }

}
