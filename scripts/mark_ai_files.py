# AI 辅助生成：为项目中由 Kimi 辅助编写的源文件添加文件级标注。
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MARK = "AI 辅助生成"

for path in (ROOT / "src").rglob("*"):
    if not path.is_file():
        continue
    text = path.read_text(encoding="utf-8")
    if MARK in text:
        continue
    suffix = path.suffix.lower()
    if suffix == ".java":
        text = "// AI 辅助生成：本文件由 Kimi 辅助编写，负责人需逐行理解、复核并测试。\n" + text
    elif suffix == ".html":
        lines = text.splitlines(keepends=True)
        lines.insert(1, "<!-- AI 辅助生成：本文件由 Kimi 辅助编写，纳入人工复核与测试范围。 -->\n")
        text = "".join(lines)
    elif suffix == ".css":
        text = "/* AI 辅助生成：本文件由 Kimi 辅助编写，纳入人工复核与测试范围。 */\n" + text
    elif suffix == ".svg":
        text = "<!-- AI 辅助生成：原创商品插图，由 Kimi 辅助编写 SVG。 -->\n" + text
    elif suffix in {".yml", ".yaml"}:
        text = "# AI 辅助生成：配置项需由负责人按实际环境复核，真实密钥不得写入本文件。\n" + text
    else:
        continue
    path.write_text(text, encoding="utf-8")

pom = ROOT / "pom.xml"
text = pom.read_text(encoding="utf-8")
if MARK not in text:
    lines = text.splitlines(keepends=True)
    lines.insert(1, "<!-- AI 辅助生成：Maven 配置由 Kimi 辅助编写，依赖需通过实际构建验证。 -->\n")
    pom.write_text("".join(lines), encoding="utf-8")

print("AI 文件级标注已完成")
