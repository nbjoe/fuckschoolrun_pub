package com.acooldog.toolbox.share.domain.model;

public final class AppClientConfig {
    private final String noticeTitle;
    private final boolean forceShutdown;
    private final String forceShutdownMessage;

    public AppClientConfig(
            String noticeTitle,
            boolean forceShutdown,
            String forceShutdownMessage
    ) {
        this.noticeTitle = noticeTitle == null ? "" : noticeTitle.trim();
        this.forceShutdown = forceShutdown;
        this.forceShutdownMessage = forceShutdownMessage == null ? "" : forceShutdownMessage.trim();
    }

    public String getNoticeTitle() {
        return noticeTitle;
    }

    public boolean isForceShutdown() {
        return forceShutdown;
    }

    public String getForceShutdownMessage() {
        return forceShutdownMessage;
    }
}
