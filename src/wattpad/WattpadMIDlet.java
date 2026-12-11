package wattpad;

import javax.microedition.lcdui.AlertType;
import javax.microedition.lcdui.Display;
import javax.microedition.midlet.MIDlet;
import javax.microedition.midlet.MIDletStateChangeException;
import wattpad.net.NetworkOperation;
import wattpad.store.Configuration;
import wattpad.store.JsonRecordStore;
import wattpad.store.SettingsManager;
import wattpad.ui.Navigator;
import wattpad.ui.screen.WattpadScreen;
import wattpad.util.Lang;

/** Standalone Wattpad MIDlet (CLDC 1.1 / MIDP 2.0). */
public class WattpadMIDlet extends MIDlet {
  public static final String APP_VERSION = "1.0.0";

  private static WattpadMIDlet instance;
  private static NetworkOperation operation;

  private Navigator navigator;
  private boolean started;

  public WattpadMIDlet() {
    instance = this;
  }

  public static WattpadMIDlet getInstance() {
    return instance;
  }

  protected void startApp() throws MIDletStateChangeException {
    if (!started) {
      started = true;
      try {
        Configuration.loadIcons();
      } catch (Throwable t) {
        Configuration.loadFallbackIcons();
      }
      SettingsManager.getInstance().loadSettings();
      Lang.setLang(SettingsManager.getInstance().getCurrentLanguage());
      navigator = new Navigator(this);
      navigator.setRoot(new WattpadScreen(navigator));
    } else {
      Display.getDisplay(this).setCurrent(navigator.getCurrent());
    }
  }

  protected void pauseApp() {}

  protected void destroyApp(boolean unconditional) throws MIDletStateChangeException {
    cancelOperation();
    try {
      JsonRecordStore.flushAll();
    } catch (Throwable t) {
    }
  }

  public static synchronized void startOperation(NetworkOperation op) {
    if (operation != null) {
      operation.stop();
    }
    operation = op;
    if (operation != null) {
      operation.start();
    }
  }

  public static synchronized void cancelOperation() {
    if (operation != null) {
      operation.stop();
      operation = null;
    }
  }

  public void exitApp() {
    try {
      destroyApp(true);
    } catch (Exception e) {
    }
    notifyDestroyed();
  }

  public void showError(String message) {
    if (navigator != null) {
      navigator.showAlert(message, AlertType.ERROR);
    }
  }
}
