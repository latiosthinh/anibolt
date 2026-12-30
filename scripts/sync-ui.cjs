// Copies the screens (ui/ + shared responsive layer from bolt-core) into Android and iOS bundles.
const fs = require('node:fs');
const path = require('node:path');

const sharedUiDir = path.resolve(__dirname, '../../bolt-core/shared-ui');
if (fs.existsSync(sharedUiDir)) {
  for (const name of ['responsive.css', 'adaptive.js']) {
    fs.copyFileSync(path.join(sharedUiDir, name), `ui/${name}`);
  }
}

const files = ['index.html', 'app.js', 'player.js', 'tv.css', 'responsive.css', 'adaptive.js', 'logo.svg', 'donate-qr.jpg'];
fs.mkdirSync('app/src/main/assets/web', { recursive: true });
fs.mkdirSync('ios/AniBolt/WebAssets', { recursive: true });

for (const name of files) {
  fs.copyFileSync(`ui/${name}`, `app/src/main/assets/web/${name}`);
  fs.copyFileSync(`ui/${name}`, `ios/AniBolt/WebAssets/${name}`);
}
console.log('Android & iOS assets synchronized from ui/ and bolt-core/shared-ui/.');
