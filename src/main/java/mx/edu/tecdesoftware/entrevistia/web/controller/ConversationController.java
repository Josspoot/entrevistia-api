package mx.edu.tecdesoftware.entrevistia.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import mx.edu.tecdesoftware.entrevistia.domain.Conversation;
import mx.edu.tecdesoftware.entrevistia.domain.ConversationDetail;
import mx.edu.tecdesoftware.entrevistia.domain.service.ConversationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Historial de chats del usuario autenticado (el uid sale del token). */
@RestController
@RequestMapping("/conversations")
@CrossOrigin(origins = "*")
@SecurityRequirement(name = "firebase")
@Tag(name = "Conversations", description = "Saved assistant chats and practice interviews")
public class ConversationController {

    private final ConversationService conversationService;

    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @GetMapping("")
    @Operation(summary = "List my conversations of one type, newest first")
    @ApiResponse(responseCode = "200", description = "Conversations of the authenticated user")
    @ApiResponse(responseCode = "400", description = "Unknown type")
    public List<Conversation> getAll(@AuthenticationPrincipal Jwt jwt,
                                     @Parameter(description = "ASSISTANT or INTERVIEW")
                                     @RequestParam("type") String type) {
        return conversationService.getAll(jwt.getSubject(), type);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one conversation with all its messages")
    @ApiResponse(responseCode = "200", description = "Conversation and messages")
    @ApiResponse(responseCode = "404", description = "Not found for this user")
    public ConversationDetail get(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") int id) {
        return conversationService.get(jwt.getSubject(), id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a conversation and its messages")
    @ApiResponse(responseCode = "204", description = "Deleted")
    @ApiResponse(responseCode = "404", description = "Not found for this user")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") int id) {
        return conversationService.delete(jwt.getSubject(), id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
