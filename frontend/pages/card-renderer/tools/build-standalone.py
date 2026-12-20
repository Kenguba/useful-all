from pathlib import Path
from PIL import Image
from io import BytesIO
import base64
import json
import re

ROOT = Path(__file__).resolve().parents[1]

def load_json(path):
    return json.loads((ROOT / path).read_text(encoding='utf-8'))

def image_data_uri(path, width=720):
    image = Image.open(ROOT / path).convert('RGB')
    height = round(image.height * width / image.width)
    image = image.resize((width, height), Image.LANCZOS)
    buffer = BytesIO()
    image.save(buffer, format='JPEG', quality=80, optimize=True)
    return 'data:image/jpeg;base64,' + base64.b64encode(buffer.getvalue()).decode('ascii')

cards = [load_json('data/cards/wind-down.json'), load_json('data/cards/duck.json')]
for card in cards:
    card['media']['path'] = image_data_uri(card['media']['path'])

bundle = {
    'cards': cards,
    'registries': {
        'templates': {'magazine-9x16': load_json('data/templates/magazine-9x16.json')},
        'themes': {'deep-green-orange': load_json('data/themes/deep-green-orange.json')},
        'animations': {
            'unwind': load_json('data/animations/unwind.json'),
            'dive': load_json('data/animations/dive.json')
        }
    }
}

html = (ROOT / 'index.html').read_text(encoding='utf-8')
css = (ROOT / 'src/styles.css').read_text(encoding='utf-8')
renderer = (ROOT / 'src/renderer.js').read_text(encoding='utf-8')
app = (ROOT / 'src/app.js').read_text(encoding='utf-8')
bundle_js = 'window.WORD_CARD_BUNDLE = ' + json.dumps(bundle, ensure_ascii=False, separators=(',', ':')) + ';'

html = html.replace('<link rel="stylesheet" href="src/styles.css">', '<style>\n' + css + '\n</style>')
html = html.replace('<script src="src/renderer.js"></script>', '<script>\n' + renderer + '\n</script>')
html = html.replace('<script src="src/app.js"></script>', '<script>\n' + bundle_js + '\n</script>\n  <script>\n' + app + '\n</script>')
(ROOT / 'preview-standalone.html').write_text(html, encoding='utf-8')

# Chat widget fragment: same app, without document wrappers.
body = re.search(r'<body>(.*)</body>', html, re.S).group(1)
head_styles = '\n'.join(re.findall(r'<style>(.*?)</style>', html, re.S))
widget = '<style>\n' + head_styles + '\n</style>\n' + body
(ROOT / 'preview-widget.html').write_text(widget, encoding='utf-8')

for name in ['preview-standalone.html', 'preview-widget.html']:
    path = ROOT / name
    print(path, path.stat().st_size)
