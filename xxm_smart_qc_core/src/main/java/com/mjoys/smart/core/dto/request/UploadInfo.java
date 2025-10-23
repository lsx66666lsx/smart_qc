package com.mjoys.smart.core.dto.request;


public class UploadInfo {
    private int totalChunks;
    private String filename;
    private long totalSize;
    private boolean[] uploadedChunks;
    private int uploadedCount;
    private volatile boolean merged = false;

    public synchronized boolean isMerged() {
        return merged;
    }

    public synchronized void setMerged(boolean merged) {
        this.merged = merged;
    }


    public UploadInfo(int totalChunks, String filename, long totalSize) {
        this.totalChunks = totalChunks;
        this.filename = filename;
        this.totalSize = totalSize;
        this.uploadedChunks = new boolean[totalChunks];
        this.uploadedCount = 0;
    }

    public synchronized void markChunkAsUploaded(int chunkNumber) {
        if (chunkNumber >= 0 && chunkNumber < totalChunks && !uploadedChunks[chunkNumber]) {
            uploadedChunks[chunkNumber] = true;
            uploadedCount++;
        }
    }

    public synchronized boolean areAllChunksUploaded() {
        return uploadedCount == totalChunks;
    }

    // Getters
    public int getTotalChunks() { return totalChunks; }
    public String getFilename() { return filename; }
    public long getTotalSize() { return totalSize; }
    public int getUploadedCount() { return uploadedCount; }
}
