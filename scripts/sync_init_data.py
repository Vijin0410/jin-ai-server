"""从 data.sql 移除开发段，生成生产种子；--check 用于 CI。"""
from pathlib import Path
import argparse
import re

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--check', action='store_true')
    args = parser.parse_args()
    base = Path(__file__).resolve().parents[1] / 'jin-ai-admin/src/main/resources'
    source = (base / 'data.sql').read_text(encoding='utf-8')
    if source.count('-- @development-begin') != source.count('-- @development-end'):
        raise SystemExit('开发段标记未配对')
    output = re.sub(r'-- @development-begin.*?-- @development-end\n?', '', source, flags=re.S)
    destination = base / 'init_data.sql'
    if args.check:
        if not destination.exists() or destination.read_text(encoding='utf-8') != output:
            raise SystemExit('init_data.sql 未同步：运行 python scripts/sync_init_data.py')
    else:
        destination.write_text(output, encoding='utf-8', newline='\n')

if __name__ == '__main__':
    main()
