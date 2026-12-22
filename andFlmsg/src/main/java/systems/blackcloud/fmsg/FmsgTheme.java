package systems.blackcloud.fmsg;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.preference.PreferenceManager;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;
import androidx.core.content.res.ResourcesCompat;

/**
 * FMSG visual theme & 4-mode color scheme controller (DAY, RED, WP, P43).
 */
public final class FmsgTheme {

    public static final String PREF_KEY = "APPTHEME";

    public static final String SCHEME_DAY = "DAY";
    public static final String SCHEME_RED = "RED";
    public static final String SCHEME_WP = "WP";
    public static final String SCHEME_P43 = "P43";

    public static final int TAB_NONE = 0;
    public static final int TAB_TERMINAL = 1;
    public static final int TAB_MODEM = 2;
    public static final int TAB_MESSAGES = 3;

    private FmsgTheme() {
    }

    public static String normalizeScheme(String raw) {
        if (raw == null || raw.isEmpty()) {
            return SCHEME_RED;
        }
        String trimmed = raw.trim().toUpperCase();
        switch (trimmed) {
            case SCHEME_DAY:
            case "2":
                return SCHEME_DAY;
            case SCHEME_WP:
                return SCHEME_WP;
            case SCHEME_P43:
            case "3":
                return SCHEME_P43;
            case SCHEME_RED:
            case "0":
            case "1":
            default:
                return SCHEME_RED;
        }
    }

    public static String getCurrentScheme(Context context) {
        SharedPreferences sp = (AndFlmsg.mysp != null)
                ? AndFlmsg.mysp
                : PreferenceManager.getDefaultSharedPreferences(context);
        String raw = sp.getString(PREF_KEY, SCHEME_RED);
        String normalized = normalizeScheme(raw);
        if (!normalized.equals(raw)) {
            sp.edit().putString(PREF_KEY, normalized).apply();
        }
        return normalized;
    }

    public static void setScheme(Context context, String scheme) {
        String normalized = normalizeScheme(scheme);
        SharedPreferences sp = (AndFlmsg.mysp != null)
                ? AndFlmsg.mysp
                : PreferenceManager.getDefaultSharedPreferences(context);
        sp.edit().putString(PREF_KEY, normalized).commit();
    }

    public static int getAppThemeResId(String scheme) {
        switch (normalizeScheme(scheme)) {
            case SCHEME_DAY:
                return R.style.Fmsg_Day;
            case SCHEME_WP:
                return R.style.Fmsg_WP;
            case SCHEME_P43:
                return R.style.Fmsg_P43;
            case SCHEME_RED:
            default:
                return R.style.Fmsg_Red;
        }
    }

    public static int getPrefsThemeResId(String scheme) {
        switch (normalizeScheme(scheme)) {
            case SCHEME_DAY:
                return R.style.Fmsg_Prefs_Day;
            case SCHEME_WP:
                return R.style.Fmsg_Prefs_WP;
            case SCHEME_P43:
                return R.style.Fmsg_Prefs_P43;
            case SCHEME_RED:
            default:
                return R.style.Fmsg_Prefs_Red;
        }
    }

    public static String applyActivityTheme(Activity activity) {
        String scheme = getCurrentScheme(activity);
        activity.setTheme(getAppThemeResId(scheme));
        return scheme;
    }

    public static String applyPrefsTheme(Activity activity) {
        String scheme = getCurrentScheme(activity);
        activity.setTheme(getPrefsThemeResId(scheme));
        return scheme;
    }

    public static String getSchemeDescription(String scheme) {
        switch (normalizeScheme(scheme)) {
            case SCHEME_DAY:
                return "DAY · Daylight Paper";
            case SCHEME_WP:
                return "WP · White Phosphor (Tubes)";
            case SCHEME_P43:
                return "P43 · Green Phosphor (Tubes)";
            case SCHEME_RED:
            default:
                return "RED · Night Vision (Eyes)";
        }
    }

