package com.bholalive;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import com.startapp.sdk.adsbase.StartAppSDK;
import android.os.Message;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Scanner;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    private static final String HOME = "http://www.fawanews.sc/";
    private static final String SITE = "fawanews.sc";
    private static final String LINKS_URL =
        "https://raw.githubusercontent.com/Mchris08/Bhola-Live/main/links.json";

    private static final String[] AD_HOSTS = {
        "doubleclick.net", "googlesyndication.com", "googleadservices.com",
        "google-analytics.com", "googletagmanager.com", "googletagservices.com",
        "popads.net", "popcash.net", "propellerads.com", "propellerclick.com",
        "adsterra.com", "exoclick.com", "exosrv.com", "juicyads.com",
        "onclickads.net", "clickadu.com", "hilltopads.net", "adcash.com",
        "revcontent.com", "taboola.com", "outbrain.com", "mgid.com",
        "adnxs.com", "ad-maven.com", "admaven.com", "pubfuture.com",
        "adsco.re", "adskeeper.com", "monetag.com", "profitablegatecpm.com",
        "highperformanceformat.com", "effectivegatecpm.com", "trafficstars.com",
        "trafficjunky.net", "a-ads.com", "bidvertiser.com", "yllix.com",
        "richads.com", "adsterratools.com", "clickaine.com", "pushnami.com",
        "onesignal.com", "push-sdk.com", "notix.io", "realsrv.com",
        "tsyndicate.com", "syndication.exoclick.com", "ads.yahoo.com",
        "amazon-adsystem.com", "criteo.com", "pubmatic.com", "rubiconproject.com",
        "openx.net", "smartadserver.com", "casalemedia.com", "yandex.ru/ads",
        "histats.com", "statcounter.com", "adf.ly", "shorte.st", "bc.vc",
        "ero-advertising.com", "plugrush.com", "zeropark.com", "popunderjs.com"
    };

    private static final String[] EXTRA_HOSTS = {
        "magsrv.com", "oclasrv.com", "onclkds.com", "dolohen.com", "acscdn.com",
        "clickadilla.com", "evadav.com", "hilltopads.com", "adtng.com",
        "bidswitch.net", "teads.tv", "adform.net", "adroll.com", "quantserve.com",
        "scorecardresearch.com", "media.net", "yieldmo.com", "triplelift.com",
        "sharethrough.com", "zedo.com", "adspyglass.com", "pushground.com"
    };

    private static final String[] AD_PATHS = {
        "/ads/", "/ad/", "adserver", "popunder", "pop-under", "/banner", "adsbygoogle",
        "/pagead/", "prebid", "/vast", "/popup", "/native", "/invoke.js", "/atag.js",
        "/pop.js", "/tag.min.js"
    };

    private static final String CLEAN_JS =
        "(function(){" +
        "window.open=function(){return null;};" +
        "var css='[id*=\"ad-\" i],[id^=\"ad_\" i],[class*=\"adsbygoogle\" i],[class*=\"popup\" i]," +
        "[class*=\"banner\" i],[id*=\"banner\" i],[class*=\"advert\" i],[id*=\"advert\" i]," +
        "[class*=\"sponsor\" i],[id*=\"taboola\" i],[class*=\"taboola\" i],[id*=\"outbrain\" i]," +
        "[class*=\"native-ad\" i],[id*=\"native-ad\" i],[class*=\"sticky-ad\" i]," +
        "ins.adsbygoogle,iframe[src*=\"ads\"],a[href*=\"popunder\"]{display:none!important;}';" +
        "var st=document.createElement('style');st.innerHTML=css;document.head.appendChild(st);" +
        "function climb(e){var n=e;while(n.parentElement&&n.parentElement!==document.body&&n.parentElement.textContent.length<=n.textContent.length+30){n=n.parentElement;}return n;}" +
        "function clean(){" +
        "var els=document.querySelectorAll('div,p,span,section,a,center,marquee,h1,h2,h3,h4,li,b,strong');" +
        "for(var i=0;i<els.length;i++){var e=els[i];var t=(e.textContent||'').toLowerCase();" +
        "if(t.length<600&&t.indexOf('domain has changed')>-1&&e.style.display!=='none'){climb(e).style.display='none';}}" +
        "var all=document.querySelectorAll('div,a');" +
        "for(var j=0;j<all.length;j++){var o=all[j];var cs=getComputedStyle(o);" +
        "if(cs.position==='fixed'&&o.offsetWidth>=innerWidth*0.9&&o.offsetHeight>=innerHeight*0.9&&(o.textContent||'').trim().length<5&&!o.querySelector('video,iframe')){o.remove();}}" +
        "}" +
        "clean();var tm=null;" +
        "new MutationObserver(function(){if(tm)return;tm=setTimeout(function(){tm=null;clean();},300);}).observe(document.documentElement,{childList:true,subtree:true});" +
        "})();";

    private WebView webView;
    private FrameLayout fullscreenContainer;
    private View customView;
    private android.widget.Button followBtn;
    private LinearLayout searchBar;
    private EditText searchInput;
    private ImageButton searchBtn;
    private WebChromeClient.CustomViewCallback customCallback;

    private boolean isAdHost(String host) {
        if (host == null) return false;
        host = host.toLowerCase();
        for (String ad : AD_HOSTS) {
            if (host.contains(ad)) return true;
        }
        for (String ad : EXTRA_HOSTS) {
            if (host.contains(ad)) return true;
        }
        return false;
    }

    private boolean isAdPath(Uri uri) {
        String full = uri.toString().toLowerCase();
        for (String p : AD_PATHS) {
            if (full.contains(p)) return true;
        }
        return false;
    }

    private boolean isSiteHost(String host) {
        return host != null && (host.equals(SITE) || host.endsWith("." + SITE));
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StartAppSDK.init(this, "211956265", false);
        StartAppSDK.setTestAdsEnabled(true);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webview);
        fullscreenContainer = findViewById(R.id.fullscreen_container);
        followBtn = findViewById(R.id.follow_btn);
        searchBar = findViewById(R.id.search_bar);
        searchInput = findViewById(R.id.search_input);
        searchBtn = findViewById(R.id.search_btn);

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setSupportMultipleWindows(false);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        s.setUserAgentString(s.getUserAgentString().replace("; wv", ""));
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String scheme = uri.getScheme();
                String host = uri.getHost();
                return !(("http".equals(scheme) || "https".equals(scheme)) && isSiteHost(host));
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri u = request.getUrl();
                if (isAdHost(u.getHost()) || (!isSiteHost(u.getHost()) && isAdPath(u))) {
                    return new WebResourceResponse("text/plain", "utf-8",
                            new ByteArrayInputStream(new byte[0]));
                }
                return super.shouldInterceptRequest(view, request);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                view.evaluateJavascript(CLEAN_JS, null);
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog,
                                          boolean isUserGesture, Message resultMsg) {
                return false;
            }

            @Override
            public void onShowCustomView(View view, CustomViewCallback callback) {
                if (customView != null) {
                    callback.onCustomViewHidden();
                    return;
                }
                customView = view;
                customCallback = callback;
                fullscreenContainer.addView(view, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
                fullscreenContainer.setVisibility(View.VISIBLE);
                webView.setVisibility(View.GONE);
                searchBar.setVisibility(View.GONE);
                followBtn.setVisibility(View.GONE);
                configureImmersiveMode(true);
            }

            @Override
            public void onHideCustomView() {
                hideCustomView();
            }
        });

        followBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadSocialLinks();
            }
        });

        View.OnClickListener doSearch = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String q = searchInput.getText().toString().trim();
                if (q.isEmpty()) return;
                String js = "(function(){" +
                    "var q=" + org.json.JSONObject.quote(q) + ";" +
                    "var marks=document.querySelectorAll('mark.bhola-hl');" +
                    "for(var i=0;i<marks.length;i++){var p=marks[i].parentNode;marks[i].replaceWith(document.createTextNode(marks[i].textContent));p.normalize();}" +
                    "if(!q)return '0';" +
                    "var walker=document.createTreeWalker(document.body,NodeFilter.SHOW_TEXT,null,false);" +
                    "var nodes=[],n;" +
                    "while(n=walker.nextNode()){if(n.nodeValue&&n.nodeValue.trim().length>0)nodes.push(n);}" +
                    "var count=0,first=null;" +
                    "var rx=new RegExp(q.replace(/[.*+?^${}()|[\\]\\\\]/g,'\\\\$&'),'gi');" +
                    "for(var j=0;j<nodes.length;j++){" +
                    "var t=nodes[j].nodeValue;if(!rx.test(t))continue;rx.lastIndex=0;" +
                    "var frag=document.createDocumentFragment(),last=0,m;" +
                    "while((m=rx.exec(t))!==null){" +
                    "frag.appendChild(document.createTextNode(t.slice(last,m.index)));" +
                    "var mk=document.createElement('mark');mk.className='bhola-hl';" +
                    "mk.style.background='#FFD54F';mk.style.color='#000';" +
                    "mk.textContent=m[0];frag.appendChild(mk);last=m.index+m[0].length;count++;" +
                    "if(!first)first=mk;}" +
                    "frag.appendChild(document.createTextNode(t.slice(last)));" +
                    "nodes[j].parentNode.replaceChild(frag,nodes[j]);}" +
                    "if(first)first.scrollIntoView({behavior:'smooth',block:'center'});" +
                    "return String(count);" +
                    "})();";
                webView.evaluateJavascript(js, new android.webkit.ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {
                        String count = value == null ? "0" : value.replace("\"", "");
                        if ("0".equals(count)) {
                            Toast.makeText(MainActivity.this, "No matches found",
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(MainActivity.this, count + " match(es) found",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
                searchInput.clearFocus();
            }
        };
        searchBtn.setOnClickListener(doSearch);
        searchInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, android.view.KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    doSearch.onClick(v);
                    return true;
                }
                return false;
            }
        });

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl(HOME);
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (customView != null) {
                    hideCustomView();
                } else if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    finish();
                }
            }
        });
    }

    private String logoHost(String url) {
        String h = Uri.parse(url).getHost();
        if (h == null) return "google.com";
        h = h.toLowerCase();
        if (h.startsWith("www.")) h = h.substring(4);
        if (h.equals("wa.me") || h.equals("api.whatsapp.com")) return "whatsapp.com";
        if (h.equals("t.me")) return "telegram.org";
        if (h.equals("youtu.be")) return "youtube.com";
        if (h.equals("fb.me") || h.equals("fb.com")) return "facebook.com";
        if (h.equals("vm.tiktok.com")) return "tiktok.com";
        return h;
    }

    private void loadSocialLinks() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    HttpURLConnection c = (HttpURLConnection) new URL(LINKS_URL).openConnection();
                    c.setConnectTimeout(8000);
                    c.setReadTimeout(8000);
                    InputStream in = c.getInputStream();
                    Scanner sc = new Scanner(in, "UTF-8").useDelimiter("\\A");
                    String body = sc.hasNext() ? sc.next() : "[]";
                    in.close();
                    JSONArray arr = new JSONArray(body);
                    final String[] names = new String[arr.length()];
                    final String[] urls = new String[arr.length()];
                    final Bitmap[] icons = new Bitmap[arr.length()];
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject o = arr.getJSONObject(i);
                        names[i] = o.getString("name");
                        urls[i] = o.getString("url");
                        try {
                            URL iu = new URL("https://www.google.com/s2/favicons?sz=128&domain="
                                    + logoHost(urls[i]));
                            HttpURLConnection ic = (HttpURLConnection) iu.openConnection();
                            ic.setConnectTimeout(6000);
                            ic.setReadTimeout(6000);
                            InputStream is = ic.getInputStream();
                            icons[i] = BitmapFactory.decodeStream(is);
                            is.close();
                        } catch (Exception ignored) {
                        }
                    }
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            showLinks(names, urls, icons);
                        }
                    });
                } catch (Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(MainActivity.this,
                                    "Could not load links", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        }).start();
    }

    private void showLinks(final String[] names, final String[] urls, final Bitmap[] icons) {
        final float d = getResources().getDisplayMetrics().density;
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_list_item_1, names) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                LinearLayout row = new LinearLayout(MainActivity.this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                int pad = (int) (16 * d);
                row.setPadding(pad, pad / 2, pad, pad / 2);
                ImageView iv = new ImageView(MainActivity.this);
                if (icons[position] != null) iv.setImageBitmap(icons[position]);
                row.addView(iv, new LinearLayout.LayoutParams((int) (40 * d), (int) (40 * d)));
                TextView tv = new TextView(MainActivity.this);
                tv.setText(names[position]);
                tv.setTextSize(18);
                tv.setPadding(pad, 0, 0, 0);
                row.addView(tv);
                return row;
            }
        };
        new AlertDialog.Builder(this)
                .setTitle("Follow us")
                .setAdapter(adapter, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dlg, int which) {
                        try {
                            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(urls[which])));
                        } catch (Exception ignored) {
                        }
                    }
                })
                .show();
    }

    private void hideCustomView() {
        if (customView == null) return;
        fullscreenContainer.removeView(customView);
        fullscreenContainer.setVisibility(View.GONE);
        webView.setVisibility(View.VISIBLE);
        searchBar.setVisibility(View.VISIBLE);
        followBtn.setVisibility(View.VISIBLE);
        customView = null;
        if (customCallback != null) customCallback.onCustomViewHidden();
        customCallback = null;
        configureImmersiveMode(false);
    }

    private void configureImmersiveMode(boolean on) {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), !on);
        WindowInsetsControllerCompat c =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (on) {
            c.setSystemBarsBehavior(
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            c.hide(WindowInsetsCompat.Type.systemBars());
        } else {
            c.show(WindowInsetsCompat.Type.systemBars());
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webView.saveState(outState);
    }

    @Override
    protected void onPause() {
        super.onPause();
        webView.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        webView.onResume();
    }
}
