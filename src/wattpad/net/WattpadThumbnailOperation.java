package wattpad.net;

import javax.microedition.lcdui.Image;
import wattpad.util.Utils;

/** Loads a small set of thumbnails sequentially and scales them to a list cell. */
public final class WattpadThumbnailOperation extends NetworkOperation {
  public interface Listener {
    void onImage(int index, Image image);
    void onDone();
    void onError(Exception e);
  }

  private final String[] urls;
  private final int size;
  private final Listener listener;

  public WattpadThumbnailOperation(String[] urls, int size, Listener listener) {
    this.urls = urls;
    this.size = size <= 0 ? 36 : size;
    this.listener = listener;
  }

  protected void execute() {
    if (urls == null) {
      return;
    }
    for (int i = 0; i < urls.length; i++) {
      if (isStopped()) {
        return;
      }
      String url = urls[i];
      if (url == null || url.length() == 0) {
        continue;
      }
      byte[] data = fetchBytes(wattpad.net.WattpadApi.imageUrl(url));
      if (isStopped() || data == null) {
        continue;
      }
      try {
        Image image = Image.createImage(data, 0, data.length);
        listener.onImage(i, Utils.resizeImageToFit(image, size, size));
      } catch (Exception e) {
      }
    }
    if (!isStopped()) {
      listener.onDone();
    }
  }

  protected void handleError(Exception e) {
    listener.onError(e);
  }
}
