package mx.edu.tecdesoftware.entrevistia.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import mx.edu.tecdesoftware.entrevistia.domain.InterviewReply;
import mx.edu.tecdesoftware.entrevistia.domain.InterviewRequest;
import mx.edu.tecdesoftware.entrevistia.domain.service.InterviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/interviews")
@CrossOrigin(origins = "*")
@SecurityRequirement(name = "firebase")
@Tag(name = "Interviews", description = "Practice interview generated from the user's CV and a vacancy")
public class InterviewController {

    private static final String EXAMPLE = """
            {
              "resumeId": 1,
              "vacancyId": 3,
              "questions": 5,
              "messages": []
            }
            """;

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @PostMapping("/messages")
    @Operation(summary = "Next interview turn",
            description = "Empty messages starts the interview. After the chosen number of answers (3-8, default 5) the reply is the final feedback and finished is true",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(examples = @ExampleObject(name = "Start", value = EXAMPLE))))
    @ApiResponse(responseCode = "200", description = "Interviewer turn")
    @ApiResponse(responseCode = "400", description = "Invalid conversation or vacancy")
    @ApiResponse(responseCode = "401", description = "Missing or invalid Firebase token")
    @ApiResponse(responseCode = "404", description = "CV not found for this user")
    @ApiResponse(responseCode = "503", description = "AI not available")
    public ResponseEntity<InterviewReply> next(@AuthenticationPrincipal Jwt jwt,
                                               @Valid @RequestBody InterviewRequest request) {
        return ResponseEntity.ok(interviewService.next(jwt.getSubject(),
                request.resumeId(), request.vacancyId(), request.questions(),
                request.conversationId(), request.messages()));
    }
}
