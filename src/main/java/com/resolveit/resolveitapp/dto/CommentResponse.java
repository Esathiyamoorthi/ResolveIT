package com.resolveit.resolveitapp.dto;

import com.resolveit.resolveitapp.enm.Role;

import java.time.LocalDateTime;

public class CommentResponse {
    private Long id;
    private Long ticketId;
    private String authorEmail;
    private String authorName;
    private Role authorRole;
    private String message;
    private LocalDateTime createdAt;
    private String warning;

    public String getWarning() { return warning; }
    public void setWarning(String warning) { this.warning = warning; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTicketId() { return ticketId; }
    public void setTicketId(Long ticketId) { this.ticketId = ticketId; }
    public String getAuthorEmail() { return authorEmail; }
    public void setAuthorEmail(String authorEmail) { this.authorEmail = authorEmail; }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
    public Role getAuthorRole() { return authorRole; }
    public void setAuthorRole(Role authorRole) { this.authorRole = authorRole; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
