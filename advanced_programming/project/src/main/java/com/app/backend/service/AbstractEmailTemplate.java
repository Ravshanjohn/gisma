package com.app.backend.service;

/**
 * Demonstrates ABSTRACT CLASSES: common rendering contract for all email templates.
 * Each concrete template fills in its own HTML but re-uses the wrap() helper.
 */
public abstract class AbstractEmailTemplate {

    private final String subject;
    private final String senderName;

    protected AbstractEmailTemplate(String subject, String senderName) {
        this.subject    = subject;
        this.senderName = senderName;
    }

    /** Subclasses provide the email body HTML. */
    public abstract String buildHtml();

    public String getSubject() { return subject; }

    protected String senderName() { return senderName; }

    /** Wrap body in a minimal shared layout. */
    protected String wrap(String bodyHtml) {
        return """
                <!DOCTYPE html>
                <html>
                <body style="font-family:Arial,sans-serif;background:#f4f4f4;padding:20px;">
                  <div style="max-width:600px;margin:auto;background:#fff;padding:30px;border-radius:8px;">
                """ + bodyHtml + """
                    <p style="margin-top:30px;font-size:12px;color:#888;">– """ + senderName + """
                    </p>
                  </div>
                </body>
                </html>
                """;
    }
}
