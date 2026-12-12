package com.resolveit.resolveitapp.controller;

import com.resolveit.resolveitapp.dto.AiDtos.*;
import com.resolveit.resolveitapp.service.AiService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class AiController {

    private final AiService ai;

    public AiController(AiService ai) {
        this.ai = ai;
    }

    @PostMapping("/resolveit/employee/ai/screenshot")
    public TicketDraft screenshot(@Valid @RequestBody ScreenshotRequest r) { return ai.screenshot(r); }

    @PostMapping("/resolveit/tickets/{id}/ai/summary")
    public SummaryResponse summary(@PathVariable Long id) { return ai.summary(id); }

    @PostMapping("/resolveit/agent/ai/tickets/{id}/reply-draft")
    public ReplyDraft replyDraft(@PathVariable Long id) { return ai.replyDraft(id); }

    @PostMapping("/resolveit/agent/ai/tickets/{id}/article-draft")
    public ArticleDraft articleDraft(@PathVariable Long id) { return ai.articleDraft(id); }

    @PostMapping("/resolveit/admin/ai/outages")
    public List<OutageGroup> outages() { return ai.outages(); }

    @PostMapping("/resolveit/admin/incidents")
    @ResponseStatus(HttpStatus.CREATED)
    public IncidentResponse link(@Valid @RequestBody IncidentRequest r) { return ai.link(r); }

    @PostMapping("/resolveit/admin/ai/handover")
    public HandoverResponse handover() { return ai.handover(); }

    @PostMapping("/resolveit/admin/ai/tickets/{id}/suggest-agent")
    public AgentSuggestion suggest(@PathVariable Long id) { return ai.suggestAgent(id); }

    @PostMapping("/resolveit/admin/ai/ask")
    public AskResponse ask(@Valid @RequestBody AskRequest r) { return ai.ask(r); }
}
