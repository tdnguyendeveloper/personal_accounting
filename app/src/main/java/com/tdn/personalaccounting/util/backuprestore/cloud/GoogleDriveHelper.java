package com.tdn.personalaccounting.util.backuprestore.cloud;

import android.content.Context;

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.http.FileContent;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class GoogleDriveHelper {

    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    private static final HttpTransport HTTP_TRANSPORT = new NetHttpTransport();

    public static Drive getDriveService(Context context, String accountEmail) {
        GoogleAccountCredential credential = GoogleAccountCredential.usingOAuth2(
                context, 
                Arrays.asList(DriveScopes.DRIVE_FILE, DriveScopes.DRIVE_APPDATA));
        credential.setSelectedAccountName(accountEmail);

        return new Drive.Builder(
                HTTP_TRANSPORT,
                JSON_FACTORY,
                credential)
                .setApplicationName("Personal Accounting")
                .build();
    }

    public static String uploadFile(Drive service, java.io.File localFile, String remoteName, String folderId) throws IOException {
        File metadata = new File()
                .setName(remoteName)
                .setMimeType("application/x-sqlite3");
        
        if (folderId != null && !folderId.isEmpty()) {
            metadata.setParents(Collections.singletonList(folderId));
        }

        FileContent content = new FileContent("application/x-sqlite3", localFile);
        // Using setFields("id") to ensure we get the ID back
        File result = service.files().create(metadata, content)
                .setFields("id")
                .execute();
        return result.getId();
    }

    public static List<File> listBackups(Drive service, String folderId) throws IOException {
        // Search for files containing our backup prefix
        String query = "name contains 'PersonalAccounting_Backup_' and trashed = false";
        
        String spaces = "drive";
        if ("appDataFolder".equals(folderId)) {
            spaces = "appDataFolder";
            // In appDataFolder space, we don't strictly need the parent query but it doesn't hurt
            query += " and 'appDataFolder' in parents";
        } else if (folderId != null && !"root".equals(folderId)) {
            query += " and '" + folderId + "' in parents";
        }
        
        FileList result = service.files().list()
                .setQ(query)
                .setSpaces(spaces)
                .setFields("files(id, name, createdTime)")
                .setOrderBy("createdTime desc") // Most recent first
                .execute();
        return result.getFiles();
    }

    public static void downloadFile(Drive service, String fileId, java.io.File targetFile) throws IOException {
        try (OutputStream outputStream = new FileOutputStream(targetFile)) {
            service.files().get(fileId).executeMediaAndDownloadTo(outputStream);
        }
    }
}
