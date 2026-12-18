#!/usr/bin/env python3
"""Ferramenta de manutenção dos dados de feriados do Calendário Simples.

Somente biblioteca padrão. Nunca publica nada: apenas lê fontes oficiais, valida,
compara e — mediante confirmação humana explícita — atualiza os arquivos embarcados
em app/src/main/assets/holidays.

Fonte canônica (editada por humanos): tools/holidays/data/
  BR.json              feriados nacionais + pontos facultativos federais
  uf/<UF>.json         feriados estaduais
  mun/<IBGE>.json      feriados municipais

Comandos:
  validate             valida a integridade dos dados canônicos
  build [--check]      gera os TSV embarcados (--check: só verifica se estão atualizados)
  diff                 relatório das diferenças entre dados canônicos e embarcados
  apply                mostra o diff e, após confirmação, atualiza os arquivos embarcados
  check-sources        consulta as URLs oficiais e aponta as que mudaram desde a última revisão
  coverage             resumo de cobertura (anos, UFs, municípios, portarias)
  review               rotina mensal: validate + coverage + check-sources, gera relatório
  docs [--check]       regenera a parte por jurisdição de HOLIDAY_DATA_SOURCES.md
  mark-reviewed DATA   registra a data da revisão (após aprovação humana)
"""
from __future__ import annotations

import argparse
import datetime as dt
import difflib
import hashlib
import html
import json
import re
import sys
import urllib.error
import urllib.request
from pathlib import Path

TOOL_DIR = Path(__file__).resolve().parent
ROOT = TOOL_DIR.parent.parent
DATA_DIR = TOOL_DIR / "data"
ASSETS_DIR = ROOT / "app" / "src" / "main" / "assets" / "holidays"
REPORTS_DIR = TOOL_DIR / "reports"
LOCK_FILE = TOOL_DIR / "sources.lock.json"

UFS = {
    "AC": "Acre", "AL": "Alagoas", "AP": "Amapá", "AM": "Amazonas", "BA": "Bahia", "CE": "Ceará",
    "DF": "Distrito Federal", "ES": "Espírito Santo", "GO": "Goiás", "MA": "Maranhão", "MT": "Mato Grosso",
    "MS": "Mato Grosso do Sul", "MG": "Minas Gerais", "PA": "Pará", "PB": "Paraíba", "PR": "Paraná",
    "PE": "Pernambuco", "PI": "Piauí", "RJ": "Rio de Janeiro", "RN": "Rio Grande do Norte",
    "RS": "Rio Grande do Sul", "RO": "Rondônia", "RR": "Roraima", "SC": "Santa Catarina", "SP": "São Paulo",
    "SE": "Sergipe", "TO": "Tocantins",
}
KINDS = {"feriado": "F", "ponto_facultativo": "P", "data_comemorativa": "C"}
STATUSES = {"data", "none", "unavailable"}
RULE_RE = re.compile(r"^(\d{2}-\d{2}(>[1-7])?|E[+-]\d{1,3}|\d{4}-\d{2}-\d{2})$")
HEADER = "# Calendário Simples — gerado por tools/holidays/holidays.py a partir de tools/holidays/data. Não editar."


# ---------------------------------------------------------------- leitura

def load_json(path: Path) -> dict:
    with path.open(encoding="utf-8") as f:
        return json.load(f)


