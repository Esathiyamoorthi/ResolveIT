package com.resolveit.resolveitapp.dto;

import com.resolveit.resolveitapp.enm.TicketPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class AiDtos {
    private AiDtos() {}

    public record ScreenshotRequest(@NotBlank String mediaType, @NotBlank String data) {}
    public record TicketDraft(String title, String description, TicketPriority priority) {}
    public record ArticleRef(Long id, String title) {}
    public record ReplyDraft(String reply, List<ArticleRef> articles, String message) {}
    public record ArticleDraft(String title, String category, String content, List<ArticleRef> similar) {}
    public record SummaryResponse(String summary) {}
    public record OutageGroup(String label, List<Long> ticketIds, List<String> titles) {}
    public record IncidentRequest(@NotBlank @Size(max = 120) String title, @NotEmpty List<Long> ticketIds) {}
    public record IncidentResponse(Long id, String title, int ticketCount) {}
    public record AgentSuggestion(Long agentId, String agentName, String reason) {}
    public record AskRequest(@NotBlank @Size(max = 300) String question) {}
    public record AskResponse(String answer, long count, List<TicketResponse> tickets) {}
    public record HandoverResponse(String note) {}
}
