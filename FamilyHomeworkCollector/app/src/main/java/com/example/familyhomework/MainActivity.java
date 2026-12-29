package com.example.familyhomework;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.List;

public class MainActivity extends Activity {
    private LinearLayout content;
    private HomeworkDb db;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        db = new HomeworkDb(this);

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(36, 36, 36, 36);
        scroll.addView(content);
        setContentView(scroll);
        render();
    }

    @Override protected void onResume() { super.onResume(); if (content != null) render(); }

    private void render() {
        content.removeAllViews();
        addText("家庭作业管家 · 通知采集器", 24, true);
        addText("第一版 0.1.0｜仅在本机保存，不上传服务器", 14, false);
        addText("采集记录：" + db.count() + " 条", 18, true);

        Button permission = new Button(this);
        permission.setText("打开通知使用权设置");
        permission.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
        content.addView(permission);

        Button refresh = new Button(this);
        refresh.setText("刷新记录");
        refresh.setOnClickListener(v -> render());
        content.addView(refresh);

        Button clear = new Button(this);
        clear.setText("清空本机记录");
        clear.setOnClickListener(v -> { db.clearAll(); render(); });
        content.addView(clear);

        boolean enabled = false;
try {
    String listeners = Settings.Secure.getString(
        getContentResolver(),
        "enabled_notification_listeners"
    );
    String component = new android.content.ComponentName(
        this,
        DingTalkNotificationListener.class
    ).flattenToString();

    enabled = listeners != null && listeners.contains(component);
} catch (Exception ignored) {}
        addText(enabled ? "状态：已获得通知访问授权" : "状态：尚未获得通知访问授权", 16, true);
        addText("下面只显示钉钉通知。请先授权，再让班级群发送一条测试消息。", 14, false);

        List<String[]> rows = db.recent(100);
        if (rows.isEmpty()) addText("暂无记录", 16, false);
        for (String[] row : rows) {
            TextView item = new TextView(this);
            item.setText("\n" + row[0] + "\n" + row[1] + "\n" + row[2] + "\n————————————");
            item.setTextSize(15);
            item.setPadding(0, 10, 0, 10);
            content.addView(item);
        }
    }

    private void addText(String value, int size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setPadding(0, 12, 0, 12);
        if (bold) t.setTypeface(null, android.graphics.Typeface.BOLD);
        content.addView(t);
    }
}
