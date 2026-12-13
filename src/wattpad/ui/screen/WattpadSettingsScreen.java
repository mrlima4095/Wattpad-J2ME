package wattpad.ui.screen;

import javax.microedition.lcdui.AlertType;
import javax.microedition.lcdui.ChoiceGroup;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.TextField;
import javax.microedition.rms.RecordStoreException;
import wattpad.net.WattpadApi;
import wattpad.store.Configuration;
import wattpad.store.SettingsManager;
import wattpad.ui.BaseForm;
import wattpad.ui.Commands;
import wattpad.ui.Navigator;
import wattpad.util.Lang;

/** Wattpad-only settings: reading layout, content filter and search language. */
public final class WattpadSettingsScreen extends BaseForm {
  private final SettingsManager settings = SettingsManager.getInstance();
  private final ChoiceGroup uiLanguageGroup;
  private final String savedLanguageCode;
  private final TextField pageField;
  private final TextField pathField;
  private final TextField proxyField;
  private final String savedPath;
  private final String savedProxy;
  private final ChoiceGroup languageGroup;
  private final int[] languageIds;
  private final ChoiceGroup toggles;
  private final int matureIndex;

  private final int savedPage;
  private final int savedLanguage;
  private final int savedMature;

  public WattpadSettingsScreen(Navigator navigator) {
    super(Lang.tr("wattpad.settings_title"), navigator);
    savedPage = settings.getWattpadPageChars();
    savedPath = settings.getWattpadPath();
    savedLanguage = settings.getWattpadLanguage();
    savedMature = settings.getCurrentWattpadMature();
    savedLanguageCode = settings.getCurrentLanguage();
    savedProxy = settings.getHttpProxy();

    uiLanguageGroup = new ChoiceGroup(Lang.tr("settings.language"), ChoiceGroup.POPUP);
    for (int i = 0; i < Configuration.ALL_LANGUAGES.length; i++) {
      uiLanguageGroup.append(languageDisplayName(Configuration.ALL_LANGUAGES[i]), null);
    }
    uiLanguageGroup.setSelectedIndex(languageIndexFor(savedLanguageCode), true);
    append(uiLanguageGroup);

    pageField =
        new TextField(
            Lang.tr("settings.wattpad_page_chars"),
            Integer.toString(savedPage),
            6,
            TextField.NUMERIC);
    append(pageField);

    pathField =
        new TextField(Lang.tr("settings.wattpad_path"), savedPath, 256, TextField.URL);
    append(pathField);

    proxyField =
        new TextField(Lang.tr("settings.wattpad_proxy"), savedProxy, 256, TextField.URL);
    append(proxyField);

    languageIds = WattpadApi.getLanguageIds();
    String[] languages = new String[languageIds.length + 1];
    languages[0] = Lang.tr("wattpad.language_any");
    for (int i = 0; i < languageIds.length; i++) {
      languages[i + 1] = WattpadApi.getLanguageName(languageIds[i]);
    }
    languageGroup = new ChoiceGroup(Lang.tr("settings.wattpad_language"), ChoiceGroup.POPUP);
    for (int i = 0; i < languages.length; i++) {
      languageGroup.append(languages[i], null);
    }
    languageGroup.setSelectedIndex(languageIndex(savedLanguage), true);
    append(languageGroup);

    toggles = new ChoiceGroup(Lang.tr("settings.options"), ChoiceGroup.MULTIPLE);
    matureIndex = toggles.append(Lang.tr("settings.wattpad_mature"), null);
    toggles.setSelectedIndex(
        matureIndex, savedMature == Configuration.WATTPAD_MATURE_ON);
    append(toggles);

    addCommand(Commands.formSave());
  }

  protected void handleCommand(Command c, Displayable d) {
    if (c == Commands.formSave()) {
      save();
}
  }

  protected boolean onBackPressed() {
    if (!isDirty()) {
      return false;
    }
    navigator.showConfirmationAlert(
        Lang.tr("confirm.discard_changes"),
        new Runnable() {
          public void run() {
            navigator.back();
          }
        },
        AlertType.WARNING);
    return true;
  }

  private boolean isDirty() {
    return savedPage != parsePage(pageField.getString())
        || !savedPath.equals(pathField.getString().trim())
        || !savedProxy.equals(proxyField.getString().trim())
        || !savedLanguageCode.equals(selectedLanguageCode())
        || savedLanguage != selectedLanguage()
        || savedMature != selectedMature();
  }

  private void save() {
    int page = parsePage(pageField.getString());
    int language = selectedLanguage();
    int mature = selectedMature();
    String languageCode = selectedLanguageCode();
    try {
      if (page != savedPage) {
        settings.saveWattpadPageChars(page);
      }
      String path = pathField.getString().trim();
      if (!path.equals(savedPath)) {
        settings.saveWattpadPath(path);
      }
      String proxy = proxyField.getString().trim();
      if (!proxy.equals(savedProxy)) {
        settings.saveHttpProxy(proxy);
      }
      if (language != savedLanguage) {
        settings.saveWattpadLanguage(language);
      }
      if (mature != savedMature) {
        settings.saveWattpadMature(mature);
      }
      boolean languageChanged = !languageCode.equals(savedLanguageCode);
      if (languageChanged) {
        // saveCurrentLanguage applies Lang.setLang immediately.
        settings.saveCurrentLanguage(languageCode);
        Commands.refresh();
      }
      if (languageChanged) {
        // Rebuild the root screen so every label uses the new language.
        navigator.setRoot(new WattpadScreen(navigator));
      } else {
        navigator.back();
      }
    } catch (Exception e) {
      navigator.showAlert(Lang.tr("settings.error.save_failed"), AlertType.ERROR);
    }
  }

  private static String languageDisplayName(String code) {
    return "pt".equals(code) ? "Português" : "English";
  }

  private int languageIndexFor(String code) {
    for (int i = 0; i < Configuration.ALL_LANGUAGES.length; i++) {
      if (Configuration.ALL_LANGUAGES[i].equals(code)) {
        return i;
      }
    }
    return 0;
  }

  private String selectedLanguageCode() {
    int index = uiLanguageGroup.getSelectedIndex();
    if (index < 0 || index >= Configuration.ALL_LANGUAGES.length) {
      return "en";
    }
    return Configuration.ALL_LANGUAGES[index];
  }

  private int languageIndex(int id) {
    for (int i = 0; i < languageIds.length; i++) {
      if (languageIds[i] == id) {
        return i + 1;
      }
    }
    return 0;
  }

  private int selectedLanguage() {
    int index = languageGroup.getSelectedIndex();
    if (index <= 0 || index > languageIds.length) {
      return 0;
    }
    return languageIds[index - 1];
  }

  private int selectedMature() {
    return toggles.isSelected(matureIndex)
        ? Configuration.WATTPAD_MATURE_ON
        : Configuration.WATTPAD_MATURE_OFF;
  }

  private static int parsePage(String value) {
    try {
      int parsed = Integer.parseInt(value.trim());
      if (parsed < Configuration.WATTPAD_PAGE_CHARS_MIN) {
        return Configuration.WATTPAD_PAGE_CHARS_MIN;
      }
      if (parsed > Configuration.WATTPAD_PAGE_CHARS_MAX) {
        return Configuration.WATTPAD_PAGE_CHARS_MAX;
      }
      return parsed;
    } catch (Exception e) {
      return Configuration.DEFAULT_WATTPAD_PAGE_CHARS;
    }
  }
}
