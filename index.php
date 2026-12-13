<?php
$hasCurl = function_exists('curl_init');
if (isset($_GET['health'])) {
    header('Content-Type: application/json; charset=utf-8');
    header('Cache-Control: no-store');
    echo json_encode(array(
        'ok' => $hasCurl ? 1 : 0,
        'php' => PHP_VERSION,
        'curl' => $hasCurl ? 1 : 0,
        'image_proxy' => is_file(__DIR__ . '/proxy.php') ? 1 : 0,
    ));
    exit;
}
function h($value) { return htmlspecialchars((string) $value, ENT_QUOTES, 'UTF-8'); }
$https = (!empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off') || (isset($_SERVER['HTTP_X_FORWARDED_PROTO']) && $_SERVER['HTTP_X_FORWARDED_PROTO'] === 'https');
$scheme = $https ? 'https' : 'http';
$host = isset($_SERVER['HTTP_HOST']) ? $_SERVER['HTTP_HOST'] : 'localhost';
$base = $scheme . '://' . $host;
$proxyUrl = $base . '/proxy.php?url=';
$repo = 'https://github.com/mrlima4095/Wattpad-J2ME';
?>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Wattpad J2ME Proxy</title>
<style>
body{margin:0;font:16px/1.5 system-ui,-apple-system,Segoe UI,Roboto,sans-serif;background:#0f1115;color:#e8eaed}
.wrap{max-width:860px;margin:0 auto;padding:32px 20px 48px}
h1{margin:0 0 8px;font-size:28px}.muted{color:#a9b2bd}
.card{background:#171a21;border:1px solid #2a2f3a;border-radius:12px;padding:18px 20px;margin:18px 0}
code,pre{font-family:ui-monospace,SFMono-Regular,Menlo,monospace;font-size:14px}
pre{margin:10px 0 0;padding:14px;background:#0c0e13;border-radius:8px;overflow:auto}
a{color:#ff8a3d}.ok{color:#7ee787}.bad{color:#ff7b72}
.pill{display:inline-block;padding:2px 10px;border-radius:999px;background:#222734;font-size:13px;margin-right:8px}
</style>
</head>
<body>
<div class="wrap">
  <h1>Wattpad J2ME Proxy</h1>
  <p class="muted">Self-hosted HTTP proxy for the <a href="<?php echo h($repo); ?>">Wattpad J2ME</a> MIDlet. It lets old CLDC/MIDP phones load cover images and JSON/text API responses over plain HTTP.</p>

  <div class="card">
    <strong>Status</strong>
    <p>
      <span class="pill">PHP <?php echo h(PHP_VERSION); ?></span>
      <span class="pill <?php echo $hasCurl ? 'ok' : 'bad'; ?>">curl <?php echo $hasCurl ? 'enabled' : 'missing'; ?></span>
      <span class="pill <?php echo is_file(__DIR__ . '/proxy.php') ? 'ok' : 'bad'; ?>">proxy.php <?php echo is_file(__DIR__ . '/proxy.php') ? 'present' : 'missing'; ?></span>
    </p>
  </div>

  <div class="card">
    <strong>HTTP proxy</strong>
    <p class="muted">Proxies an allowed URL through HTTP (used by the app for covers, avatars and the Wattpad API).</p>
    <pre><?php echo h($proxyUrl); ?>&lt;URL&gt;</pre>
  </div>

  <div class="card">
    <strong>Health check</strong>
    <pre><?php echo h($base); ?>/?health=1</pre>
  </div>
</div>
</body>
</html>
