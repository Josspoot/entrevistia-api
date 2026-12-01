package mx.edu.tecdesoftware.entrevistia.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import mx.edu.tecdesoftware.entrevistia.domain.VoiceSession;
import mx.edu.tecdesoftware.entrevistia.domain.VoiceTranscript;
import mx.edu.tecdesoftware.entrevistia.domain.service.VoiceService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/voice")
@CrossOrigin(origins = "*")
@SecurityRequirement(name = "firebase")
@Tag(name = "Voice", description = "Real-time voice call with the assistant (Gemini Live API)")
public class VoiceController {

    private final VoiceService voiceService;

    public VoiceController(VoiceService voiceService) {
        this.voiceService = voiceService;
    }

    @PostMapping("/session")
    @Operation(summary = "Start a voice call",
            description = "Returns a single-use ephemeral token; model, voice and instructions (with the catalog) are locked inside it")
    @ApiResponse(responseCode = "200", description = "Token to open the Live API WebSocket")
    @ApiResponse(responseCode = "429", description = "AI quota reached")
    @ApiResponse(responseCode = "503", description = "AI not configured or not available")
    public VoiceSession start(@AuthenticationPrincipal Jwt jwt,
                              @Parameter(description = "Kore, Aoede, Puck or Charon")
                              @RequestParam(value = "voice", required = false) String voice,
                              @Parameter(description = "assistant (default) or interview")
                              @RequestParam(value = "mode", defaultValue = "assistant") String mode,
                              @RequestParam(value = "resumeId", required = false) Integer resumeId,
                              @RequestParam(value = "vacancyId", required = false) Integer vacancyId,
                              @Parameter(description = "Interview questions, 3 to 8")
                              @RequestParam(value = "questions", required = false) Integer questions) {
        if ("interview".equals(mode)) {
            if (resumeId == null) {
                throw new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.BAD_REQUEST, "Falta resumeId para la entrevista");
            }
            return voiceService.startInterview(jwt.getSubject(), voice, resumeId, vacancyId, questions);
        }
        return voiceService.startSession(voice);
    }

    @PostMapping("/transcript")
    @Operation(summary = "Save a finished call in the assistant history")
    @ApiResponse(responseCode = "200", description = "Saved; returns the conversation id")
    @ApiResponse(responseCode = "400", description = "Empty call")
    public ResponseEntity<Map<String, Integer>> save(@AuthenticationPrincipal Jwt jwt,
                                                     @Valid @RequestBody VoiceTranscript transcript) {
        int id = voiceService.saveTranscript(jwt.getSubject(), transcript);
        return ResponseEntity.ok(Map.of("conversationId", id));
    }
}
