package com.tdn.personalaccounting.model;

import androidx.documentfile.provider.DocumentFile;

import java.io.File;

/**
 * Common data structure for file/directory pickers and backup lists.
 */
public class FileItem {
    public final File file;
    public final DocumentFile documentFile;
    public final boolean isDocument;

    public FileItem(File file) {
        this.file = file;
        this.documentFile = null;
        this.isDocument = false;
    }

    public FileItem(DocumentFile documentFile) {
        this.file = null;
        this.documentFile = documentFile;
        this.isDocument = true;
    }

    public String getName() {
        String name = isDocument ? documentFile.getName() : file.getName();
        return name != null ? name : "";
    }

    public boolean isDirectory() {
        return isDocument ? documentFile.isDirectory() : file.isDirectory();
    }
}
