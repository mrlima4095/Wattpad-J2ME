package wattpad.store;

import cc.nnproject.json.JSON;
import cc.nnproject.json.JSONException;
import cc.nnproject.json.JSONObject;
import javax.microedition.rms.RecordStoreException;
import wattpad.util.Lang;
import wattpad.util.Utils;

/** Persistent settings for the standalone Wattpad MIDlet (RMS-backed). */
public class SettingsManager {
  private static final int SETTINGS_ID = 1;
  private static SettingsManager instance;

  private final JsonRecordStore storage;
  private JSONObject cachedSettings;

  private String currentLanguage;
  private String currentImageProxy;
  private String currentWattpadPath;
  private int currentWattpadPageChars;
  private int currentWattpadMature;
  private int currentWattpadLanguage;
  private int currentThumbnails;
  private String currentHttpProxy;

  public static synchronized SettingsManager getInstance() {
    if (instance == null) {
      instance = new SettingsManager();
    }
    return instance;
  }

  private SettingsManager() {
    storage =
        new JsonRecordStore(
            Configuration.STORAGE_SETTINGS, SETTINGS_ID, createDefaultSettings().toString());
  }

  private JSONObject settings() {
    if (cachedSettings == null) {
      cachedSettings = getSettingsJSON();
    }
    return cachedSettings;
  }

  private JSONObject getSettingsJSON() {
    try {
      return JSON.getObject(storage.load());
    } catch (Exception e) {
      return createDefaultSettings();
    }
  }

  public static JSONObject createDefaultSettings() {
    JSONObject settings = new JSONObject();
    settings.put("language", "en");
    settings.put("imageProxy", Configuration.DEFAULT_IMAGE_PROXY);
    settings.put("wattpadPath", Configuration.DEFAULT_WATTPAD_PATH);
    settings.put("wattpadPageChars", Configuration.DEFAULT_WATTPAD_PAGE_CHARS);
    settings.put("wattpadMature", Configuration.WATTPAD_MATURE_OFF);
    settings.put("wattpadLanguage", 0);
    settings.put("thumbnails", Configuration.THUMBNAILS_ON);
    settings.put("httpProxy", Configuration.DEFAULT_HTTP_PROXY);
    return settings;
  }

  private void ensureDefaults() throws JSONException {
    JSONObject settings = getSettingsJSON();
    boolean changed = false;
    String[] keys = new String[] {
      "language", "imageProxy", "wattpadPath", "wattpadPageChars",
      "wattpadMature", "wattpadLanguage", "thumbnails", "httpProxy"
    };
    JSONObject def = createDefaultSettings();
    for (int i = 0; i < keys.length; i++) {
      if (!settings.has(keys[i])) {
        settings.put(keys[i], def.get(keys[i]));
        changed = true;
      }
    }
    // Older builds stored an empty proxy and sent https URLs straight to Wattpad, which fails on
    // most phones. Fill it once with the default; after that an empty value is a deliberate opt-out.
    if (!settings.has("proxyMigrated")) {
      String storedProxy = settings.getString("httpProxy", "");
      if (storedProxy == null || storedProxy.length() == 0) {
        settings.put("httpProxy", Configuration.DEFAULT_HTTP_PROXY);
        changed = true;
      }
      settings.put("proxyMigrated", 1);
      changed = true;
    }
    if (changed) {
      saveSettings(settings);
    }
  }

  public void loadSettings() {
    try {
      ensureDefaults();
    } catch (JSONException e) {
    }
    JSONObject settings = settings();
    currentLanguage = settings.getString("language", "en");
    currentImageProxy = settings.getString("imageProxy", Configuration.DEFAULT_IMAGE_PROXY);
    currentWattpadPath = settings.getString("wattpadPath", Configuration.DEFAULT_WATTPAD_PATH);
    currentWattpadPageChars = settings.getInt("wattpadPageChars", Configuration.DEFAULT_WATTPAD_PAGE_CHARS);
    currentWattpadMature = settings.getInt("wattpadMature", Configuration.WATTPAD_MATURE_OFF);
    currentWattpadLanguage = settings.getInt("wattpadLanguage", 0);
    currentThumbnails = settings.getInt("thumbnails", Configuration.THUMBNAILS_ON);
    currentHttpProxy = settings.getString("httpProxy", Configuration.DEFAULT_HTTP_PROXY);
  }

