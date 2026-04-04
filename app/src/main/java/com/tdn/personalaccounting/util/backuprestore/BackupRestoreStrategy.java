package com.tdn.personalaccounting.util.backuprestore;

/**
 * Interface for different backup storage strategies (Local, Google Drive, etc.)
 */
public interface BackupRestoreStrategy {
    void backup();

    void restore();
}
