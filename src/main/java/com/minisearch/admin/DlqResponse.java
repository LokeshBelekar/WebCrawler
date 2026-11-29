package com.minisearch.admin;

// Data transfer object representing current message counts in RabbitMQ dead-letter queues.
public class DlqResponse {

    private long urlDlqCount;
    private long pageDlqCount;

    public DlqResponse() {
    }

    public DlqResponse(long urlDlqCount, long pageDlqCount) {
        this.urlDlqCount = urlDlqCount;
        this.pageDlqCount = pageDlqCount;
    }

    public long getUrlDlqCount() {
        return urlDlqCount;
    }

    public void setUrlDlqCount(long urlDlqCount) {
        this.urlDlqCount = urlDlqCount;
    }

    public long getPageDlqCount() {
        return pageDlqCount;
    }

    public void setPageDlqCount(long pageDlqCount) {
        this.pageDlqCount = pageDlqCount;
    }
}
