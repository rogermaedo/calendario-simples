"""Testes da ferramenta de manutenção (somente biblioteca padrão): python -m unittest discover tools/holidays/tests"""
import copy
import datetime as dt
import importlib.util
import tempfile
import unittest
from pathlib import Path

_spec = importlib.util.spec_from_file_location("holidays_tool", Path(__file__).resolve().parents[1] / "holidays.py")
H = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(H)

D = dt.date


def minimal_br():
    return {
        "id": "BR", "scope": "nacional", "name": "Brasil", "jurisdiction": "Brasil", "status": "data",
        "reviewed": "2026-12-17", "coverage": [2020, 2035], "federalOptionalYears": [2026],
        "holidays": [{
            "name": "Natal", "kind": "feriado", "rule": "12-25", "from": None, "to": None,
            "law": "Lei nº 662/1949", "note": None, "verified": "2026-12-17",
            "source": {"citation": "Lei nº 662/1949", "url": "https://www.planalto.gov.br/x", "official": True},
        }],
        "unresolved": [], "notes": [],
    }


class RuleDateTest(unittest.TestCase):
    def test_formatos(self):
        self.assertEqual(H.rule_date("12-25", 2026), D(2026, 12, 25))
        self.assertEqual(H.rule_date("E-47", 2026), D(2026, 2, 17))   # Carnaval
        self.assertEqual(H.rule_date("E+60", 2026), D(2026, 6, 4))    # Corpus Christi
        self.assertEqual(H.rule_date("2026-03-19", 2026), D(2026, 3, 19))
        self.assertIsNone(H.rule_date("2026-03-19", 2027))

    def test_29_de_fevereiro(self):
        self.assertEqual(H.rule_date("02-29", 2024), D(2024, 2, 29))
        self.assertIsNone(H.rule_date("02-29", 2026))

    def test_primeiro_dia_da_semana_em_ou_apos(self):
        # Data Magna de SC: domingo (7) em ou após 11/08.
        for year, day in ((2011, 14), (2018, 12), (2024, 11), (2026, 16)):
            self.assertEqual(H.rule_date("08-11>7", year), D(year, 8, day))

    def test_pascoa_igual_ao_app(self):
        for year, date in ((2000, D(2000, 4, 23)), (2019, D(2019, 4, 21)), (2026, D(2026, 4, 5)), (2038, D(2038, 4, 25))):
            self.assertEqual(H.easter(year), date)


class ValidateTest(unittest.TestCase):
    def test_dados_reais_integros(self):
        self.assertEqual(H.validate(H.load_all()), [])

    def test_detecta_problemas(self):
        br = minimal_br()
        self.assertEqual(H.validate({"BR": br}), [])
        bad = copy.deepcopy(br)
        bad["holidays"][0]["rule"] = "25/12"
        bad["holidays"][0]["kind"] = "feriadao"
        del bad["reviewed"]
        errors = H.validate({"BR": bad})
        self.assertTrue(any("reviewed" in e for e in errors), errors)
        self.assertTrue(len(errors) >= 3, errors)

    def test_exige_fonte(self):
        br = minimal_br()
        br["holidays"][0]["source"] = None
        self.assertNotEqual(H.validate({"BR": br}), [])


class TransferAcreTest(unittest.TestCase):
    def setUp(self):
        docs = H.load_all()
        self.br, self.ac = docs["BR"], docs["uf/AC"]

    def test_calendario_oficial_2026(self):
        rows = H.expand_transfers(self.ac, self.br)
        dates = {(h["name"], h["rule"]) for h in rows}
        self.assertIn(("Dia do Católico", "2026-01-22"), dates)
        self.assertIn(("Dia do Evangélico", "2026-01-23"), dates)
        self.assertIn(("Tratado de Petrópolis", "2026-11-19"), dates)

    def test_sem_transferencia_na_segunda_ou_sexta(self):
        rows = H.expand_transfers(self.ac, self.br)
        for h in rows:
            if len(h["rule"]) == 10 and "Data legal" in (h.get("note") or ""):
                self.assertIn(D.fromisoformat(h["rule"]).isoweekday(), (1, 2, 3, 4, 5))
        # Nenhuma regra de transferência sobra no resultado.
        self.assertFalse(any(h.get("transfer") for h in rows))


class RenderAndDiffTest(unittest.TestCase):
    def test_assets_embarcados_atualizados(self):
        expected = H.render(H.load_all())
        self.assertEqual(H.diff_report(expected, H.current_assets()), "")

    def test_documentacao_de_fontes_atualizada(self):
        self.assertEqual(H.render_doc(H.load_all()), H.DOC_FILE.read_text(encoding="utf-8"))

    def test_tsv_de_jurisdicao_nacional(self):
        text = H.to_tsv(minimal_br(), True)
        lines = text.splitlines()
        self.assertIn("@reviewed\t2026-12-17", lines)
        self.assertIn("@coverage\t2020\t2035", lines)
        self.assertIn("F\t12-25\t-\t-\tNatal\tLei nº 662/1949\t-", lines)

    def test_diff_e_escrita(self):
        with tempfile.TemporaryDirectory() as tmp:
            out = Path(tmp)
            H.write_assets({"BR.tsv": "a\n", "uf/XX.tsv": "b\n"}, out)
            self.assertEqual(H.current_assets(out), {"BR.tsv": "a\n", "uf/XX.tsv": "b\n"})
            report = H.diff_report({"BR.tsv": "a2\n"}, H.current_assets(out))
            self.assertIn("~ BR.tsv", report)
            self.assertIn("- uf/XX.tsv", report)
            H.write_assets({"BR.tsv": "a2\n"}, out)
            self.assertEqual(H.current_assets(out), {"BR.tsv": "a2\n"})


class CheckSourcesTest(unittest.TestCase):
    def test_detecta_alteracao_sem_rede(self):
        docs = {"BR": minimal_br()}
        with tempfile.TemporaryDirectory() as tmp:
            original = H.LOCK_FILE
            H.LOCK_FILE = Path(tmp) / "lock.json"
            try:
                first = H.check_sources(docs, update_lock=True, fetcher=lambda url: ("texto v1", "ok"))
                self.assertIn("primeira leitura", first)
                same = H.check_sources(docs, fetcher=lambda url: ("texto v1", "ok"))
                self.assertIn("sem alteração", same)
                changed = H.check_sources(docs, fetcher=lambda url: ("texto v2", "ok"))
                self.assertIn("ALTERADA", changed)
                down = H.check_sources(docs, fetcher=lambda url: (None, "erro: timeout"))
                self.assertIn("inacessível", down)
            finally:
                H.LOCK_FILE = original

    def test_normalizacao_ignora_marcacao(self):
        a = H.normalize(b"<html><script>x=1</script><p>Lei   n\xc2\xba 1</p></html>", "text/html")
        b = H.normalize(b"<div>Lei n&ordm; 1</div>", "text/html")
        self.assertEqual(a, b)


if __name__ == "__main__":
    unittest.main()
