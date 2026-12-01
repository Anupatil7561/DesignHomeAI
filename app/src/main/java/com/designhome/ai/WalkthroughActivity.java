package com.designhome.ai;

import android.graphics.Color;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class WalkthroughActivity extends AppCompatActivity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON, WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        enterImmersiveMode();

        LayoutModel layout =
                (LayoutModel) getIntent()
                        .getSerializableExtra("layout");

        String exterior =
                getIntent().getStringExtra("exterior");

        String interior =
                getIntent().getStringExtra("interior");

        if (exterior == null) {
            exterior = "Classic";
        }

        if (interior == null) {
            interior = "Luxury";
        }

        webView = new WebView(this);

        WebSettings settings =
                webView.getSettings();

        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);

        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);

        settings.setSupportZoom(false);

        webView.setBackgroundColor(
                Color.BLACK
        );

        webView.setLayerType(
                WebView.LAYER_TYPE_HARDWARE,
                null
        );

        webView.setWebViewClient(
                new WebViewClient()
        );

        webView.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void exitWalkthrough() {
                runOnUiThread(() -> finish());
            }
        }, "AndroidBridge");

        String html;

        try {

            html =
                    readAsset(
                            "walkthrough.html"
                    );

            html =
                    html.replace(
                            "__LAYOUT_JSON__",
                            buildLayoutJson(layout)
                    );

            html =
                    html.replace(
                            "__LAYOUT_NAME_JSON__",
                            quoteJson(
                                    layout != null && layout.name != null
                                            ? layout.name
                                            : "Dream Home"
                            )
                    );

            html =
                    html.replace(
                            "__EXTERIOR_JSON__",
                            quoteJson(exterior)
                    );

            html =
                    html.replace(
                            "__INTERIOR_JSON__",
                            quoteJson(interior)
                    );

        } catch (Exception e) {

            html =
                    "<html><body style='background:black;color:white'>" +
                            "<h3>3D failed to load</h3>" +
                            "<p>" +
                            escapeHtml(e.getMessage()) +
                            "</p>" +
                            "</body></html>";
        }

        webView.loadDataWithBaseURL(
                "https://designhome.local/",
                html,
                "text/html",
                "UTF-8",
                null
        );

        setContentView(webView);
    }


    private String readAsset(
            String filename
    ) throws Exception {

        InputStream input =
                getAssets().open(filename);

        BufferedReader reader =
                new BufferedReader(
                        new InputStreamReader(
                                input,
                                StandardCharsets.UTF_8
                        )
                );

        StringBuilder builder =
                new StringBuilder();

        String line;

        while (
                (line = reader.readLine())
                        != null
        ) {

            builder
                    .append(line)
                    .append("\n");
        }

        reader.close();

        return builder.toString();
    }


    private String buildLayoutJson(LayoutModel layout) {
        if (layout == null) {
            return "{\"plotWidth\":40,\"plotLength\":60,\"floors\":1,\"rooms\":[],\"doors\":[],\"windows\":[],\"connections\":[]}";
        }

        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"plotWidth\":").append(layout.plotWidth).append(",");
        json.append("\"plotLength\":").append(layout.plotLength).append(",");
        json.append("\"floors\":").append(layout.floors).append(",");
        json.append("\"bedrooms\":").append(layout.bedrooms).append(",");
        json.append("\"bathrooms\":").append(layout.bathrooms).append(",");

        json.append("\"rooms\":[");
        if (layout.rooms != null) {
            for (int i = 0; i < layout.rooms.size(); i++) {
                LayoutModel.Room room = layout.rooms.get(i);
                if (i > 0) json.append(",");
                json.append("{");
                json.append("\"name\":").append(quoteJson(room.name)).append(",");
                json.append("\"type\":").append(quoteJson(room.type)).append(",");
                json.append("\"x\":").append(room.x).append(",");
                json.append("\"y\":").append(room.y).append(",");
                json.append("\"width\":").append(room.width).append(",");
                json.append("\"height\":").append(room.height).append(",");
                json.append("\"floor\":").append(room.floor).append(",");
                json.append("\"circulation\":").append(room.circulation).append(",");
                json.append("\"exteriorAccess\":").append(room.exteriorAccess).append(",");
                json.append("\"zone\":").append(quoteJson(room.zone));
                json.append("}");
            }
        }
        json.append("],");

        json.append("\"doors\":[");
        if (layout.doors != null) {
            for (int i = 0; i < layout.doors.size(); i++) {
                LayoutModel.Door d = layout.doors.get(i);
                if (i > 0) json.append(",");
                json.append("{");
                json.append("\"fromRoom\":").append(quoteJson(d.fromRoom)).append(",");
                json.append("\"toRoom\":").append(quoteJson(d.toRoom)).append(",");
                json.append("\"x\":").append(d.x).append(",");
                json.append("\"y\":").append(d.y).append(",");
                json.append("\"width\":").append(d.width).append(",");
                json.append("\"side\":").append(quoteJson(d.side)).append(",");
                json.append("\"type\":").append(quoteJson(d.type)).append(",");
                json.append("\"swing\":").append(quoteJson(d.swing));
                json.append("}");
            }
        }
        json.append("],");

        json.append("\"windows\":[");
        if (layout.windows != null) {
            for (int i = 0; i < layout.windows.size(); i++) {
                LayoutModel.Window w = layout.windows.get(i);
                if (i > 0) json.append(",");
                json.append("{");
                json.append("\"roomName\":").append(quoteJson(w.roomName)).append(",");
                json.append("\"x\":").append(w.x).append(",");
                json.append("\"y\":").append(w.y).append(",");
                json.append("\"width\":").append(w.width).append(",");
                json.append("\"height\":").append(w.height).append(",");
                json.append("\"side\":").append(quoteJson(w.side)).append(",");
                json.append("\"type\":").append(quoteJson(w.type));
                json.append("}");
            }
        }
        json.append("],");

        json.append("\"connections\":[");
        if (layout.connections != null) {
            for (int i = 0; i < layout.connections.size(); i++) {
                LayoutModel.Connection c = layout.connections.get(i);
                if (i > 0) json.append(",");
                json.append("{");
                json.append("\"fromRoom\":").append(quoteJson(c.fromRoom)).append(",");
                json.append("\"toRoom\":").append(quoteJson(c.toRoom)).append(",");
                json.append("\"type\":").append(quoteJson(c.type));
                json.append("}");
            }
        }
        json.append("]");
        json.append("}");
        return json.toString();
    }

    private String quoteJson(String value) {
        return "\"" + escapeJson(value) + "\"";
    }

    private String escapeJson(
            String value
    ) {

        if (value == null) {
            return "";
        }

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", " ")
                .replace("\r", " ");
    }


    private String escapeJs(
            String value
    ) {

        if (value == null) {
            return "";
        }

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", " ")
                .replace("\r", " ");
    }


    private String escapeHtml(
            String value
    ) {

        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }


    private void enterImmersiveMode() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }

    @Override
    protected void onDestroy() {

        if (webView != null) {

            webView.loadUrl(
                    "about:blank"
            );

            webView.stopLoading();

            webView.clearHistory();

            webView.removeAllViews();

            webView.destroy();

            webView = null;
        }

        super.onDestroy();
    }
}