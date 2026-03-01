package com.tdn.personalaccounting.util;

/**
 * Interface for different backup storage strategies (Local, Google Drive, etc.)
 */
public interface StorageStrategy {
    void backup();
    void restore();
}
