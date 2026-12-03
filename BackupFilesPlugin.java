package com.myconveyance.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import androidx.activity.result.ActivityResult;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.ActivityCallback;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.JSObject;

@CapacitorPlugin(name = "BackupFiles")
public class BackupFilesPlugin extends Plugin {
    @PluginMethod
    public void saveBackup(PluginCall call) {
        String filename = call.getString("filename", "my-conveyance-backup.json");
        String data = call.getString("data", "");
        if (data.isEmpty()) { call.reject("Backup data is empty"); return; }
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_TITLE, filename);
        startActivityForResult(call, intent, "saveBackupResult");
    }

    @ActivityCallback
    private void saveBackupResult(PluginCall call, ActivityResult result) {
        if (call == null) return;
        if (result.getResultCode() != Activity.RESULT_OK || result.getData() == null) {
            call.reject("Save cancelled"); return;
        }
        Uri uri = result.getData().getData();
        if (uri == null) { call.reject("No file selected"); return; }
        try {
            String data = call.getString("data", "");
            try (OutputStream out = getContext().getContentResolver().openOutputStream(uri)) {
                if (out == null) throw new Exception("Cannot open selected file");
                out.write(data.getBytes(StandardCharsets.UTF_8));
                out.flush();
            }
            JSObject ret = new JSObject(); ret.put("saved", true); ret.put("uri", uri.toString());
            call.resolve(ret);
        } catch (Exception e) { call.reject("Could not save backup: " + e.getMessage()); }
    }

    @PluginMethod
    public void pickBackup(PluginCall call) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        startActivityForResult(call, intent, "pickBackupResult");
    }

    @ActivityCallback
    private void pickBackupResult(PluginCall call, ActivityResult result) {
        if (call == null) return;
        if (result.getResultCode() != Activity.RESULT_OK || result.getData() == null) {
            call.reject("Import cancelled"); return;
        }
        Uri uri = result.getData().getData();
        if (uri == null) { call.reject("No file selected"); return; }
        try (InputStream in = getContext().getContentResolver().openInputStream(uri)) {
            if (in == null) throw new Exception("Cannot read selected file");
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192]; int count;
            while ((count = in.read(chunk)) != -1) buffer.write(chunk, 0, count);
            String content = new String(buffer.toByteArray(), StandardCharsets.UTF_8);
            JSObject ret = new JSObject(); ret.put("content", content); ret.put("name", uri.getLastPathSegment());
            call.resolve(ret);
        } catch (Exception e) { call.reject("Could not read backup: " + e.getMessage()); }
    }
}
