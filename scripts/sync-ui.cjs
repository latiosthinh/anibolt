// Copies the screens (ui/, the same screens as CineBolt with AniBolt's data and colours) into the app's assets.
const fs = require('node:fs');
fs.mkdirSync('app/src/main/assets/web', { recursive: true });
for (const name of ['index.html', 'app.js', 'player.js', 'tv.css', 'logo.svg', 'donate-qr.jpg']) {
  fs.copyFileSync(`ui/${name}`, `app/src/main/assets/web/${name}`);
}
console.log('Android assets synchronized from ui/.');
