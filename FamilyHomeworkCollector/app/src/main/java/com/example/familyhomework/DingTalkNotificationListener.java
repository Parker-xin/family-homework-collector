package com.example.familyhomework;

import android.app.Notification;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.os.Bundle;
import android.text.TextUtils;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DingTalkNotificationListener extends NotificationListenerService {
    // 钉钉 Android 客户端常见包名。不同版本/渠道如有变化，需在真机验证。
    private static final String DINGTALK_PACKAGE = "com.alibaba.android.rimet";

    @Override public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null || !DINGTALK_PACKAGE.equals(sbn.getPackageName())) return;
        Notification n = sbn.getNotification();
        if (n == null) return;
        Bundle e = n.extras;
        if (e == null) return;

        CharSequence titleCs = e.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence textCs = e.getCharSequence(Notification.EXTRA_BIG_TEXT);
        if (TextUtils.isEmpty(textCs)) textCs = e.getCharSequence(Notification.EXTRA_TEXT);
        String title = titleCs == null ? "" : titleCs.toString();
        String body = textCs == null ? "" : textCs.toString();

        // 合并通知可能把多条消息放入 EXTRA_TEXT_LINES。
        CharSequence[] lines = e.getCharSequenceArray(Notification.EXTRA_TEXT_LINES);
        if (lines != null && lines.length > 0) {
            StringBuilder sb = new StringBuilder(body);
            for (CharSequence line : lines) {
                if (line != null && !body.contains(line.toString())) {
                    if (sb.length() > 0) sb.append("\n");
                    sb.append(line);
                }
            }
            body = sb.toString();
        }

        if (TextUtils.isEmpty(title) && TextUtils.isEmpty(body)) return;

        long when = n.when > 0 ? n.when : sbn.getPostTime();
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date(when));
        String rawKey = sbn.getKey() + "|" + when + "|" + title + "|" + body;
        String hash = sha256(rawKey);

        try { new HomeworkDb(getApplicationContext()).add(hash, time, title, body); }
        catch (Exception ignored) { }
    }

    private String sha256(String value) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(value.getBytes("UTF-8"));
            StringBuilder out = new StringBuilder();
            for (byte b : bytes) out.append(String.format(Locale.US, "%02x", b));
            return out.toString();
        } catch (Exception e) { return value; }
    }
}
