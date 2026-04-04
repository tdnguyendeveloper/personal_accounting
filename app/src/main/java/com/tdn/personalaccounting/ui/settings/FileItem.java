package com.tdn.personalaccounting.ui.settings;

import androidx.documentfile.provider.DocumentFile;
import java.io.File;

public class FileItem {
    public File file;
    public DocumentFile documentFile;
    public boolean isDocument;

    public FileItem(File file) {
        this.file = file;
        this.isDocument = false;
    }

    public FileItem(DocumentFile documentFile) {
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