  private synchronized void saveSettings(JSONObject settings) {
    try {
      cachedSettings = settings;
      storage.save(settings.toString());
    } catch (RecordStoreException e) {
    }
  }

  public String getCurrentLanguage() { return currentLanguage == null ? "en" : currentLanguage; }
  public void saveCurrentLanguage(String v) throws JSONException { JSONObject s=settings(); s.put("language", v); saveSettings(s); currentLanguage=v; Lang.setLang(v);} 

  public String getImageProxy() { return currentImageProxy == null || currentImageProxy.length()==0 ? Configuration.DEFAULT_IMAGE_PROXY : currentImageProxy; }
  public void saveImageProxy(String v) throws JSONException { JSONObject s=settings(); s.put("imageProxy", v); saveSettings(s); currentImageProxy=v; }

  public String getWattpadPath() { return currentWattpadPath == null || currentWattpadPath.length()==0 ? Configuration.DEFAULT_WATTPAD_PATH : currentWattpadPath; }
  public void saveWattpadPath(String v) throws JSONException { JSONObject s=settings(); s.put("wattpadPath", v); saveSettings(s); currentWattpadPath=v; }

  public int getWattpadPageChars() { return currentWattpadPageChars; }
  public void saveWattpadPageChars(int v) throws JSONException { if (v<0) v=0; if (v>Configuration.WATTPAD_PAGE_CHARS_MAX) v=Configuration.WATTPAD_PAGE_CHARS_MAX; JSONObject s=settings(); s.put("wattpadPageChars", v); saveSettings(s); currentWattpadPageChars=v; }

  public int getCurrentWattpadMature() { return currentWattpadMature; }
  public void saveCurrentWattpadMature(int v) throws JSONException { JSONObject s=settings(); s.put("wattpadMature", v); saveSettings(s); currentWattpadMature=v; }
  public void saveWattpadMature(int v) throws JSONException { saveCurrentWattpadMature(v); }

  public int getWattpadLanguage() { return currentWattpadLanguage; }
  public void saveWattpadLanguage(int v) throws JSONException { JSONObject s=settings(); s.put("wattpadLanguage", v); saveSettings(s); currentWattpadLanguage=v; }

  public int getCurrentThumbnails() { return currentThumbnails; }
  public void saveCurrentThumbnails(int v) throws JSONException { JSONObject s=settings(); s.put("thumbnails", v); saveSettings(s); currentThumbnails=v; }

  /** API proxy URL; empty disables proxying (devices that can do HTTPS natively). */
  public String getHttpProxy() {
    return currentHttpProxy == null ? Configuration.DEFAULT_HTTP_PROXY : currentHttpProxy;
  }

  public void saveHttpProxy(String v) throws JSONException {
    String value = v == null ? "" : v.trim();
    JSONObject s = settings();
    s.put("httpProxy", value);
    saveSettings(s);
    currentHttpProxy = value;
  }

  private static String proxyPrefix(String proxy) {
    String value = proxy == null ? "" : proxy.trim();
    if (value.length() == 0) {
      return "";
    }
    if (value.endsWith("?") || value.endsWith("&") || value.endsWith("=")) {
      return value;
    }
    return value + "?";
  }

  /**
   * Routes an https URL through the configured http proxy. "?url=" style proxies receive the target
   * URL-encoded; raw "?..." proxies receive it verbatim, matching the server helpers.
   */
  public String routeHttp(String url) {
    if (url == null) {
      return "";
    }
    String proxy = proxyPrefix(getHttpProxy());
    if (proxy.length() == 0 || !url.startsWith("https://")) {
      return url;
    }
    if (proxy.endsWith("=")) {
      return proxy + Utils.urlEncode(url);
    }
    return proxy + url;
  }
}