    public static int resolveColor(Context context, int attrResId, int fallback) {
        TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(attrResId, tv, true)) {
            if (tv.resourceId != 0) {
                return context.getResources().getColor(tv.resourceId);
            }
            return tv.data;
        }
        return fallback;
    }

    /**
     * Computes an ARGB waterfall pixel along the active phosphor / paper color ramp.
     */
    public static int computeWaterfallPixel(String scheme, double normalized) {
        double t = normalized;
        if (t < 0.0) t = 0.0;
        if (t > 1.0) t = 1.0;

        switch (normalizeScheme(scheme)) {
            case SCHEME_DAY:
                // Warm paper (#EEEBE3) -> warm stone (#A29D91) -> ink (#121210) -> signal orange (#B83E06)
                if (t < 0.35) {
                    return lerpRgb(0xEEEBE3, 0xBDB8AC, t / 0.35);
                } else if (t < 0.75) {
                    return lerpRgb(0xBDB8AC, 0x3A3732, (t - 0.35) / 0.40);
                } else {
                    return lerpRgb(0x3A3732, 0xB83E06, (t - 0.75) / 0.25);
                }

            case SCHEME_WP:
                // Pure black (#000000) -> dark slate (#1B1E26) -> white phosphor (#C8D0DF) -> peak (#F4F8FF)
                if (t < 0.30) {
                    return lerpRgb(0x000000, 0x1E222B, t / 0.30);
                } else if (t < 0.78) {
                    return lerpRgb(0x1E222B, 0xC8D0DF, (t - 0.30) / 0.48);
                } else {
                    return lerpRgb(0xC8D0DF, 0xF4F8FF, (t - 0.78) / 0.22);
                }

            case SCHEME_P43:
                // Pure black (#000000) -> dark phosphor (#0F220B) -> P43 green (#8FD670) -> peak (#DCFABE)
                if (t < 0.30) {
                    return lerpRgb(0x000000, 0x13280E, t / 0.30);
                } else if (t < 0.78) {
                    return lerpRgb(0x13280E, 0x8FD670, (t - 0.30) / 0.48);
                } else {
                    return lerpRgb(0x8FD670, 0xDCFABE, (t - 0.78) / 0.22);
                }

            case SCHEME_RED:
            default:
                // Pure black (#000000) -> deep ember (#330906) -> scotopic red (#FF5040) -> peak (#FF7A66)
                if (t < 0.30) {
                    return lerpRgb(0x000000, 0x360B08, t / 0.30);
                } else if (t < 0.78) {
                    return lerpRgb(0x360B08, 0xFF5040, (t - 0.30) / 0.48);
                } else {
                    return lerpRgb(0xFF5040, 0xFF7A66, (t - 0.78) / 0.22);
                }
        }
    }

    private static int lerpRgb(int c0, int c1, double f) {
        if (f < 0.0) f = 0.0;
        if (f > 1.0) f = 1.0;
        int r0 = (c0 >> 16) & 0xFF;
        int g0 = (c0 >> 8) & 0xFF;
        int b0 = c0 & 0xFF;
        int r1 = (c1 >> 16) & 0xFF;
        int g1 = (c1 >> 8) & 0xFF;
        int b1 = c1 & 0xFF;
        int r = (int) Math.round(r0 + (r1 - r0) * f);
        int g = (int) Math.round(g0 + (g1 - g0) * f);
        int b = (int) Math.round(b0 + (b1 - b0) * f);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    /**
     * Binds the shared Fmsg header (4-mode switcher, overflow menu, status strip, and 3-screen tabs).
     */
    public static void bindHeader(final AndFlmsg activity, final int activeTab) {
        String currentScheme = getCurrentScheme(activity);

        Button btnDay = activity.findViewById(R.id.btn_scheme_day);
        Button btnRed = activity.findViewById(R.id.btn_scheme_red);
        Button btnWp = activity.findViewById(R.id.btn_scheme_wp);
        Button btnP43 = activity.findViewById(R.id.btn_scheme_p43);

        if (btnDay != null) {
            btnDay.setSelected(SCHEME_DAY.equals(currentScheme));
            btnDay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    activity.switchFmsgScheme(SCHEME_DAY);
                }
            });
        }
        if (btnRed != null) {
            btnRed.setSelected(SCHEME_RED.equals(currentScheme));
            btnRed.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    activity.switchFmsgScheme(SCHEME_RED);
                }
            });
        }
        if (btnWp != null) {
            btnWp.setSelected(SCHEME_WP.equals(currentScheme));
            btnWp.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    activity.switchFmsgScheme(SCHEME_WP);
                }
            });
        }
        if (btnP43 != null) {
            btnP43.setSelected(SCHEME_P43.equals(currentScheme));
            btnP43.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    activity.switchFmsgScheme(SCHEME_P43);
                }
            });
        }

        ImageButton btnMenu = activity.findViewById(R.id.btn_fmsg_menu);
        if (btnMenu != null) {
            btnMenu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View anchor) {
                    PopupMenu popup = new PopupMenu(activity, anchor);
                    popup.getMenuInflater().inflate(R.menu.menu, popup.getMenu());
                    popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                        @Override
                        public boolean onMenuItemClick(MenuItem item) {
                            return activity.onOptionsItemSelected(item);
                        }
                    });
                    popup.show();
                }
            });
        }

        Button tabTerm = activity.findViewById(R.id.nav_tab_terminal);
        Button tabModem = activity.findViewById(R.id.nav_tab_modem);
        Button tabMsgs = activity.findViewById(R.id.nav_tab_messages);

        if (tabTerm != null) {
            tabTerm.setSelected(activeTab == TAB_TERMINAL);
            tabTerm.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (activeTab != TAB_TERMINAL) {
                        activity.openFmsgTab(TAB_TERMINAL);
                    }
                }
            });
        }
        if (tabModem != null) {
            tabModem.setSelected(activeTab == TAB_MODEM);
            tabModem.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (activeTab != TAB_MODEM) {
                        activity.openFmsgTab(TAB_MODEM);
                    }
                }
            });
        }
        if (tabMsgs != null) {
            tabMsgs.setSelected(activeTab == TAB_MESSAGES);
            tabMsgs.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (activeTab != TAB_MESSAGES) {
                        activity.openFmsgTab(TAB_MESSAGES);
                    }
                }
            });
        }

        TextView callsignTv = activity.findViewById(R.id.fmsg_callsign_text);
        if (callsignTv != null) {
            String call = config.getPreferenceS("CALL", "NOCALL");
            if (call == null || call.trim().isEmpty()) {
                call = "NOCALL";
            }
            callsignTv.setText(call.trim().toUpperCase());
        }

        activity.refreshFmsgStatusStrip();
    }

    public static void updateStatusStrip(Activity activity, boolean processorOn, boolean txActive, String detail) {
        if (activity == null) return;
        TextView badge = activity.findViewById(R.id.fmsg_status_badge);
        TextView text = activity.findViewById(R.id.fmsg_status_text);
        TextView callsignTv = activity.findViewById(R.id.fmsg_callsign_text);

        if (callsignTv != null) {
            String call = config.getPreferenceS("CALL", "NOCALL");
            if (call == null || call.trim().isEmpty()) call = "NOCALL";
            callsignTv.setText(call.trim().toUpperCase());
        }

        if (badge != null) {
            if (!processorOn) {
                badge.setText("OFF");
                badge.setBackgroundResource(R.drawable.fmsg_badge_off);
                badge.setTextColor(resolveColor(activity, R.attr.fmsgMuted, 0xFF888888));
            } else if (txActive) {
                badge.setText("TX");
                badge.setBackgroundResource(R.drawable.fmsg_badge_tx);
                badge.setTextColor(resolveColor(activity, R.attr.fmsgOnAccent, 0xFF000000));
            } else {
                badge.setText("RX");
                badge.setBackgroundResource(R.drawable.fmsg_badge_rx);
                badge.setTextColor(resolveColor(activity, R.attr.fmsgAccent, 0xFFFF7A66));
            }
        }

        if (text != null && detail != null) {
            text.setText(detail.toUpperCase());
        }
    }

    private static final String BANNER_TAG = "FMSG_HUD_BANNER";
    private static final String SPLASH_TAG = "FMSG_LAUNCH_SPLASH";
    private static boolean hasShownColdSplash = false;

    /**
     * Shows the branded FMSG splash overlay once per cold process launch, styled in the active color scheme.
     */
    public static void showColdStartSplash(final Activity activity) {
        if (activity == null || hasShownColdSplash) {
            return;
        }
        hasShownColdSplash = true;
        try {
            final ViewGroup content = activity.findViewById(android.R.id.content);
            if (content == null) return;
            View existing = content.findViewWithTag(SPLASH_TAG);
            if (existing != null) {
                content.removeView(existing);
            }

            final View splash = LayoutInflater.from(activity).inflate(R.layout.fmsg_splash, content, false);
            splash.setTag(SPLASH_TAG);

            final Runnable dismissAction = new Runnable() {
                private boolean dismissed = false;

                @Override
                public void run() {
                    if (dismissed) return;
                    dismissed = true;
                    splash.animate()
                            .alpha(0f)
                            .setDuration(220L)
                            .withEndAction(new Runnable() {
                                @Override
                                public void run() {
                                    if (splash.getParent() == content) {
                                        content.removeView(splash);
                                    }
                                }
                            })
                            .start();
                }
            };

            splash.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismissAction.run();
                }
            });

            content.addView(splash, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT));
            splash.postDelayed(dismissAction, 1300L);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Displays a night-vision-safe tactical HUD banner inside the activity window instead of a bright white OS Toast.
     */
    public static void showBanner(final Activity activity, final String message, final int gravity) {
        if (activity == null || message == null || message.trim().isEmpty()) {
            return;
        }
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    final ViewGroup content = activity.findViewById(android.R.id.content);
                    if (content == null) return;
                    View existing = content.findViewWithTag(BANNER_TAG);
                    if (existing != null) {
                        content.removeView(existing);
                    }

                    float density = activity.getResources().getDisplayMetrics().density;
                    int surface = resolveColor(activity, R.attr.fmsgSurface, 0xFF000000);
                    int accent = resolveColor(activity, R.attr.fmsgAccent, 0xFFFF7A66);
                    int textCol = resolveColor(activity, R.attr.fmsgText, 0xFFFF5040);

                    final TextView banner = new TextView(activity);
                    banner.setTag(BANNER_TAG);
                    banner.setText(message.trim().toUpperCase());
                    banner.setTextColor(textCol);
                    banner.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                    banner.setLetterSpacing(0.08f);
                    banner.setGravity(Gravity.CENTER);
                    int padH = Math.round(14f * density);
                    int padV = Math.round(9f * density);
                    banner.setPadding(padH, padV, padH, padV);

                    try {
                        Typeface mono = ResourcesCompat.getFont(activity, R.font.geist_mono);
                        if (mono != null) banner.setTypeface(mono, Typeface.BOLD);
                    } catch (Throwable ignored) {
                        banner.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
                    }

                    GradientDrawable bg = new GradientDrawable();
                    bg.setShape(GradientDrawable.RECTANGLE);
                    bg.setCornerRadius(0f);
                    bg.setColor(surface);
                    bg.setStroke(Math.max(1, Math.round(1.2f * density)), accent);
                    banner.setBackground(bg);

                    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.WRAP_CONTENT,
                            FrameLayout.LayoutParams.WRAP_CONTENT);
                    lp.gravity = Gravity.CENTER_HORIZONTAL | gravity;
                    int marginH = Math.round(20f * density);
                    int marginV = Math.round(96f * density);
                    lp.setMargins(marginH, marginV, marginH, marginV);

                    content.addView(banner, lp);
                    banner.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (banner.getParent() == content) {
                                content.removeView(banner);
                            }
                        }
                    }, 1800);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static void styleWebView(WebView webView, Context context) {
        if (webView == null || context == null) return;
        int ground = resolveColor(context, R.attr.fmsgGround, 0xFF000000);
        webView.setBackgroundColor(ground);
    }

    /**
     * Returns a display-only HTML string injected with Fmsg theme CSS for the active scheme.
     * Does NOT mutate the underlying message/form file content used for radio TX or sharing.
     */
    public static String styleHtmlForWebView(Context context, String rawHtml) {
        if (rawHtml == null) return "";
        String scheme = getCurrentScheme(context);
        String ground, surface, surfaceActive, text, muted, accent, onAccent, line, lineStrong;

        switch (scheme) {
            case SCHEME_DAY:
                ground = "#EEEBE3";
                surface = "#E3DFD5";
                surfaceActive = "#DFCBBF";
                text = "#121210";
                muted = "#57534B";
                accent = "#B83E06";
                onAccent = "#EEEBE3";
                line = "#C9C5BB";
                lineStrong = "#7B776F";
                break;
            case SCHEME_WP:
                ground = "#000000";
                surface = "#0B0C10";
                surfaceActive = "#1B1E26";
                text = "#C8D0DF";
                muted = "#8C93A2";
                accent = "#F4F8FF";
                onAccent = "#000000";
                line = "#2B2E36";
                lineStrong = "#6F7685";
                break;
            case SCHEME_P43:
                ground = "#000000";
                surface = "#060B05";
                surfaceActive = "#152411";
                text = "#8FD670";
                muted = "#669654";
                accent = "#DCFABE";
                onAccent = "#000000";
                line = "#26361E";
                lineStrong = "#588547";
                break;
            case SCHEME_RED:
            default:
                ground = "#000000";
                surface = "#120403";
                surfaceActive = "#2B0B08";
                text = "#FF5040";
                muted = "#DC3C2E";
                accent = "#FF7A66";
                onAccent = "#000000";
                line = "#3E1814";
                lineStrong = "#993228";
                break;
        }

        String css = "<style id=\"fmsg-webview-theme\">"
                + "html,body{background:" + ground + " !important;color:" + text + " !important;"
                + "font-family:ui-monospace,SFMono-Regular,Menlo,Monaco,Consolas,monospace !important;"
                + "font-size:13px;line-height:1.45;margin:8px;}"
                + "table{border-collapse:collapse !important;border-color:" + lineStrong + " !important;background:" + ground + " !important;max-width:100%;}"
                + "td,th{border-color:" + line + " !important;color:" + text + " !important;padding:6px 8px !important;}"
                + "td[bgcolor],th[bgcolor],tr[bgcolor]{background:" + surfaceActive + " !important;color:" + accent + " !important;"
                + "letter-spacing:0.06em;text-transform:uppercase;border-color:" + lineStrong + " !important;}"
                + "input[type=text],input[type=number],input[type=email],input:not([type]),textarea,select{"
                + "background:" + surface + " !important;color:" + text + " !important;"
                + "border:1px solid " + lineStrong + " !important;border-radius:0 !important;"
                + "padding:6px 8px !important;font-family:ui-monospace,monospace !important;font-size:13px !important;"
                + "box-sizing:border-box;max-width:100%;}"
                + "input:focus,textarea:focus,select:focus{outline:1px solid " + accent + " !important;border-color:" + accent + " !important;}"
                + "input[type=button],input[type=submit],input[type=reset],button{"
                + "background:" + accent + " !important;color:" + onAccent + " !important;"
                + "border:1px solid " + accent + " !important;border-radius:0 !important;"
                + "padding:6px 12px !important;margin:4px 4px 4px 0 !important;"
                + "font-family:ui-monospace,monospace !important;font-weight:700 !important;"
                + "letter-spacing:0.08em !important;text-transform:uppercase !important;}"
                + "a{color:" + accent + " !important;}"
                + "hr{border:0;border-top:1px solid " + lineStrong + " !important;}"
                + "</style>";

        String lower = rawHtml.toLowerCase();
        int headEnd = lower.indexOf("</head>");
        if (headEnd >= 0) {
            return rawHtml.substring(0, headEnd) + css + rawHtml.substring(headEnd);
        }
        int bodyStart = lower.indexOf("<body");
        if (bodyStart >= 0) {
            return css + rawHtml;
        }
        return "<!DOCTYPE html><html><head><meta charset=\"UTF-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
                + css + "</head><body>" + rawHtml + "</body></html>";
    }
}
