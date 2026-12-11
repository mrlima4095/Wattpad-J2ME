package wattpad.ui.screen;

import javax.microedition.io.Connector;
import javax.microedition.io.file.FileConnection;
import javax.microedition.lcdui.AlertType;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Form;
import javax.microedition.lcdui.TextField;
import java.io.OutputStream;
import wattpad.store.SettingsManager;
import wattpad.ui.Commands;
import wattpad.ui.Navigator;
import wattpad.util.Lang;
import wattpad.util.Utils;

/** Simple file export for a chapter page/text. */
public final class TextSaveScreen extends Form implements CommandListener {
  private final Navigator navigator;
  private final Displayable returnTo;
  private final String text;
  private final TextField nameField;

  public TextSaveScreen(Navigator navigator, Displayable returnTo, String title, String text) {
    super(Lang.tr("wattpad.save_chapter_page"));
    this.navigator = navigator;
    this.returnTo = returnTo;
    this.text = text == null ? "" : text;
    String base = (title == null ? "chapter" : title).trim();
    nameField = new TextField(Lang.tr("note.file_name"), safeName(base) + ".txt", 100, TextField.ANY);
    append(nameField);
    addCommand(Commands.ok());
    addCommand(Commands.cancel());
    setCommandListener(this);
  }

  public void commandAction(Command c, Displayable d) {
    if (c == Commands.cancel()) {
      navigator.back();
    } else if (c == Commands.ok()) {
      save();
    }
  }

  private void save() {
    String dir = SettingsManager.getInstance().getWattpadPath();
    if (dir == null || dir.length() == 0) dir = "file:///SDCard/Wattpad/";
    if (!dir.endsWith("/")) dir = dir + "/";
    String name = nameField.getString();
    if (name == null || name.trim().length() == 0) name = "chapter.txt";
    name = safeName(name);
    if (name.toLowerCase().endsWith(".txt") == false) name = name + ".txt";
    final String path = dir + name;
    FileConnection fc = null;
    OutputStream os = null;
    try {
      try { fc = (FileConnection) Connector.open(dir, Connector.READ_WRITE); if (!fc.exists()) fc.mkdir(); } catch (Throwable t) {} finally { try { if (fc != null) fc.close(); } catch (Exception _e) {} fc = null; }
      fc = (FileConnection) Connector.open(path, Connector.READ_WRITE);
      if (!fc.exists()) fc.create(); else { fc.truncate(0); }
      os = fc.openOutputStream();
      os.write(Utils.utf8ToBytes(text));
      os.flush();
      Utils.closeQuietly(os); os = null;
      try { if (fc != null) fc.close(); } catch (Exception _e) {} fc = null;
      navigator.popTo(returnTo);
      navigator.showAlert(Lang.tr("note.exported", path), AlertType.CONFIRMATION);
    } catch (Exception e) {
      Utils.closeQuietly(os);
      try { if (fc != null) fc.close(); } catch (Exception _e) {}
      navigator.showAlert(e.toString(), AlertType.ERROR);
    }
  }

  private static String safeName(String name) {
    if (name == null) return "chapter";
    StringBuffer sb = new StringBuffer();
    for (int i = 0; i < name.length() && sb.length() < 60; i++) {
      char c = name.charAt(i);
      if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == '.') sb.append(c);
      else if (c == ' ') sb.append('_');
    }
    return sb.length() == 0 ? "chapter" : sb.toString();
  }
}