def save_json(path: Path, data: dict) -> None:
    path.write_text(json.dumps(data, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")


def load_all(data_dir: Path = DATA_DIR) -> dict[str, dict]:
    """Retorna {caminho relativo do asset sem extensão: documento}."""
    docs = {"BR": load_json(data_dir / "BR.json")}
    for p in sorted((data_dir / "uf").glob("*.json")):
        docs[f"uf/{p.stem}"] = load_json(p)
    for p in sorted((data_dir / "mun").glob("*.json")):
        docs[f"mun/{p.stem}"] = load_json(p)
    return docs


# ---------------------------------------------------------------- validação

def rule_date(rule: str, year: int) -> dt.date | None:
    """MM-DD (fixa), MM-DD>N (primeiro dia da semana ISO N em ou após MM-DD), E±N (Páscoa) ou AAAA-MM-DD."""
    if ">" in rule:
        base = rule_date(rule[:5], year)
        if base is None:
            return None
        return base + dt.timedelta(days=(int(rule[6]) - base.isoweekday()) % 7)
    if rule.startswith("E"):
        return easter(year) + dt.timedelta(days=int(rule[1:]))
    if len(rule) == 5:
        m, d = int(rule[:2]), int(rule[3:])
        try:
            return dt.date(year, m, d)
        except ValueError:
            return None
    date = dt.date.fromisoformat(rule)
    return date if date.year == year else None


def easter(year: int) -> dt.date:
    """Domingo de Páscoa gregoriano (Meeus/Jones/Butcher) — mesmo algoritmo do app."""
    a, b, c = year % 19, year // 100, year % 100
    d, e = b // 4, b % 4
    f = (b + 8) // 25
    g = (b - f + 1) // 3
    h = (19 * a + b - d - g + 15) % 30
    i, k = c // 4, c % 4
    l_ = (32 + 2 * e + 2 * i - h - k) % 7
    m = (a + 11 * h + 22 * l_) // 451
    month = (h + l_ - 7 * m + 114) // 31
    day = (h + l_ - 7 * m + 114) % 31 + 1
    return dt.date(year, month, day)


def validate(docs: dict[str, dict]) -> list[str]:
    """Lista de problemas encontrados (vazia = dados íntegros)."""
    errors: list[str] = []
    br = docs.get("BR")
    if not br:
        return ["BR.json ausente"]
    for key in ("reviewed", "coverage", "federalOptionalYears"):
        if key not in br:
            errors.append(f"BR: campo obrigatório '{key}' ausente")
    try:
        dt.date.fromisoformat(br.get("reviewed", ""))
    except ValueError:
        errors.append("BR: 'reviewed' deve ser uma data AAAA-MM-DD")
    cov = br.get("coverage", [0, 0])
    if len(cov) != 2 or cov[0] > cov[1]:
        errors.append("BR: 'coverage' deve ser [anoInicial, anoFinal]")

    for name, doc in docs.items():
        where = name
        status = doc.get("status")
        if status not in STATUSES:
            errors.append(f"{where}: status inválido {status!r}")
        if not doc.get("jurisdiction"):
            errors.append(f"{where}: 'jurisdiction' ausente")
        if name.startswith("uf/") and name[3:] not in UFS:
            errors.append(f"{where}: UF desconhecida")
        if name.startswith("mun/"):
            if not re.fullmatch(r"\d{7}", name[4:]):
                errors.append(f"{where}: código IBGE deve ter 7 dígitos")
            if doc.get("uf") not in UFS:
                errors.append(f"{where}: 'uf' inválida")
            elif name[4:6] != IBGE_UF_PREFIX.get(doc["uf"]):
                errors.append(f"{where}: código IBGE não pertence à UF {doc['uf']}")
        holidays = doc.get("holidays", [])
        if status in ("none", "unavailable") and holidays:
            errors.append(f"{where}: status '{status}' não pode ter feriados")
        if status == "data" and not holidays:
            errors.append(f"{where}: status 'data' sem feriados")
        seen = set()
        for i, h in enumerate(holidays):
            hw = f"{where}[{i}] {h.get('name')!r}"
            for field in ("name", "kind", "rule", "law", "source", "verified"):
                if not h.get(field):
                    errors.append(f"{hw}: campo '{field}' ausente")
            if h.get("kind") not in KINDS:
                errors.append(f"{hw}: tipo inválido {h.get('kind')!r}")
            rule = h.get("rule", "")
            if not RULE_RE.match(rule):
                errors.append(f"{hw}: regra inválida {rule!r}")
            else:
                try:
                    rule_date(rule, 2024)  # 2024 é bissexto: aceita 02-29
                    if not rule.startswith("E") and len(rule) in (5, 7):
                        dt.date(2024, int(rule[:2]), int(rule[3:5]))
                except ValueError:
                    errors.append(f"{hw}: data impossível {rule!r}")
            frm, to = h.get("from"), h.get("to")
            if frm is not None and to is not None and frm > to:
                errors.append(f"{hw}: vigência invertida {frm}>{to}")
            src = h.get("source") or {}
            if not str(src.get("url", "")).startswith("https://") and not str(src.get("url", "")).startswith("http://"):
                errors.append(f"{hw}: fonte sem URL")
            if not src.get("citation"):
                errors.append(f"{hw}: fonte sem citação do ato")
            try:
                dt.date.fromisoformat(h.get("verified", ""))
            except ValueError:
                errors.append(f"{hw}: 'verified' deve ser AAAA-MM-DD")
            for field in ("name", "law", "note"):
                v = h.get(field) or ""
                if "\t" in v or "\n" in v:
                    errors.append(f"{hw}: '{field}' contém tabulação ou quebra de linha")
            if h.get("transfer") is not None and (h["transfer"] not in TRANSFERS or len(rule) != 5):
                errors.append(f"{hw}: transferência inválida {h.get('transfer')!r} (exige regra MM-DD)")
            key = (rule, h.get("name"), frm, to)
            if key in seen:
                errors.append(f"{hw}: duplicado")
            seen.add(key)

    # Pontos facultativos federais: datas únicas, dentro dos anos declarados.
    years = set(br.get("federalOptionalYears", []))
    for h in br.get("holidays", []):
        if h.get("kind") == "ponto_facultativo":
            r = h.get("rule", "")
            if len(r) != 10:
                errors.append(f"BR {h.get('name')!r}: ponto facultativo federal deve ter data única (portaria anual)")
            elif int(r[:4]) not in years:
                errors.append(f"BR {h.get('name')!r} {r}: ano ausente de federalOptionalYears")
    return errors


# Primeiros dois dígitos do código IBGE de cada UF.
IBGE_UF_PREFIX = {
    "RO": "11", "AC": "12", "AM": "13", "RR": "14", "PA": "15", "AP": "16", "TO": "17", "MA": "21", "PI": "22",
    "CE": "23", "RN": "24", "PB": "25", "PE": "26", "AL": "27", "SE": "28", "BA": "29", "MG": "31", "ES": "32",
    "RJ": "33", "SP": "35", "PR": "41", "SC": "42", "RS": "43", "MS": "50", "MT": "51", "GO": "52", "DF": "53",
}


# ---------------------------------------------------------------- regras de transferência

TRANSFERS = {"AC-2126"}


def expand_transfers(doc: dict, br: dict) -> list[dict]:
    """Expande regras de transferência em datas concretas (uma por ano coberto).

    AC-2126 — Lei estadual do Acre nº 2.126/2009 (red. Lei nº 2.247/2009, vigente desde 2010):
    feriado estadual que cai de terça a quinta é comemorado na sexta-feira da mesma semana;
    havendo mais de um feriado na semana, ficam em dias consecutivos (antes da sexta).
    """
    plain = [h for h in doc.get("holidays", []) if not h.get("transfer")]
    moving = [h for h in doc.get("holidays", []) if h.get("transfer")]
    if not moving:
        return plain
    out = list(plain)
    first, last = br["coverage"]
    for year in range(max(first, 2010), last + 1):
        taken: set[dt.date] = set()
        for h in br["holidays"] + plain:
            if h["kind"] == "feriado" and in_force(h, year):
                d = rule_date(h["rule"], year)
                if d:
                    taken.add(d)
        pending = []
        for h in moving:
            if not in_force(h, year):
                continue
            d = rule_date(h["rule"], year)
            if d.isoweekday() in (2, 3, 4):
                pending.append((h, d))
            else:
                taken.add(d)
                out.append(single(h, d, d))
        for h, d in sorted(pending, key=lambda x: x[1]):
            target = d + dt.timedelta(days=5 - d.isoweekday())
            while target in taken and target > d:
                target -= dt.timedelta(days=1)
            taken.add(target)
            out.append(single(h, d, target))
    return out


def in_force(h: dict, year: int) -> bool:
    return (h.get("from") is None or year >= h["from"]) and (h.get("to") is None or year <= h["to"])


def single(h: dict, legal: dt.date, observed: dt.date) -> dict:
    e = {k: v for k, v in h.items() if k != "transfer"}
    e["rule"], e["from"], e["to"] = observed.isoformat(), None, None
    if observed != legal:
        e["law"] = h["law"] + "; Lei estadual nº 2.126/2009"
        e["note"] = (f"Data legal: {legal:%d/%m}; comemorado na sexta-feira da semana (ou dia consecutivo) "
                     "conforme Lei estadual nº 2.126/2009.")
    return e


# ---------------------------------------------------------------- geração dos assets

def to_tsv(doc: dict, is_national: bool, br: dict | None = None) -> str:
    lines = [HEADER, f"@jurisdiction\t{doc['jurisdiction']}"]
    if is_national:
        lines.append(f"@reviewed\t{doc['reviewed']}")
        lines.append(f"@coverage\t{doc['coverage'][0]}\t{doc['coverage'][1]}")
        lines.append("@federal-optional-years\t" + ",".join(str(y) for y in sorted(doc["federalOptionalYears"])))
    holidays = doc.get("holidays", []) if is_national else expand_transfers(doc, br)
    for h in sorted(holidays, key=sort_key):
        lines.append("\t".join([
            KINDS[h["kind"]],
            h["rule"],
            "-" if h.get("from") is None else str(h["from"]),
            "-" if h.get("to") is None else str(h["to"]),
            h["name"],
            h["law"],
            h.get("note") or "-",
        ]))
    return "\n".join(lines) + "\n"


def sort_key(h: dict) -> tuple:
    r = h["rule"]
    if r.startswith("E"):
        order = (1, f"{int(r[1:]):+05d}")
    elif len(r) in (5, 7):
        order = (0, r)
    else:
        order = (2, r)
    return order + (h["name"],)


def index_tsv(docs: dict[str, dict]) -> str:
    lines = [HEADER, "# S<TAB>UF<TAB>Nome<TAB>status | M<TAB>UF<TAB>IBGE<TAB>Município"]
    for uf, name in sorted(UFS.items(), key=lambda kv: kv[1]):
        doc = docs.get(f"uf/{uf}")
        status = doc["status"] if doc else "unavailable"
        lines.append(f"S\t{uf}\t{name}\t{status}")
    munis = [(k[4:], d) for k, d in docs.items() if k.startswith("mun/") and d["status"] != "unavailable"]
    for ibge, d in sorted(munis, key=lambda x: (x[1]["uf"], x[1]["name"])):
        lines.append(f"M\t{d['uf']}\t{ibge}\t{d['name']}")
    return "\n".join(lines) + "\n"


def render(docs: dict[str, dict]) -> dict[str, str]:
    """Conteúdo esperado de cada arquivo embarcado (caminho relativo a assets/holidays)."""
    out = {"BR.tsv": to_tsv(docs["BR"], True), "index.tsv": index_tsv(docs)}
    for key, doc in docs.items():
        if key != "BR" and doc["status"] != "unavailable":
            out[f"{key}.tsv"] = to_tsv(doc, False, docs["BR"])
    return out


def current_assets(assets_dir: Path = ASSETS_DIR) -> dict[str, str]:
    if not assets_dir.exists():
        return {}
    return {
        p.relative_to(assets_dir).as_posix(): p.read_text(encoding="utf-8")
        for p in assets_dir.rglob("*.tsv")
    }


def diff_report(expected: dict[str, str], actual: dict[str, str]) -> str:
    parts = []
    for path in sorted(set(expected) | set(actual)):
        a, e = actual.get(path), expected.get(path)
        if a == e:
            continue
        if a is None:
            parts.append(f"### + {path} (novo)\n")
        elif e is None:
            parts.append(f"### - {path} (removido)\n")
        else:
            parts.append(f"### ~ {path}\n")
        udiff = difflib.unified_diff(
            (a or "").splitlines(), (e or "").splitlines(), f"embarcado/{path}", f"proposto/{path}", lineterm="",
        )
        parts.append("```diff\n" + "\n".join(udiff) + "\n```\n")
    return "\n".join(parts)


def write_assets(expected: dict[str, str], assets_dir: Path = ASSETS_DIR) -> None:
    for path in current_assets(assets_dir):
        if path not in expected:
            (assets_dir / path).unlink()
    for path, text in expected.items():
        target = assets_dir / path
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(text, encoding="utf-8", newline="\n")


# ---------------------------------------------------------------- fontes oficiais

def sources(docs: dict[str, dict]) -> dict[str, list[str]]:
    """URL -> lista de jurisdições/feriados que a citam."""
    out: dict[str, list[str]] = {}
    for key, doc in docs.items():
        for h in doc.get("holidays", []):
            url = (h.get("source") or {}).get("url")
            if url:
                out.setdefault(url, []).append(f"{key}: {h['name']}")
        for url in doc.get("sourceUrls", []):
            out.setdefault(url, []).append(f"{key}: fonte geral")
    return out


def normalize(content: bytes, content_type: str) -> str:
    """Texto comparável: remove marcação, scripts e espaços para evitar falsos alarmes."""
    if "pdf" in content_type:
        return hashlib.sha256(content).hexdigest()
    text = content.decode("utf-8", errors="replace")
    text = re.sub(r"(?is)<(script|style)[^>]*>.*?</\1>", " ", text)
    text = re.sub(r"(?s)<[^>]+>", " ", text)
    text = html.unescape(text)
    return re.sub(r"\s+", " ", text).strip()


def fetch(url: str, timeout: int = 30) -> tuple[str | None, str]:
    req = urllib.request.Request(url, headers={"User-Agent": "calendario-simples-revisao-feriados/1.0"})
    try:
        with urllib.request.urlopen(req, timeout=timeout) as r:
            return normalize(r.read(), r.headers.get("Content-Type", "")), "ok"
    except (urllib.error.URLError, TimeoutError, OSError) as e:
        return None, f"erro: {e}"


def check_sources(docs: dict[str, dict], update_lock: bool = False, fetcher=fetch) -> str:
    lock = load_json(LOCK_FILE) if LOCK_FILE.exists() else {}
    rows, changed = [], 0
    new_lock = dict(lock)
    for url, users in sorted(sources(docs).items()):
        text, status = fetcher(url)
        if text is None:
            rows.append(f"| ⚠️ inacessível | {url} | {status} | {len(users)} |")
            continue
        digest = hashlib.sha256(text.encode("utf-8")).hexdigest()
        old = lock.get(url, {}).get("sha256")
        if old is None:
            state = "🆕 primeira leitura"
        elif old != digest:
            state = "🔶 ALTERADA — revisar"
            changed += 1
        else:
            state = "✅ sem alteração"
        rows.append(f"| {state} | {url} | | {len(users)} |")
        new_lock[url] = {"sha256": digest, "checked": dt.date.today().isoformat()}
    if update_lock:
        save_json(LOCK_FILE, new_lock)
    head = (f"## Fontes oficiais ({len(rows)} URLs, {changed} alteradas)\n\n"
            "| Situação | URL | Detalhe | Usos |\n|---|---|---|---|\n")
    return head + "\n".join(rows) + "\n"


# ---------------------------------------------------------------- cobertura

def coverage_report(docs: dict[str, dict], today: dt.date | None = None) -> str:
    today = today or dt.date.today()
    br = docs["BR"]
    years = sorted(br["federalOptionalYears"])
    lines = [
        "## Cobertura",
        "",
        f"- Última revisão registrada: {br['reviewed']}",
        f"- Anos contemplados: {br['coverage'][0]}–{br['coverage'][1]}",
        f"- Portarias federais de pontos facultativos: {', '.join(map(str, years))}",
    ]
    nxt = today.year + 1
    if nxt not in years:
        lines.append(f"- ⚠️ Portaria federal de {nxt} ausente: verificar publicação no DOU (normalmente no fim de dezembro).")
    if today.year not in years:
        lines.append(f"- ⚠️ Portaria federal do ano corrente ({today.year}) ausente.")
    if br["coverage"][1] - today.year < 3:
        lines.append("- ⚠️ A cobertura termina em menos de 3 anos: avaliar ampliação.")
    lines += ["", "| UF | Estado | Municípios com dados |", "|---|---|---|"]
    for uf in sorted(UFS):
        doc = docs.get(f"uf/{uf}")
        status = doc["status"] if doc else "unavailable"
        munis = [d["name"] for k, d in docs.items() if k.startswith("mun/") and d["uf"] == uf and d["status"] != "unavailable"]
        lines.append(f"| {uf} | {status} | {', '.join(munis) or '—'} |")
    unresolved = [(k, u) for k, d in docs.items() for u in d.get("unresolved", [])]
    if unresolved:
        lines += ["", "### Pendências de verificação", ""] + [f"- **{k}**: {u}" for k, u in unresolved]
    return "\n".join(lines) + "\n"


# ---------------------------------------------------------------- documentação

DOC_FILE = ROOT / "HOLIDAY_DATA_SOURCES.md"
DOC_MARKER = "<!-- Daqui em diante: gerado por `python tools/holidays/holidays.py docs`. Não editar à mão. -->"
KIND_NAMES = {"feriado": "Feriado", "ponto_facultativo": "Ponto facultativo", "data_comemorativa": "Data comemorativa"}
STATUS_NAMES = {"data": "com dados", "none": "sem feriados próprios", "unavailable": "indisponível"}
WEEKDAYS = ["", "segunda-feira", "terça-feira", "quarta-feira", "quinta-feira", "sexta-feira", "sábado", "domingo"]


def describe_rule(h: dict) -> str:
    r = h["rule"]
    if r.startswith("E"):
        n = int(r[1:])
        text = "Domingo de Páscoa" if n == 0 else f"Páscoa {'+' if n > 0 else '−'}{abs(n)} dias"
    elif ">" in r:
        text = f"1º(ª) {WEEKDAYS[int(r[6])]} em ou após {r[3:5]}/{r[:2]}"
    elif len(r) == 5:
        text = f"{r[3:]}/{r[:2]}"
    else:
        text = f"{r[8:]}/{r[5:7]}/{r[:4]}"
    if h.get("transfer"):
        text += " (sujeito a transferência: Lei estadual AC nº 2.126/2009)"
    return text


def validity(h: dict) -> str:
    f, t = h.get("from"), h.get("to")
    if f is None and t is None:
        return "—" if len(h["rule"]) != 10 else "ano único"
    return f"{f or '…'}–{t or '…'}"


def cell(text) -> str:
    return str(text or "—").replace("|", "\\|").replace("\n", " ")


def sources_markdown(docs: dict[str, dict]) -> str:
    out = [DOC_MARKER, "", "## Dados por jurisdição", ""]
    br = docs["BR"]
    out += [f"- Última revisão: **{br['reviewed']}**",
            f"- Anos contemplados: **{br['coverage'][0]}–{br['coverage'][1]}**",
            f"- Pontos facultativos federais (portarias anuais): {', '.join(map(str, sorted(br['federalOptionalYears'])))}",
            ""]
    order = ["BR"] + sorted(k for k in docs if k.startswith("uf/")) + sorted(
        (k for k in docs if k.startswith("mun/")), key=lambda k: (docs[k]["uf"], docs[k]["name"]))
    for key in order:
        doc = docs[key]
        out += [f"### {doc['jurisdiction']}", "",
                f"Arquivo: `data/{key}.json` · situação: {STATUS_NAMES[doc['status']]}", ""]
        holidays = sorted(doc.get("holidays", []), key=sort_key)
        if holidays:
            out += ["| Data | Nome | Tipo | Vigência | Fundamento | Fonte | Verificado em |",
                    "|---|---|---|---|---|---|---|"]
            for h in holidays:
                src = h.get("source") or {}
                link = f"[{cell(src.get('citation'))}]({src['url']})" if src.get("url") else cell(src.get("citation"))
                if not src.get("official", True):
                    link += " (fonte secundária)"
                name = cell(h["name"]) + (f" — {cell(h['note'])}" if h.get("note") else "")
                out.append(f"| {describe_rule(h)} | {name} | {KIND_NAMES[h['kind']]} | {validity(h)} | "
                           f"{cell(h['law'])} | {link} | {h.get('verified', '—')} |")
            out.append("")
        if doc.get("notes"):
            out += ["Notas:", ""] + [f"- {n}" for n in doc["notes"]] + [""]
        if doc.get("unresolved"):
            out += ["Não incluído / pendente de verificação:", ""] + [f"- {u}" for u in doc["unresolved"]] + [""]
    return "\n".join(out).rstrip() + "\n"


def render_doc(docs: dict[str, dict]) -> str | None:
    if not DOC_FILE.exists():
        return None
    text = DOC_FILE.read_text(encoding="utf-8")
    head = text.split(DOC_MARKER)[0].rstrip() + "\n\n"
    return head + sources_markdown(docs)


# ---------------------------------------------------------------- CLI

def confirm(question: str) -> bool:
    try:
        return input(f"{question} [s/N] ").strip().lower() in ("s", "sim", "y", "yes")
    except EOFError:
        return False


def write_report(name: str, body: str) -> Path:
    REPORTS_DIR.mkdir(exist_ok=True)
    path = REPORTS_DIR / f"{dt.date.today().isoformat()}-{name}.md"
    path.write_text(body, encoding="utf-8")
    return path


def main(argv: list[str] | None = None) -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = ap.add_subparsers(dest="cmd", required=True)
    sub.add_parser("validate")
    b = sub.add_parser("build")
    b.add_argument("--check", action="store_true", help="falha se os assets estiverem desatualizados")
    sub.add_parser("diff")
    sub.add_parser("apply")
    cs = sub.add_parser("check-sources")
    cs.add_argument("--update-lock", action="store_true", help="registra as versões lidas como revisadas")
    sub.add_parser("coverage")
    sub.add_parser("review")
    dc = sub.add_parser("docs")
    dc.add_argument("--check", action="store_true", help="falha se HOLIDAY_DATA_SOURCES.md estiver desatualizado")
    mr = sub.add_parser("mark-reviewed")
    mr.add_argument("date", help="AAAA-MM-DD")
    args = ap.parse_args(argv)
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")

    docs = load_all()
    errors = validate(docs)
    if args.cmd == "validate" or errors:
        for e in errors:
            print(f"ERRO: {e}")
        print("Dados íntegros." if not errors else f"{len(errors)} problema(s).")
        return 1 if errors else 0

    expected = render(docs)
    if args.cmd == "build":
        if args.check:
            report = diff_report(expected, current_assets())
            if report:
                print(report)
                print("Assets desatualizados: execute `python tools/holidays/holidays.py apply`.")
                return 1
            print("Assets atualizados.")
            return 0
        write_assets(expected)
        print(f"{len(expected)} arquivo(s) gerado(s) em {ASSETS_DIR}")
        return 0
    if args.cmd == "diff":
        report = diff_report(expected, current_assets())
        print(report or "Sem diferenças.")
        return 0
    if args.cmd == "apply":
        report = diff_report(expected, current_assets())
        if not report:
            print("Sem diferenças: nada a aplicar.")
            return 0
        path = write_report("diff", "# Diferenças propostas\n\n" + report)
        print(report)
        print(f"Relatório salvo em {path}")
        if not confirm("Aplicar estas alterações aos arquivos embarcados no app?"):
            print("Nada foi alterado.")
            return 1
        write_assets(expected)
        if (doc := render_doc(docs)) is not None:
            DOC_FILE.write_text(doc, encoding="utf-8", newline="\n")
        print("Arquivos embarcados e HOLIDAY_DATA_SOURCES.md atualizados. Revise, rode os testes e gere uma nova versão do app.")
        print("Nenhuma publicação é feita por esta ferramenta.")
        return 0
    if args.cmd == "check-sources":
        report = check_sources(docs, update_lock=args.update_lock)
        print(report)
        return 0
    if args.cmd == "coverage":
        print(coverage_report(docs))
        return 0
    if args.cmd == "review":
        body = "# Revisão mensal dos feriados\n\n" + coverage_report(docs) + "\n" + check_sources(docs)
        diff = diff_report(expected, current_assets())
        body += "\n## Dados canônicos x embarcados\n\n" + (diff or "Sem diferenças.\n")
        body += ("\n## Próximos passos\n\n1. Ler as fontes marcadas como alteradas e as pendências.\n"
                 "2. Editar tools/holidays/data/ com a fonte, a vigência e a data de verificação.\n"
                 "3. `validate`, `apply` (com aprovação) e `mark-reviewed AAAA-MM-DD`.\n"
                 "4. `check-sources --update-lock` para registrar as versões revisadas.\n"
                 "5. Rodar os testes e publicar manualmente nova versão do app.\n")
        path = write_report("revisao", body)
        print(body)
        print(f"Relatório salvo em {path}")
        return 0
    if args.cmd == "docs":
        doc = render_doc(docs)
        if doc is None:
            print(f"{DOC_FILE} não encontrado.")
            return 1
        if args.check:
            ok = DOC_FILE.read_text(encoding="utf-8") == doc
            print("Documentação atualizada." if ok else "HOLIDAY_DATA_SOURCES.md desatualizado: execute `docs`.")
            return 0 if ok else 1
        DOC_FILE.write_text(doc, encoding="utf-8", newline="\n")
        print(f"{DOC_FILE} atualizado.")
        return 0
    if args.cmd == "mark-reviewed":
        date = dt.date.fromisoformat(args.date)
        if not confirm(f"Registrar {date.isoformat()} como data da última revisão dos feriados?"):
            return 1
        br = load_json(DATA_DIR / "BR.json")
        br["reviewed"] = date.isoformat()
        save_json(DATA_DIR / "BR.json", br)
        print("Data registrada em data/BR.json. Execute `apply` para levá-la ao app.")
        return 0
    return 2


if __name__ == "__main__":
    sys.exit(main())
