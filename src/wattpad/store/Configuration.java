package wattpad.store;

import java.io.IOException;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import wattpad.util.Utils;

/** Constants and icons used by the standalone Wattpad MIDlet. */
public class Configuration {
  public static final int ALERT_TIMEOUT = 2000;

  public static final String STORAGE_SETTINGS = "wattpad.settings";

  public static final String DEFAULT_IMAGE_PROXY = "http://opentty.fun/proxy.php?url=";
  /** Text/API proxy (Wattpad endpoints). The target URL is appended URL-encoded after "?url=". */
  public static final String DEFAULT_HTTP_PROXY = "http://opentty.fun/proxy.php?url=";
  /** Languages offered by the interface picker (two-letter codes). */
  public static final String[] ALL_LANGUAGES = {"en", "pt"};
  public static final String DEFAULT_WATTPAD_PATH = "file:///SDCard/Wattpad/";
  public static final int DEFAULT_WATTPAD_PAGE_CHARS = 0; // 0 = whole chapter
  public static final int WATTPAD_PAGE_CHARS_MIN = 0;
  public static final int WATTPAD_PAGE_CHARS_MAX = 20000;

  public static final int WATTPAD_MATURE_OFF = 0;
  public static final int WATTPAD_MATURE_ON = 1;

  public static final int THUMBNAILS_OFF = 0;
  public static final int THUMBNAILS_ON = 1;

  public static Image wattpadIcon;
  public static Image folderIcon;
  public static Image folderBadgeIcon;
  public static Image bookIcon;

  public static void loadIcons() throws IOException {
    wattpadIcon = createWattpadIcon();
    folderIcon = Image.createImage("/folder.png");
    bookIcon = Image.createImage("/book.png");
    try {
      folderBadgeIcon = Image.createImage("/folder_badge.png");
    } catch (Throwable t) {
      folderBadgeIcon = folderIcon;
    }
  }

  public static void loadFallbackIcons() {
    if (wattpadIcon == null) {
      wattpadIcon = createWattpadIcon();
    }
  }

  private static Image createWattpadIcon() {
    try {
      int size = 16;
      Image icon = Image.createImage(size, size);
      Graphics g = icon.getGraphics();
      g.setColor(0xFF6B00); // wattpad orange
      g.fillRect(0, 0, size, size);
      g.setColor(0xFFFFFF);
      g.fillRect(3, 3, 4, 10);
      g.fillRect(9, 3, 4, 10);
      g.setColor(0xFF6B00);
      g.fillRect(5, 5, 2, 6);
      g.fillRect(11, 5, 2, 6);
      return icon;
    } catch (Throwable t) {
      return null;
    }
  }
}
