package br.com.agendagirassol;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.CalendarContract;
import android.provider.ContactsContract;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.webkit.WebViewAssetLoader;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.TimeZone;

public class MainActivity extends Activity {

    private static final String HOST = "appassets.androidplatform.net";
    private static final String HOME = "https://" + HOST + "/assets/index.html";
    private static final int REQ_CONTACT = 1;
    private static final int REQ_FILE = 2;
    private static final int REQ_SAVE = 3;
    private static final int REQ_CAL_PERM = 4;

    private WebView web;
    private WebViewAssetLoader loader;
    private ValueCallback<Uri[]> fileCallback;
    private String pendingShare;
    private String pendingSave;
    private boolean pageReady;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        setContentView(web);

        loader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setSupportMultipleWindows(false);

        web.addJavascriptInterface(new Bridge(), "AndroidBridge");

        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return loader.shouldInterceptRequest(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri u = request.getUrl();
                if (HOST.equals(u.getHost())) return false;
                openExternal(u);
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                pageReady = true;
                deliverShare();
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                try {
                    startActivityForResult(Intent.createChooser(i, "Escolher arquivo"), REQ_FILE);
                    return true;
                } catch (ActivityNotFoundException e) {
                    fileCallback = null;
                    return false;
                }
            }
        });

        if (savedInstanceState != null) {
            web.restoreState(savedInstanceState);
            pageReady = true;
        } else {
            web.loadUrl(HOME);
        }
        handleIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIntent(intent);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        web.saveState(outState);
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
        if (pageReady) js("window.onResume&&window.onResume()");
    }

    @Override
    protected void onPause() {
        web.onPause();
        super.onPause();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        web.evaluateJavascript("(window.onBack&&window.onBack())?'1':'0'", value -> {
            if (value == null || !value.contains("1")) MainActivity.super.onBackPressed();
        });
    }

    /* ---------- texto ou contato compartilhado com o app ---------- */

    @SuppressWarnings("deprecation")
    private void handleIntent(Intent intent) {
        if (intent == null || !Intent.ACTION_SEND.equals(intent.getAction())) return;
        StringBuilder sb = new StringBuilder();
        String text = intent.getStringExtra(Intent.EXTRA_TEXT);
        if (text != null) sb.append(text);
        Uri stream = intent.getParcelableExtra(Intent.EXTRA_STREAM);
        if (stream != null) {
            String fromFile = readUri(stream);
            if (fromFile != null) {
                if (sb.length() > 0) sb.append('\n');
                sb.append(fromFile);
            }
        }
        if (sb.length() == 0) return;
        pendingShare = sb.toString();
        intent.setAction(Intent.ACTION_MAIN);
        deliverShare();
    }

    private void deliverShare() {
        if (!pageReady || pendingShare == null) return;
        String t = pendingShare;
        pendingShare = null;
        js("window.onShared&&window.onShared(" + JSONObject.quote(t) + ")");
    }

    private String readUri(Uri u) {
        try (InputStream in = getContentResolver().openInputStream(u)) {
            if (in == null) return null;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n, total = 0;
            while ((n = in.read(buf)) > 0 && total < 2_000_000) {
                out.write(buf, 0, n);
                total += n;
            }
            return out.toString("UTF-8");
        } catch (Exception e) {
            return null;
        }
    }

    /* ---------- resultados ---------- */

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        boolean ok = resultCode == RESULT_OK && data != null && data.getData() != null;
        if (requestCode == REQ_FILE) {
            if (fileCallback != null) {
                fileCallback.onReceiveValue(ok ? new Uri[]{data.getData()} : null);
                fileCallback = null;
            }
        } else if (requestCode == REQ_CONTACT && ok) {
            String[] proj = {
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER};
            try (Cursor c = getContentResolver().query(data.getData(), proj, null, null, null)) {
                if (c != null && c.moveToFirst()) {
                    js("window.onContactPicked&&window.onContactPicked("
                            + JSONObject.quote(c.getString(0)) + "," + JSONObject.quote(c.getString(1)) + ")");
                }
            } catch (Exception e) {
                toast("Não deu para ler o contato.");
            }
        } else if (requestCode == REQ_SAVE) {
            if (ok && pendingSave != null) {
                try (OutputStream out = getContentResolver().openOutputStream(data.getData())) {
                    if (out == null) throw new IllegalStateException();
                    out.write(pendingSave.getBytes(StandardCharsets.UTF_8));
                    toast("Arquivo salvo.");
                } catch (Exception e) {
                    toast("Não deu para salvar o arquivo.");
                }
            }
            pendingSave = null;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQ_CAL_PERM) return;
        js("window.onCalendarPerm&&window.onCalendarPerm(" + hasCalendar() + ")");
    }

    /* ---------- utilidades ---------- */

    private void js(String code) {
        runOnUiThread(() -> web.evaluateJavascript(code, null));
    }

    private void toast(String msg) {
        js("window.appToast&&window.appToast(" + JSONObject.quote(msg) + ")");
    }

    private void openExternal(Uri u) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, u);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (ActivityNotFoundException e) {
            toast("Nenhum app abre esse link.");
        }
    }

    private boolean hasCalendar() {
        return checkSelfPermission(Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED
                && checkSelfPermission(Manifest.permission.WRITE_CALENDAR) == PackageManager.PERMISSION_GRANTED;
    }

    /* ---------- ponte com a página ---------- */

    public class Bridge {

        @JavascriptInterface
        public void pickContact() {
            runOnUiThread(() -> {
                Intent i = new Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI);
                try {
                    startActivityForResult(i, REQ_CONTACT);
                } catch (ActivityNotFoundException e) {
                    toast("Não encontrei o app de contatos.");
                }
            });
        }

        @JavascriptInterface
        public void copyText(String text) {
            runOnUiThread(() -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Agenda", text));
            });
        }

        @JavascriptInterface
        public void saveFile(String name, String content) {
            runOnUiThread(() -> {
                pendingSave = content;
                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType(name != null && name.endsWith(".csv") ? "text/csv" : "application/json");
                i.putExtra(Intent.EXTRA_TITLE, name);
                try {
                    startActivityForResult(i, REQ_SAVE);
                } catch (ActivityNotFoundException e) {
                    pendingSave = null;
                    toast("Não deu para abrir onde salvar.");
                }
            });
        }

        @JavascriptInterface
        public void requestCalendar() {
            runOnUiThread(() -> {
                if (hasCalendar()) {
                    js("window.onCalendarPerm&&window.onCalendarPerm(true)");
                } else {
                    requestPermissions(new String[]{
                            Manifest.permission.READ_CALENDAR,
                            Manifest.permission.WRITE_CALENDAR}, REQ_CAL_PERM);
                }
            });
        }

        @JavascriptInterface
        public boolean hasCalendarPermission() {
            return hasCalendar();
        }

        @JavascriptInterface
        public String listCalendars() {
            JSONArray arr = new JSONArray();
            if (!hasCalendar()) return arr.toString();
            String[] proj = {
                    CalendarContract.Calendars._ID,
                    CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
                    CalendarContract.Calendars.ACCOUNT_NAME,
                    CalendarContract.Calendars.IS_PRIMARY};
            String where = CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL + ">=?";
            String[] args = {String.valueOf(CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR)};
            try (Cursor c = getContentResolver().query(CalendarContract.Calendars.CONTENT_URI, proj, where, args, null)) {
                while (c != null && c.moveToNext()) {
                    JSONObject o = new JSONObject();
                    o.put("id", String.valueOf(c.getLong(0)));
                    o.put("name", c.getString(1) == null ? "Agenda" : c.getString(1));
                    o.put("account", c.getString(2) == null ? "" : c.getString(2));
                    o.put("primary", !c.isNull(3) && c.getInt(3) == 1);
                    arr.put(o);
                }
            } catch (Exception ignored) {
            }
            return arr.toString();
        }

        @JavascriptInterface
        public String upsertEvent(String json) {
            if (!hasCalendar()) return "";
            try {
                JSONObject o = new JSONObject(json);
                ContentResolver cr = getContentResolver();
                long calId = Long.parseLong(o.getString("calId"));
                int remind = o.optInt("remind", 60);

                ContentValues v = new ContentValues();
                v.put(CalendarContract.Events.TITLE, o.optString("title"));
                v.put(CalendarContract.Events.DESCRIPTION, o.optString("desc"));
                v.put(CalendarContract.Events.DTSTART, o.getLong("start"));
                v.put(CalendarContract.Events.DTEND, o.getLong("end"));
                v.put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().getID());
                v.put(CalendarContract.Events.HAS_ALARM, remind >= 0 ? 1 : 0);

                long id = -1;
                String ev = o.optString("evId", "");
                if (!ev.isEmpty() && eventAlive(cr, Long.parseLong(ev), calId)) {
                    Uri u = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, Long.parseLong(ev));
                    if (cr.update(u, v, null, null) > 0) id = Long.parseLong(ev);
                }
                if (id < 0) {
                    v.put(CalendarContract.Events.CALENDAR_ID, calId);
                    Uri u = cr.insert(CalendarContract.Events.CONTENT_URI, v);
                    if (u == null) return "";
                    id = ContentUris.parseId(u);
                }

                cr.delete(CalendarContract.Reminders.CONTENT_URI,
                        CalendarContract.Reminders.EVENT_ID + "=?", new String[]{String.valueOf(id)});
                if (remind >= 0) {
                    ContentValues r = new ContentValues();
                    r.put(CalendarContract.Reminders.EVENT_ID, id);
                    r.put(CalendarContract.Reminders.MINUTES, remind);
                    r.put(CalendarContract.Reminders.METHOD, CalendarContract.Reminders.METHOD_ALERT);
                    cr.insert(CalendarContract.Reminders.CONTENT_URI, r);
                }
                return String.valueOf(id);
            } catch (Exception e) {
                return "";
            }
        }

        private boolean eventAlive(ContentResolver cr, long id, long calId) {
            String[] proj = {CalendarContract.Events.DELETED, CalendarContract.Events.CALENDAR_ID};
            Uri u = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, id);
            try (Cursor c = cr.query(u, proj, null, null, null)) {
                return c != null && c.moveToFirst() && c.getInt(0) == 0 && c.getLong(1) == calId;
            } catch (Exception e) {
                return false;
            }
        }

        @JavascriptInterface
        public void deleteEvent(String evId) {
            if (!hasCalendar() || evId == null || evId.isEmpty()) return;
            try {
                Uri u = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, Long.parseLong(evId));
                getContentResolver().delete(u, null, null);
            } catch (Exception ignored) {
            }
        }

        @JavascriptInterface
        public String getEvents(double start, double end) {
            JSONArray arr = new JSONArray();
            if (!hasCalendar()) return arr.toString();
            Uri.Builder b = CalendarContract.Instances.CONTENT_URI.buildUpon();
            ContentUris.appendId(b, (long) start);
            ContentUris.appendId(b, (long) end);
            String[] proj = {
                    CalendarContract.Instances.EVENT_ID,
                    CalendarContract.Instances.TITLE,
                    CalendarContract.Instances.BEGIN,
                    CalendarContract.Instances.END,
                    CalendarContract.Instances.ALL_DAY,
                    CalendarContract.Instances.CALENDAR_DISPLAY_NAME};
            Cursor c = null;
            try {
                try {
                    c = getContentResolver().query(b.build(), proj,
                            CalendarContract.Instances.VISIBLE + "=1", null,
                            CalendarContract.Instances.BEGIN + " ASC");
                } catch (Exception e) {
                    c = getContentResolver().query(b.build(), proj, null, null,
                            CalendarContract.Instances.BEGIN + " ASC");
                }
                while (c != null && c.moveToNext()) {
                    JSONObject o = new JSONObject();
                    o.put("evId", String.valueOf(c.getLong(0)));
                    o.put("title", c.getString(1) == null ? "" : c.getString(1));
                    o.put("begin", c.getLong(2));
                    o.put("end", c.getLong(3));
                    o.put("allDay", c.getInt(4) == 1);
                    o.put("cal", c.getString(5) == null ? "" : c.getString(5));
                    arr.put(o);
                }
            } catch (Exception ignored) {
            } finally {
                if (c != null) c.close();
            }
            return arr.toString();
        }
    }
}
