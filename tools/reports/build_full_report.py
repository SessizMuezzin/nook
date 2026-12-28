"""Detailed final report of Nook in English and Turkish (one source, two Word files).

    python -X utf8 tools/reports/build_full_report.py
        -> docs/reports/Nook-Final-Report.docx      (English, handed in)
        -> docs/reports/Nook-Final-Report-TR.docx   (Turkish version of the same report)

Every number comes from the repository, the GitHub Actions runs of release v1.0.0 or tools/flow_metrics.py
(sources: docs/evidence-index.md). Nothing here is invented; open points are named as open.
"""
import sys

from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt

from build_reports import (MEETINGS, MEETINGS_DIR, OUT, R, SHOTS, TEAM, bullets, git, new_doc, para, table)

LANG = "en"


def L(en, tr):
    return en if LANG == "en" else tr


def h(d, text, level=1):
    d.add_heading(text, level)


def pic(d, path, caption, width=15):
    if path.exists():
        d.add_picture(str(path), width=Cm(width))
        d.paragraphs[-1].alignment = WD_ALIGN_PARAGRAPH.CENTER
        c = d.add_paragraph(caption)
        c.alignment = WD_ALIGN_PARAGRAPH.CENTER
        c.runs[0].italic = True
        c.runs[0].font.size = Pt(9)


def toc(d):
    p = d.add_paragraph()
    r = p.add_run()
    for kind, text in (("begin", None), (None, 'TOC \\o "1-2" \\h \\z \\u'), ("separate", None), ("end", None)):
        if kind:
            el = OxmlElement("w:fldChar")
            el.set(qn("w:fldCharType"), kind)
            r._r.append(el)
            if kind == "separate":
                t = OxmlElement("w:t")
                t.text = L("(Table of contents – updated when the document is opened in Word: F9)",
                           "(İçindekiler – Word'de açınca güncellenir: F9)")
                r._r.append(t)
        else:
            it = OxmlElement("w:instrText")
            it.set(qn("xml:space"), "preserve")
            it.text = text
            r._r.append(it)


def dt(s):
    if LANG == "en":
        return s
    for a, b in (("Nov", "Kas"), ("Dec", "Ara")):
        s = s.replace(a, b)
    return s


def pic_grid(d, items, width=7.8):
    tb = d.add_table(rows=0, cols=2)
    for i in range(0, len(items), 2):
        cells = tb.add_row().cells
        for c, (path, cap) in zip(cells, items[i:i + 2]):
            c.paragraphs[0].alignment = WD_ALIGN_PARAGRAPH.CENTER
            c.paragraphs[0].add_run().add_picture(str(path), width=Cm(width))
            q = c.add_paragraph(cap)
            q.alignment = WD_ALIGN_PARAGRAPH.CENTER
            q.runs[0].italic = True
            q.runs[0].font.size = Pt(8.5)


def tr_cell(s):
    if LANG == "en":
        return s
    return (s.replace("(in Sema's PR #29)", "(Sema'nın #29 PR'ında)")
             .replace("no other member – #29 approved by Muhammet", "başka üye yok – #29'u Muhammet onayladı")
             .replace("K-7 follow-up", "K-7 devamı"))


def page_break(d):
    d.add_paragraph().add_run().add_break(WD_BREAK.PAGE)


# --------------------------------------------------------------------------------------------- data
UR = [
    ("UR-01", "A student sees which rooms are free on a chosen day, in 30-minute steps.",
     "Öğrenci seçtiği günde hangi odaların boş olduğunu 30 dakikalık adımlarla görür."),
    ("UR-02", "A student books a free room for an interval that follows the library rules.",
     "Öğrenci kütüphane kurallarına uyan bir aralık için boş bir oda ayırtır."),
    ("UR-03", "A student cancels a booking before it starts and ends it early once it has started.",
     "Öğrenci rezervasyonunu başlamadan iptal eder, başladıktan sonra erken bitirir."),
    ("UR-04", "A student sees a list of their own bookings and their status.",
     "Öğrenci kendi rezervasyonlarını ve durumlarını listede görür."),
    ("UR-05", "Desk staff see all bookings and blocks of a day on one screen.",
     "Masa görevlisi bir günün tüm rezervasyon ve kapatmalarını tek ekranda görür."),
    ("UR-06", "Desk staff cancel or end a booking on someone's behalf and block a room for maintenance.",
     "Masa görevlisi başkası adına iptal eder / erken bitirir ve odayı bakım için kapatır."),
    ("UR-07", "The library limits how many hours one student holds on one day (CR-01).",
     "Kütüphane bir öğrencinin bir günde tutabileceği süreyi sınırlar (CR-01)."),
    ("UR-08", "Desk staff confirm student bookings of computer labs before they become final (CR-02).",
     "Bilgisayar laboratuvarı rezervasyonları masa onayından sonra kesinleşir (CR-02)."),
    ("UR-09", "A student states the group size; a room that is too small is refused (CR-03).",
     "Öğrenci kişi sayısını girer; küçük gelen oda reddedilir (CR-03)."),
    ("UR-10", "Desk staff record why they cancelled someone else's booking (CR-03).",
     "Masa görevlisi başkasının rezervasyonunu neden iptal ettiğini yazar (CR-03)."),
    ("UR-11", "A student cannot hold rooms in two places at the same time (CR-03).",
     "Öğrenci aynı anda iki yerde oda tutamaz (CR-03)."),
]

def nfr_rows():
    return [
    ("NFR-01", L("Performance", "Performans"),
     L("p95 of 100 availability requests with 200 bookings ≤ 1 s", "200 kayıtla 100 müsaitlik isteğinde p95 ≤ 1 sn"),
     L("deployed release: p50 73 ms, p95 92 ms, max 115 ms (run 50542493818)",
       "dağıtılan sürüm: p50 73 ms, p95 92 ms, en çok 115 ms (run 50542493818)"), L("met", "karşılandı")),
    ("NFR-02", L("Integrity under concurrency", "Eşzamanlılıkta bütünlük"),
     L("of 8 simultaneous requests for one slot exactly 1 stored, 5/5 runs, H2 and PostgreSQL",
       "aynı aralık için 8 eşzamanlı istekten tam 1'i kaydedilir, 5/5 tekrar, H2 ve PostgreSQL"),
     L("ConcurrentBookingIT 5/5, ConcurrentQuotaIT 5/5, PostgresPersistenceIT; FI-01 shows the test can fail",
       "ConcurrentBookingIT 5/5, ConcurrentQuotaIT 5/5, PostgresPersistenceIT; FI-01 testin bozulabildiğini gösterir"),
     L("met", "karşılandı")),
    ("NFR-03", L("Security", "Güvenlik"),
     L("100 % of /api answer 401 anonymously, 100 % of /api/admin answer 403 to students",
       "/api uçlarının %100'ü anonim isteğe 401, /api/admin'in %100'ü öğrenciye 403 döner"),
     L("SecurityNfrIT: 12/12 endpoints 401, 6/6 admin endpoints 403; server text escaped in the page",
       "SecurityNfrIT: 12/12 uç 401, 6/6 yönetici ucu 403; sayfada sunucu metni kaçışlı"), L("met", "karşılandı")),
    ("NFR-04", L("Deployability and recovery", "Dağıtılabilirlik ve kurtarma"),
     L("deploy to health UP ≤ 90 s; failed deploy rolled back automatically, data kept",
       "dağıtımdan sağlıklı duruma ≤ 90 sn; başarısız dağıtım otomatik geri alınır, veri korunur"),
     L("v1.0.0 healthy after 29 s; drill: rollback after 75 s, booking kept", "v1.0.0 29 sn'de sağlıklı; tatbikat: 75 sn'de geri alma, kayıt korundu"),
     L("met", "karşılandı")),
    ("NFR-05", L("Maintainability", "Bakım kolaylığı"),
     L("line coverage of domain and service ≥ 80 %, build fails below", "domain ve service satır kapsamı ≥ %80, altında derleme düşer"),
     L(f"domain {R['cov_domain']}, service {R['cov_service']}", f"domain {R['cov_domain']}, service {R['cov_service']}"),
     L("met", "karşılandı")),
    ("NFR-06", L("Usability", "Kullanılabilirlik"),
     L("3 of 3 new users book and cancel within 2 minutes", "Nook'u görmemiş 3 kişiden 3'ü 2 dakikada ayırtıp iptal eder"),
     L("1 of 3 (1:30, 2:30, 4:00) on 17 Dec 2026", "17 Ara 2026'da 3 kişiden 1'i (1:30, 2:30, 4:00)"),
     L("NOT met", "KARŞILANMADI")),
    ]

CR = [
    ("CR-01", "daily booking quota (240 min)", "günlük rezervasyon kotası (240 dk)", "instructor", "hoca", "SR-16"),
    ("CR-02", "staff approval for computer labs (changed an implemented rule)",
     "bilgisayar laboratuvarı için masa onayı (uygulanmış bir kuralı değiştirdi)", "instructor", "hoca", "SR-10, SR-17–19"),
    ("CR-03", "group size, cancel reason, closed rooms, one place at a time",
     "kişi sayısı, iptal gerekçesi, kapalı oda, aynı anda tek yer", "team (M-1…M-4)", "ekip (M-1…M-4)", "SR-20–24"),
    ("CR-04", "fixes after the independent reviews (changed implemented rules)",
     "bağımsız incelemelerden gelen düzeltmeler (uygulanmış kuralları değiştirdi)", "reviews", "incelemeler", "SR-16, SR-22"),
    ("CR-05", "at most 2 pending lab requests", "en çok 2 bekleyen lab isteği", "Sinem (K-6)", "Sinem (K-6)", "SR-25"),
    ("CR-07", "a started block cannot be deleted", "başlamış kapatma silinemez", "Umut (K-8)", "Umut (K-8)", "SR-27"),
    ("CR-08", "blocks at most 14 days ahead", "kapatma en çok 14 gün sonrası için", "Muhammet (K-5)", "Muhammet (K-5)", "SR-28"),
    ("CR-09", "mandatory reason when rejecting a lab request", "lab isteği reddinde gerekçe zorunlu", "Sema (K-7)", "Sema (K-7)", "SR-29"),
    ("CR-10", "reason when staff end someone else's booking early",
     "görevli başkasının rezervasyonunu erken bitirirken gerekçe", "client (17 Dec)", "müşteri (17 Ara)", "SR-30"),
]

# no, item, rule, test, RED commit (run/failed), GREEN, refactor, author
CYCLES = [
    (1, "NOOK-2", "SR-03", "TimeSlotTest", "4f2c3e4 (5/3)", "76c8095", "–", "Muhammet + Claude", "Sinem (#1)"),
    (2, "NOOK-3", "SR-04", "BookingPolicyOpeningHoursTest", "2fcbc0a (8/5)", "aa02451", "–", "Muhammet + Claude", "Sinem (#2)"),
    (3, "NOOK-3", "SR-05, SR-06", "BookingPolicyDurationTest", "48d2ba9 (9/6)", "f1d5cba", "7e50fe3", "Muhammet + Claude", "Sinem (#2)"),
    (4, "NOOK-4", "SR-07, SR-08", "BookingPolicyTimingTest", "332b87f (6/3)", "16a60f4", "–", "Muhammet + Claude", "Sinem (#3)"),
    (5, "NOOK-5", "SR-03, SR-10", "ReservationApiIT", "b03babb (10/1)", "fd0cdf7", "–", "Muhammet + Claude", "Sinem (#4)"),
    (6, "NOOK-7", "SR-11", "ReservationCancelTest", "90edd32 (7/4)", "08708a8", "–", "Muhammet + Claude", "Sinem (#6)"),
    (7, "NOOK-8", "SR-12", "ReservationEndNowTest", "8ee2f98 (6/6)", "b00edc4", "a27504a", "Muhammet + Claude", "Sinem (#7)"),
    (8, "NOOK-14", "SR-16 (CR-01)", "BookingPolicyQuotaTest + QuotaApiIT", "7e10545 (5/2)", "d0b0137", "–", "Muhammet + Claude", "Umut (#13)"),
    (9, "NOOK-15", "SR-17, SR-18 (CR-02)", "ReservationApprovalTest", "bb94b7d (10/7)", "960e31a", "–", "Muhammet + Claude", "Umut (#14)"),
    (10, "NOOK-17", "SR-20 (M-1)", "BookingPolicyCapacityTest + CapacityApiIT", "99d4493 (4/2)", "07eb65d", "–", "Muhammet + Claude", "Sema (#16)"),
    (11, "NOOK-18", "SR-21 (M-2)", "ReservationCancelReasonTest", "9623c8c (4/3)", "caa36f9", "–", "Muhammet + Claude", "Sema (#17)"),
    (12, "NOOK-19", "SR-23 (M-3)", "BookingPolicyRoomOpenTest + InactiveRoomApiIT", "270f430 (2/1)", "564c7a9", "–", "Muhammet + Claude", "Sema (#18)"),
    (13, "NOOK-20", "SR-24 (M-4)", "OwnOverlapApiIT", "b2d3271 (4/1)", "a7940f9", "05e7f19", "Muhammet + Claude", "Sema (#19), Sinem (#25)"),
    (14, "NOOK-21", "SR-22 (CR-04)", "ReservationApprovalTest + LabApprovalApiIT", "ad50a81 (13/1)", "f73fbf0", "–", "Muhammet + Claude", "Sema (#20)"),
    (15, "NOOK-21", "SR-16 (CR-04)", "QuotaApiIT", "b518446 (5/1)", "725628f", "–", "Muhammet + Claude", "Sema (#20)"),
    (16, "NOOK-21", "SR-16, SR-09 (CR-04)", "ConcurrentQuotaIT", "e141d4f (5/5)", "1d2e09a", "–", "Muhammet + Claude", "Sema (#20)"),
    (17, "NOOK-22", "SR-28 (K-5)", "BlockHorizonApiIT", "8741247 (3/1)", "85ed0f9", "8122d28", "Muhammet + Claude", "Sinem (#26)"),
    (18, "NOOK-23", "SR-25 (K-6)", "PendingLimitApiIT", "791cacd (4/1)", "f6728cd", "025fa3b", "Sinem + Claude", "Muhammet (#27)"),
    (19, "NOOK-25", "SR-27 (K-8)", "BlockDeleteApiIT", "6474b0e (3/1)", "fb5a72d", "932db3b", "Umut + Gemini", "Muhammet (#28)"),
    (20, "NOOK-29", "SR-08, SR-28", "BlockHorizonApiIT", "60f27b0 (6/1)", "695c65e", "–", "Muhammet + Claude", "Umut (#30), Sinem (#31)"),
    (21, "NOOK-24", "SR-29 (K-7 follow-up)", "LabApprovalApiIT", "61aea9d (8/1)", "a1c7bb2", "–", "Muhammet + Claude (in Sema's PR #29)", "no other member – #29 approved by Muhammet"),
    (22, "NOOK-37", "SR-30 (K-7b)", "EndNowReasonApiIT", "36489d7 (1/1)", "cc35955", "e172852", "Sema + Gemini", "Muhammet (#36)"),
]

DEFECTS = [
    ("DEF-01", "Book/Clear buttons visible with nothing selected", "Seçim yokken Ayırt/Temizle düğmeleri görünüyordu",
     "UI walkthrough", "arayüz turu", "CSS fixed; UI walkthrough added to DoD (P-1)", "CSS düzeltildi; arayüz turu DoD'ye eklendi (P-1)"),
    ("DEF-02", "Lab request could show 'Booked' while pending", "Lab isteği beklemedeyken 'Ayrıldı' yazabiliyordu",
     "code reading", "kod okuma", "message reads the POST response", "mesaj POST cevabından okunuyor"),
    ("DEF-03", "Security test bound wrong (9 vs ≥ 10 endpoints)", "Güvenlik testinde yanlış sınır (9'a karşı ≥ 10 uç)",
     "first test run", "ilk test koşusu", "bound corrected – product was right", "sınır düzeltildi – ürün doğruydu"),
    ("DEF-04", "Inactive room could be booked", "Kapalı oda ayrılabiliyordu",
     "code reading, code review", "kod okuma, kod incelemesi", "fixed test-first (cycle 12)", "test önce yazılarak düzeltildi (döngü 12)"),
    ("DEF-05", "Wrong error code in a concurrency test", "Eşzamanlılık testinde yanlış hata kodu",
     "full verify run", "tam verify koşusu", "rule order fixed; 'full verify before GREEN' in DoD", "kural sırası düzeltildi; 'GREEN öncesi tam verify' DoD'ye girdi"),
    ("DEF-06", "Desk 'Cancel' always failed (reason missing)", "Masa 'İptal' hep başarısızdı (gerekçe yok)",
     "code reading", "kod okuma", "reason field added to the page", "sayfaya gerekçe alanı eklendi"),
    ("DEF-07", "Undecided lab request blocked the lab forever", "Karar verilmemiş lab isteği labı süresiz kilitliyordu",
     "review 1 + code review", "inceleme 1 + kod incelemesi", "lapse rule SR-22 (cycle 14)", "süre dolumu kuralı SR-22 (döngü 14)"),
    ("DEF-08", "Ending early gave quota back", "Erken bitirmek kotayı geri veriyordu",
     "review 1 + code review", "inceleme 1 + kod incelemesi", "ENDED_EARLY counts (cycle 15)", "ENDED_EARLY sayılıyor (döngü 15)"),
    ("DEF-09", "4 parallel requests exceeded the quota (720 > 240 min)", "4 paralel istek kotayı aştı (720 > 240 dk)",
     "code review, RED 5/5", "kod incelemesi, RED 5/5", "user row locked first (cycle 16)", "önce kullanıcı satırı kilitleniyor (döngü 16)"),
    ("DEF-10", "Script injection in the desk view", "Masa ekranında betik enjeksiyonu",
     "code review", "kod incelemesi", "all server text escaped", "tüm sunucu metni kaçışlı"),
    ("DEF-11", "PostgreSQL race test could not detect a race", "PostgreSQL yarış testi yarışı yakalayamıyordu",
     "code review", "kod incelemesi", "latch + futures", "latch + future'lar"),
    ("DEF-12", "Deploy step claimed a rollback it could not do", "Dağıtım adımı yapamadığı geri almayı iddia ediyordu",
     "code review", "kod incelemesi", "step renamed; drill workflow", "adım yeniden adlandırıldı; tatbikat iş akışı"),
    ("DEF-13", "First CI runs failed in 1 s: mvnw not executable", "İlk CI koşuları 1 sn'de düştü: mvnw çalıştırılabilir değil",
     "first pipeline run", "ilk hat koşusu", "file mode fixed (PR #22)", "dosya izni düzeltildi (PR #22)"),
    ("DEF-14", "Acceptance check green although no test ran", "Hiç test koşmadan kabul kontrolü yeşil görünüyordu",
     "PR review (Sinem)", "PR incelemesi (Sinem)", "check fails without test reports (PR #30)", "test raporu yoksa kontrol düşüyor (PR #30)"),
]


def report(lang):
    global LANG
    LANG = lang
    d = new_doc()
    tag_sha = git("rev-parse", "--short", "v1.0.0^{commit}")

    # ---------------------------------------------------------------- cover
    d.add_paragraph()
    t = d.add_heading("Nook", 0)
    t.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p = d.add_paragraph(L("Final report – study room and computer-lab reservation",
                          "Final raporu – çalışma odası ve bilgisayar laboratuvarı rezervasyonu"))
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.runs[0].font.size = Pt(14)
    p = d.add_paragraph(L("Software Engineering – Semester Project 2026 Fall · Topic 1 · Kanban",
                          "Yazılım Mühendisliği – 2026 Güz Dönem Projesi · Konu 1 · Kanban"))
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    roles_tr = {"Flow keeper": "Akış sorumlusu", "Client liaison": "Müşteri temsilcisi",
                "Pipeline owner": "Hat (CI) sorumlusu", "Requirements keeper": "Gereksinim sorumlusu"}
    table(d, [L("Member", "Üye"), L("Student no.", "Öğrenci no."), L("Kanban role", "Kanban rolü")],
          [[n, s, L(r, roles_tr[r])] for n, s, r in TEAM], [6, 4, 5])
    para(d, "https://github.com/SessizMuezzin/nook" + L(" (public)", " (herkese açık)"), L("Repository: ", "Depo: "))
    para(d, "Jira NOOK, https://nook-swe.atlassian.net" + L(" (access on request)", " (erişim istek üzerine)"),
         L("Board: ", "Pano: "))
    para(d, L(f"tag v1.0.0, source revision {tag_sha}, image ghcr.io/sessizmuezzin/nook:v1.0.0",
              f"v1.0.0 etiketi, kaynak sürümü {tag_sha}, imaj ghcr.io/sessizmuezzin/nook:v1.0.0"),
         L("Release for assessment: ", "Değerlendirilecek sürüm: "))
    para(d, L("the repository is public since 20 Dec 2026, so no account is needed.",
              "depo 20 Ara 2026'dan beri herkese açık; hesap gerekmez."), L("Instructor access: ", "Hoca erişimi: "))
    if lang == "tr":
        para(d, "Bu belge İngilizce final raporunun (Nook-Final-Report.docx) Türkçe karşılığıdır; teknik adlar "
                "(sınıf, test, uç adları) özgün hâliyle bırakıldı.")
    page_break(d)
    c = d.add_paragraph()
    c.add_run(L("Contents", "İçindekiler")).bold = True
    c.runs[0].font.size = Pt(14)
    toc(d)
    page_break(d)

    # ---------------------------------------------------------------- 1 summary
    h(d, L("1. Summary", "1. Özet"))
    para(d, L("Nook replaces the paper list at the library desk. Students see free study rooms and computer labs, book "
              "and cancel them; desk staff see the whole day, approve lab requests and close rooms for maintenance. "
              "We built it with Kanban and test-first development, changed the requirements ten times on "
              "request, and delivered every change through an automated pipeline that tests, packages, deploys and "
              "checks the release.",
              "Nook, kütüphane masasındaki kâğıt listenin yerini alır. Öğrenciler boş çalışma odalarını ve bilgisayar "
              "laboratuvarlarını görür, ayırtır ve iptal eder; masa görevlileri günün tamamını görür, lab isteklerini "
              "onaylar ve odaları bakım için kapatır. Ürünü Kanban ve test önce geliştirme ile yaptık; "
              "gereksinimler istek üzerine on kez değişti ve her değişiklik test eden, paketleyen, dağıtan ve sürümü "
              "kontrol eden otomatik bir hattan geçti."))
    table(d, [L("Measure", "Ölçü"), L("Value", "Değer"), L("Source", "Kaynak")], [
        [L("Requirements", "Gereksinimler"), L("11 user, 29 system, 6 non-functional", "11 kullanıcı, 29 sistem, 6 işlevsel olmayan"), "srs.md (1.7)"],
        [L("Change requests", "Değişiklik istekleri"), "CR-01…CR-10", "change-log.md"],
        [L("Test-first cycles", "Test önce döngüleri"), L("22, each with a recorded RED run", "22, her birinin kayıtlı RED koşusu var"), "tdd-cycles.md"],
        [L("Automated tests", "Otomatik testler"), L("89 unit + 94 integration/acceptance, all green", "89 birim + 94 entegrasyon/kabul, hepsi yeşil"), "run 50542493818"],
        [L("Coverage of the rule core", "Kural çekirdeği kapsamı"), f"domain {R['cov_domain']}, service {R['cov_service']}", "JaCoCo"],
        [L("Deploy of v1.0.0", "v1.0.0 dağıtımı"), L("healthy after 29 s (limit 90 s)", "29 sn'de sağlıklı (sınır 90 sn)"), "run 50542493818"],
        [L("Rollback drill", "Geri alma tatbikatı"), L("automatic rollback after 75 s, data kept", "75 sn'de otomatik geri alma, veri korundu"), "run 50542949852"],
        [L("Defects logged", "Kayıtlı hatalar"), L("14, each with cause and fix", "14, her birinin nedeni ve düzeltmesi var"), "defect-log.md"],
        [L("Merged pull requests", "Birleştirilen PR'lar"), L("37; median review wait 1.9 h", "37; ortanca inceleme bekleme 1,9 sa"), "flow-metrics.md"],
        [L("Usability (NFR-06)", "Kullanılabilirlik (NFR-06)"), L("1 of 3 within 2 min – not met", "3 kişiden 1'i 2 dk içinde – karşılanmadı"), "usability-test.md"],
    ], [5, 7, 5])

    # ---------------------------------------------------------------- 2 problem and client
    h(d, L("2. Problem and client", "2. Problem ve müşteri"))
    para(d, L("The client is the library desk, role-played by Sinem Işık. The initial brief is frozen in "
              "client-brief.md; on 17 Dec 2026 the client answered all prepared questions in writing (GitHub issue #32, "
              "recorded by Sema Çakıcı in elicitation.md, PR #35).",
              "Müşteri kütüphane masasıdır; rolü Sinem Işık üstlendi. İlk talep client-brief.md'de sabitlendi; 17 Ara "
              "2026'da müşteri hazırlanan tüm soruları yazılı cevapladı (GitHub issue #32, Sema Çakıcı tarafından "
              "elicitation.md'ye işlendi, PR #35)."))
    para(d, L("What goes wrong with the paper list (client's words, I1-2):", "Kâğıt listede ne ters gidiyor (müşterinin sözleri, I1-2):"))
    bullets(d, [
        L("two groups are written into the same slot; entries are erased or unreadable;", "aynı saate iki grup yazılıyor; kayıtlar siliniyor ya da okunmuyor;"),
        L("queues at the desk at peak hours;", "yoğun saatlerde masada kuyruk oluşuyor;"),
        L("nobody knows who did not show up, so rooms are held empty;", "kimin gelmediği bilinmiyor, odalar boş tutuluyor;"),
        L("labs are scarce and supervised, so the desk must approve them;", "laboratuvarlar az ve gözetimli, bu yüzden masa onaylamalı;"),
        L("staff actions (cancellation, blocks) need a reason the student can see.", "görevli işlemleri (iptal, kapatma) öğrencinin görebileceği bir gerekçe istiyor."),
    ])
    para(d, L("Rules from the client: open 08:00–22:00 every day, 6 study rooms (A-1…B-3) and 2 computer labs "
              "(LAB-1, LAB-2), 30–180 minutes on a 30-minute grid, at most 14 days ahead (I1-5).",
              "Müşteriden gelen kurallar: her gün 08:00–22:00 açık, 6 çalışma odası (A-1…B-3) ve 2 bilgisayar "
              "laboratuvarı (LAB-1, LAB-2), 30 dakikalık adımlarla 30–180 dakika, en çok 14 gün sonrası (I1-5)."))
    para(d, L("At the end the client accepted the MVP and named two gaps: no-show tracking and e-mail/notifications "
              "(Q-05, deferred).",
              "Sonunda müşteri MVP'yi kabul etti ve iki eksik söyledi: gelmeyenlerin takibi ve e-posta/bildirim "
              "(Q-05, ertelendi)."))

    # ---------------------------------------------------------------- 3 product
    h(d, L("3. Product", "3. Ürün"))
    para(d, L("Delivered features:", "Teslim edilen özellikler:"))
    bullets(d, [
        L("availability grid of all rooms for a day (28 half-hour steps, free / booked / blocked / past);",
          "bir gün için tüm odaların müsaitlik tablosu (28 yarım saatlik adım; boş / dolu / kapalı / geçmiş);"),
        L("booking with all rules SR-03…SR-30: no overlap, opening hours, duration and grid, not in the past, 14-day "
          "horizon, 240-min daily quota, lab approval, group size, closed rooms, one place at a time, at most 2 pending "
          "lab requests;",
          "SR-03…SR-30 kurallarıyla rezervasyon: çakışma yok, açılış saatleri, süre ve adım, geçmişe yok, 14 gün "
          "sınırı, günlük 240 dk kota, lab onayı, kişi sayısı, kapalı oda, aynı anda tek yer, en çok 2 bekleyen lab isteği;"),
        L("cancel before the start and end early after it; staff must give a reason when they act on someone else's booking;",
          "başlamadan iptal, başladıktan sonra erken bitirme; görevli başkasının rezervasyonuna işlem yaparken gerekçe yazmak zorunda;"),
        L("desk day view, maintenance blocks (≤ 14 days ahead, a started block cannot be deleted), lab approve/reject with reason;",
          "masa gün görünümü, bakım kapatmaları (≤ 14 gün sonrası, başlamış kapatma silinemez), gerekçeli lab onay/ret;"),
        L("sign-in with two roles (student, staff); health and version endpoints; Docker image.",
          "iki rolle giriş (öğrenci, görevli); sağlık ve sürüm uçları; Docker imajı."),
    ])
    shots = [
        ("ui-1-login.png", "Sign-in", "Giriş"),
        ("ui-2-student.png", "Student view: availability grid and own bookings", "Öğrenci ekranı: müsaitlik tablosu ve kendi rezervasyonları"),
        ("ui-3-desk.png", "Desk view: day overview and blocks", "Masa ekranı: gün görünümü ve kapatmalar"),
        ("ui-4-lab-pending.png", "A lab request waits for approval (CR-02)", "Lab isteği onay bekliyor (CR-02)"),
        ("ui-5-desk-approve.png", "Desk approves or rejects with a reason", "Masa gerekçeyle onaylıyor veya reddediyor"),
        ("ui-6-desk-cancel-reason.png", "Desk cancels with a reason; HTML in a reason is shown as text",
         "Masa gerekçeyle iptal ediyor; gerekçedeki HTML düz metin gösteriliyor"),
    ]
    pic_grid(d, [(SHOTS / f, L(en, tr)) for f, en, tr in shots])
    para(d, L("Deferred: no-show tracking, notifications, recurring bookings. Out of scope: university SSO, real "
              "calendars, door hardware, real personal data (all data is synthetic).",
              "Ertelenenler: gelmeyen takibi, bildirimler, tekrarlayan rezervasyon. Kapsam dışı: üniversite tek "
              "oturum açma, gerçek takvimler, kapı donanımı, gerçek kişisel veri (tüm veriler sentetik)."))

    # ---------------------------------------------------------------- 4 requirements
    h(d, L("4. Requirements", "4. Gereksinimler"))
    para(d, L("The SRS (docs/requirements/srs.md, version 1.7) follows Sommerville [3] and ISO/IEC/IEEE 29148 [4]. It has three levels: user requirements (UR) in the "
              "client's language, system requirements (SR) with exact, testable criteria and error codes, and "
              "non-functional requirements (NFR) with numbers. traceability.md links every SR to its UR or CR, to "
              "its tests and to its commits.",
              "SRS (docs/requirements/srs.md, sürüm 1.7) Sommerville [3] ve ISO/IEC/IEEE 29148 [4] yapısını izler ve üç düzeydir: müşterinin diliyle kullanıcı gereksinimleri "
              "(UR), kesin ve test edilebilir ölçütlü, hata kodlu sistem gereksinimleri (SR) ve sayılarla işlevsel "
              "olmayan gereksinimler (NFR). traceability.md her SR'yi UR veya CR'sine, testlerine ve commit'lerine bağlar."))
    h(d, L("4.1 User requirements", "4.1 Kullanıcı gereksinimleri"), 2)
    table(d, ["ID", L("Requirement", "Gereksinim")], [[i, L(en, tr)] for i, en, tr in UR], [2, 15])
    h(d, L("4.2 System requirements by area", "4.2 Alanlara göre sistem gereksinimleri"), 2)
    table(d, [L("Area", "Alan"), "SR", L("Examples", "Örnekler")], [
        [L("Availability", "Müsaitlik"), "SR-01, SR-02", L("28 steps per room; BLOCKED > BOOKED > PAST > FREE", "oda başına 28 adım; KAPALI > DOLU > GEÇMİŞ > BOŞ")],
        [L("Booking rules", "Rezervasyon kuralları"), "SR-03…SR-10, SR-23, SR-24",
         L("overlap 409, 08:00–22:00, 30–180 min, grid, not in the past, ≤ 14 days, exactly one of parallel requests",
           "çakışma 409, 08:00–22:00, 30–180 dk, adım, geçmişe yok, ≤ 14 gün, paralel isteklerden tam biri")],
        [L("Lifecycle", "Yaşam döngüsü"), "SR-11, SR-12, SR-21, SR-30", L("cancel until start, end early, reasons for staff", "başlangıca kadar iptal, erken bitirme, görevli gerekçeleri")],
        [L("Desk", "Masa"), "SR-13, SR-14, SR-27, SR-28", L("day view, blocks with reason, ≤ 14 days, started block stays", "gün görünümü, gerekçeli kapatma, ≤ 14 gün, başlamış kapatma kalır")],
        [L("Security", "Güvenlik"), "SR-15", L("401 for anonymous, 403 for students on admin endpoints", "anonime 401, yönetici uçlarında öğrenciye 403")],
        [L("Quota and labs", "Kota ve lab"), "SR-16…SR-20, SR-22, SR-25, SR-29",
         L("240 min/day, lab approval, lapse, ≤ 2 pending, rejection reason, group size", "günde 240 dk, lab onayı, süre dolumu, ≤ 2 bekleyen, ret gerekçesi, kişi sayısı")],
    ], [3.5, 4.5, 9])
    h(d, L("4.3 Non-functional requirements and measured results", "4.3 İşlevsel olmayan gereksinimler ve ölçülen sonuçlar"), 2)
    table(d, ["NFR", L("Quality", "Nitelik"), L("Target", "Hedef"), L("Measured (v1.0.0)", "Ölçülen (v1.0.0)"), L("Status", "Durum")],
          [list(n) for n in nfr_rows()], [1.6, 2.6, 5, 5.6, 2.2])
    h(d, L("4.4 Validation", "4.4 Doğrulama"), 2)
    bullets(d, [
        L("Requirement review 1 (AI agent, labelled as such): 14 findings; 3 hidden rule defects behind 'verified' (DEF-07…09), all reproduced RED and fixed.",
          "Gereksinim incelemesi 1 (yapay zekâ ajanı, öyle etiketlendi): 14 bulgu; 'doğrulandı' görünen 3 gizli kural hatası (DEF-07…09), hepsi önce RED ile gösterildi ve düzeltildi."),
        L("Review 2 by a classmate (Berra Söyler, 19 Dec 2026): 7 questions, answered in SRS 1.7 (PR #37).",
          "İnceleme 2, bir sınıf arkadaşı (Berra Söyler, 19 Ara 2026): 7 soru, SRS 1.7'de cevaplandı (PR #37)."),
        L("Client session (17 Dec 2026): answers to I1-1…I2-4 and Q-01…Q-06, acceptance of CR-03 and CR-05…CR-10.",
          "Müşteri oturumu (17 Ara 2026): I1-1…I2-4 ve Q-01…Q-06 cevapları, CR-03 ve CR-05…CR-10 kabulü."),
        L("Acceptance scenarios AS-1…AS-3 run as automated tests against the deployed release.",
          "Kabul senaryoları AS-1…AS-3, dağıtılan sürüme karşı otomatik test olarak koşuyor."),
    ])

    # ---------------------------------------------------------------- 5 changes
    h(d, L("5. Requirement changes", "5. Gereksinim değişiklikleri"))
    para(d, L("Each change request in change-log.md records requester, reason, original and revised criteria, impact "
              "and regression evidence. CR-02 and CR-04 changed rules that were already implemented and tested; the "
              "old tests were changed first (RED), then the code. CR-06 was withdrawn.",
              "change-log.md'deki her değişiklik isteği isteyeni, gerekçeyi, eski ve yeni ölçütü, etkiyi ve gerileme "
              "kanıtını içerir. CR-02 ve CR-04 zaten uygulanmış ve test edilmiş kuralları değiştirdi; önce eski testler "
              "değiştirildi (RED), sonra kod. CR-06 geri çekildi."))
    table(d, ["CR", L("Change", "Değişiklik"), L("Requested by", "İsteyen"), "SR"],
          [[c, L(en, tr), L(re, rt), s] for c, en, tr, re, rt, s in CR], [1.6, 9, 3.4, 3])

    # ---------------------------------------------------------------- 6 design
    h(d, L("6. Architecture and design", "6. Mimari ve tasarım"))
    para(d, L("Nook is one Spring Boot application (Java 21) with a PostgreSQL 17 database: a small layered monolith. "
              "The page (index.html, app.js) talks JSON over HTTP to the API.",
              "Nook, PostgreSQL 17 veritabanlı tek bir Spring Boot uygulamasıdır (Java 21): küçük, katmanlı bir monolit. "
              "Sayfa (index.html, app.js) API ile HTTP üzerinden JSON konuşur."))
    table(d, [L("Layer", "Katman"), L("Responsibility", "Sorumluluk")], [
        ["web", L("HTTP mapping, input validation, errors as problem details", "HTTP eşleme, girdi doğrulama, hataları problem detail olarak döndürme")],
        ["service", L("transactions, row locks, loading what the rules need", "işlemler (transaction), satır kilitleri, kuralların ihtiyaç duyduğu veriyi yükleme")],
        ["domain", L("all business rules as plain Java (BookingPolicy, Reservation, TimeSlot, RoomBlock)",
                     "tüm iş kuralları sade Java olarak (BookingPolicy, Reservation, TimeSlot, RoomBlock)")],
        ["persistence", L("Spring Data JPA queries; Flyway migrations V1–V5", "Spring Data JPA sorguları; Flyway göçleri V1–V5")],
        ["config", L("security (HTTP Basic, two roles), clock, rule parameters", "güvenlik (HTTP Basic, iki rol), saat, kural parametreleri")],
    ], [3, 14])
    table(d, ["ADR", L("Decision", "Karar"), L("Trade-off", "Bedel / kazanç")], [
        ["ADR-001", L("rules in a framework-free domain", "kurallar çatıdan bağımsız domain'de"), L("mapping code vs. fast, precise unit tests", "eşleme kodu, karşılığında hızlı ve kesin birim testleri")],
        ["ADR-002", L("row lock per room instead of an exclusion constraint", "dışlama kısıtı yerine oda başına satır kilidi"), L("less parallelism per room vs. correct on H2 and PostgreSQL (FI-01)", "oda başına daha az paralellik, karşılığında H2 ve PostgreSQL'de doğruluk (FI-01)")],
        ["ADR-003", L("HTTP Basic, stateless, bcrypt", "HTTP Basic, durumsuz, bcrypt"), L("simple and testable vs. needs HTTPS in production", "basit ve test edilebilir, ama üretimde HTTPS gerekir")],
        ["ADR-004", L("one injected clock", "tek, enjekte edilen saat"), L("exact time-boundary tests", "kesin zaman sınırı testleri")],
        ["ADR-005", L("expand-only migrations", "yalnız genişleten göçler"), L("no drop in one step vs. rollback keeps the data", "tek adımda silme yok, karşılığında geri almada veri korunur")],
    ], [2.2, 6.5, 8.3])
    para(d, L("Tools: GitHub (code, pull requests, reviews, tags), Jira (Kanban board NOOK), GitHub Actions (pipeline), "
              "Maven + JUnit 5 + AssertJ + MockMvc + Testcontainers, JaCoCo, Docker Compose, GitHub Container Registry.",
              "Araçlar: GitHub (kod, PR, inceleme, etiket), Jira (Kanban panosu NOOK), GitHub Actions (hat), "
              "Maven + JUnit 5 + AssertJ + MockMvc + Testcontainers, JaCoCo, Docker Compose, GitHub Container Registry."))

    # ---------------------------------------------------------------- 7 TDD
    h(d, L("7. Test-driven development", "7. Test güdümlü geliştirme (TDD)"))
    para(d, L("Every business rule started with a test that failed for the right reason (red–green–refactor [5]). tools/tdd-run.sh runs Maven "
              "and stores the raw output with branch and parent commit in evidence/tdd/, so the RED run can be checked "
              "in git history. A cycle counts only if its RED commit comes before its GREEN commit.",
              "Her iş kuralı, doğru nedenle başarısız olan bir testle başladı (kırmızı–yeşil–yeniden düzenleme [5]). tools/tdd-run.sh Maven'ı çalıştırır ve "
              "ham çıktıyı dal ve üst commit bilgisiyle evidence/tdd/ altına kaydeder; böylece RED koşusu git geçmişinde "
              "doğrulanabilir. Bir döngü ancak RED commit'i GREEN commit'inden önceyse sayılır."))
    table(d, ["#", L("Item", "İş"), L("Rule", "Kural"), "Test", L("RED (run/failed)", "RED (koşan/düşen)"), "GREEN", "REFACTOR",
              L("Written by", "Yazan"), L("Reviewed by (PR)", "İnceleyen (PR)")],
          [[str(c[0]), *[tr_cell(x) for x in c[1:]]] for c in CYCLES], [0.6, 1.5, 2.2, 3.6, 2.1, 1.4, 1.5, 2.1, 2.4])
    para(d, L("“Written by” is the account that made the commits and the AI that helped; “Reviewed by” is the team member "
              "who reviewed and approved the pull request (GitHub review or review comment). Every cycle except 21 was "
              "reviewed by another member (cycle 21 was added to Sema's PR #29, which Muhammet approved).",
              "“Yazan”, commit'leri yapan hesap ve yardım eden yapay zekâdır; “İnceleyen”, PR'ı inceleyip onaylayan ekip "
              "üyesidir (GitHub incelemesi ya da inceleme yorumu). 21. döngü dışında her döngüyü başka bir üye inceledi (21. döngü Sema'nın #29 numaralı PR'ına eklendi; o PR'ı Muhammet onayladı)."))
    para(d, L("Each member owns one cycle: Muhammet K-5 (17), Sinem K-6 (18), Umut K-8 (19), Sema K-7b (22). K-7 was "
              "written code-first and is not counted; cycle 21 adds its missing RED step.",
              "Her üyenin bir döngüsü var: Muhammet K-5 (17), Sinem K-6 (18), Umut K-8 (19), Sema K-7b (22). K-7 önce "
              "kod yazılarak yapıldığı için sayılmadı; 21. döngü onun eksik RED adımını ekler."))
    para(d, L("Example (cycle 22, Sema): the RED run failed with “Status expected:<422> but was:<200>” – staff could end "
              "someone else's booking without a reason because the rule did not exist yet. GREEN added the check; "
              "REFACTOR covered blank and too-long reasons (4 tests).",
              "Örnek (22. döngü, Sema): RED koşusu “Status expected:<422> but was:<200>” ile düştü – kural henüz "
              "olmadığı için görevli başkasının rezervasyonunu gerekçesiz bitirebiliyordu. GREEN kontrolü ekledi; "
              "REFACTOR boş ve fazla uzun gerekçeleri kapsadı (4 test)."))
    para(d, L("Fault injection proves that tests can fail: FI-01 removed the room lock → the concurrency test failed in "
              "5 of 5 runs; FI-02 changed the quota comparison to >= → the boundary test failed.",
              "Hata enjeksiyonu testlerin gerçekten düşebildiğini kanıtlar: FI-01 oda kilidini kaldırdı → eşzamanlılık "
              "testi 5 koşunun 5'inde düştü; FI-02 kota karşılaştırmasını >= yaptı → sınır testi düştü."))

    # ---------------------------------------------------------------- 8 testing
    h(d, L("8. Testing and quality", "8. Test ve kalite"))
    table(d, [L("Level", "Düzey"), L("What it checks", "Neyi kontrol eder"), L("Result in v1.0.0", "v1.0.0 sonucu")], [
        [L("Unit", "Birim"), L("rules in domain and service, with a fixed clock", "domain ve service kuralları, sabit saatle"), L("89, all green", "89, hepsi yeşil")],
        [L("Integration", "Entegrasyon"), L("HTTP API + database, security, concurrency, PostgreSQL 17", "HTTP API + veritabanı, güvenlik, eşzamanlılık, PostgreSQL 17"), L("94, all green in CI", "94, CI'da hepsi yeşil")],
        [L("Acceptance (deployed)", "Kabul (dağıtılmış)"), L("AS-1…AS-3 and NFR-01 against the running release", "çalışan sürüme karşı AS-1…AS-3 ve NFR-01"), L("smoke + 5 tests green", "duman + 5 test yeşil")],
        [L("UI walkthrough", "Arayüz turu"), L("headless browser with screenshots on every UI change", "her arayüz değişikliğinde ekran görüntülü başsız tarayıcı"), "ui-1…ui-6"],
        [L("Usability", "Kullanılabilirlik"), L("3 students who had not seen Nook", "Nook'u görmemiş 3 öğrenci"), L("1 of 3 within 2 min", "3 kişiden 1'i 2 dk içinde")],
    ], [3.5, 8.5, 5])
    para(d, L("Coverage gate: the build fails if line coverage of domain or service falls below 80 %. In v1.0.0: domain "
              f"{R['cov_domain']} (239 of 241 lines), service {R['cov_service']} (144 of 147 lines).",
              "Kapsam kapısı: domain veya service satır kapsamı %80'in altına inerse derleme düşer. v1.0.0'da: domain "
              f"{R['cov_domain']} (241 satırın 239'u), service {R['cov_service']} (147 satırın 144'ü)."))
    h(d, L("8.1 Defects", "8.1 Hatalar"), 2)
    para(d, L("All 14 defects are in defect-log.md with how they were found, their cause and the fix. Five were found "
              "only by reviews after our own tests were green.",
              "14 hatanın tamamı nasıl bulunduğu, nedeni ve düzeltmesiyle defect-log.md'de. Beşi ancak bizim testlerimiz "
              "yeşilken incelemelerde bulundu."))
    table(d, ["ID", L("Defect", "Hata"), L("Found by", "Bulan"), L("Fix", "Düzeltme")],
          [[i, L(a, b), L(c, e), L(f, g)] for i, a, b, c, e, f, g in DEFECTS], [1.6, 6.4, 3.4, 5.6])
    h(d, L("8.2 Usability test", "8.2 Kullanılabilirlik testi"), 2)
    para(d, L("On 17 Dec 2026 three students who had never seen Nook got only a task card: book a room and cancel it. "
              "Times: 1:30, 2:30 and 4:00 – only one within the 2-minute target, so NFR-06 is not met. One participant "
              "hesitated at the cancel step; a clearer cancel button is the first improvement after the MVP.",
              "17 Ara 2026'da Nook'u hiç görmemiş üç öğrenciye yalnızca bir görev kartı verildi: oda ayırt ve iptal et. "
              "Süreler: 1:30, 2:30 ve 4:00 – yalnız biri 2 dakika hedefinde, bu yüzden NFR-06 karşılanmadı. Bir "
              "katılımcı iptal adımında duraksadı; daha belirgin bir iptal düğmesi MVP sonrası ilk iyileştirme."))

    # ---------------------------------------------------------------- 9 CI/CD
    h(d, L("9. Continuous integration and delivery", "9. Sürekli entegrasyon ve teslim"))
    table(d, [L("Stage", "Aşama"), L("What happens", "Ne olur"), L("Fails when", "Ne zaman düşer")], [
        [L("Build and test", "Derleme ve test"), "./mvnw verify", L("a test fails or coverage < 80 %", "bir test düşerse ya da kapsam < %80")],
        [L("Package", "Paketleme"), L("Docker image → ghcr.io/sessizmuezzin/nook:sha-…, :main, :vX.Y.Z", "Docker imajı → ghcr.io/sessizmuezzin/nook:sha-…, :main, :vX.Y.Z"), L("the image cannot be built or pushed", "imaj oluşturulamaz ya da gönderilemezse")],
        [L("Deploy (test env.)", "Dağıtım (test ortamı)"), L("docker compose with PostgreSQL; wait for health UP", "PostgreSQL ile docker compose; sağlık UP beklenir"), L("not healthy within 90 s", "90 sn içinde sağlıklı değilse")],
        [L("Acceptance", "Kabul"), L("smoke test + acceptance tests against the deployed release", "dağıtılan sürüme karşı duman testi + kabul testleri"), L("a test fails or no test report exists (DEF-14)", "bir test düşerse ya da test raporu yoksa (DEF-14)")],
        [L("Rollback drill (on demand)", "Geri alma tatbikatı (isteğe bağlı)"), L("previous → current → broken → automatic rollback → previous", "önceki → güncel → bozuk → otomatik geri alma → önceki"), L("data is lost or rollback fails", "veri kaybolursa ya da geri alma başarısızsa")],
    ], [3.6, 8, 5.4])
    h(d, L("9.1 Releases", "9.1 Sürümler"), 2)
    table(d, [L("Tag", "Etiket"), L("Date", "Tarih"), L("Content", "İçerik")], [
        ["v0.1.0", dt("10 Dec 2026"), L("booking, availability, cancel/end now, desk view, blocks", "rezervasyon, müsaitlik, iptal/erken bitir, masa görünümü, kapatmalar")],
        ["v0.2.0", dt("10 Dec 2026"), L("CR-01 daily quota, CR-02 lab approval", "CR-01 günlük kota, CR-02 lab onayı")],
        ["v0.3.0", dt("10 Dec 2026"), L("CR-03 capacity, cancel reason, closed rooms, one place; CR-04 review fixes", "CR-03 kapasite, iptal gerekçesi, kapalı oda, tek yer; CR-04 inceleme düzeltmeleri")],
        ["v1.0.0", dt("19 Dec 2026, 21:33 UTC"), L("CR-05…CR-10, the members' own cycles; final release", "CR-05…CR-10, üyelerin kendi döngüleri; final sürümü")],
    ], [2, 4, 11])
    para(d, L("The images of v0.1.0…v0.3.0 were never published: their release runs failed on DEF-13. v1.0.0 is the first "
              "release that went through the full pipeline.",
              "v0.1.0…v0.3.0 imajları hiç yayımlanamadı: sürüm koşuları DEF-13 yüzünden düştü. v1.0.0 tüm hattan geçen "
              "ilk sürümdür."))
    h(d, L("9.2 Release v1.0.0 and rollback drill", "9.2 v1.0.0 sürümü ve geri alma tatbikatı"), 2)
    table(d, [L("Step", "Adım"), L("Result", "Sonuç")], [
        [L("Build and test (run 50542493818)", "Derleme ve test (run 50542493818)"), L("89 unit + 94 integration tests, 0 failed", "89 birim + 94 entegrasyon testi, 0 hata")],
        [L("Package", "Paketleme"), "ghcr.io/sessizmuezzin/nook:v1.0.0, :sha-fed27be"],
        [L("Deploy to the test environment", "Test ortamına dağıtım"), L("healthy after 29 s (NFR-04 limit 90 s)", "29 sn'de sağlıklı (NFR-04 sınırı 90 sn)")],
        [L("Acceptance against the deployed release", "Dağıtılan sürüme karşı kabul"), L("smoke test + 5 acceptance tests passed; NFR-01 p95 92 ms", "duman testi + 5 kabul testi geçti; NFR-01 p95 92 ms")],
        [L("Drill 1: deploy previous sha-2ad7368", "Tatbikat 1: önceki sha-2ad7368 dağıtımı"), L("healthy after 27 s; a booking is created", "27 sn'de sağlıklı; bir rezervasyon oluşturulur")],
        [L("Drill 2: upgrade to v1.0.0", "Tatbikat 2: v1.0.0'a yükseltme"), L("healthy after 14 s; the booking is still there", "14 sn'de sağlıklı; rezervasyon duruyor")],
        [L("Drill 3: broken release (wrong database URL)", "Tatbikat 3: bozuk sürüm (yanlış veritabanı adresi)"), L("health check failed, automatic rollback after 75 s", "sağlık kontrolü düştü, 75 sn'de otomatik geri alma")],
        [L("Drill 4: manual rollback to sha-2ad7368", "Tatbikat 4: sha-2ad7368'e elle geri dönüş"), L("older code starts on the newer schema; booking kept – PASSED", "eski kod yeni şemada açılıyor; rezervasyon korundu – GEÇTİ")],
    ], [7, 10])
    para(d, L("Raw logs: evidence/operations/rollback-drill-v1.0.0.txt and rollback-drill-2026-12-15.txt (earlier drill, "
              "run 49411962294, rollback after 73 s).",
              "Ham loglar: evidence/operations/rollback-drill-v1.0.0.txt ve rollback-drill-2026-12-15.txt (önceki "
              "tatbikat, run 49411962294, 73 sn'de geri alma)."))
    para(d, L("Independent setup: following only setup-guide.md, a third party set up Nook in about 67 s on JDK 27.0.1 "
              "(19 Dec 2026, guide v1.2); an earlier attempt by an AI agent took 203 s and led to fixes in guide v1.1.",
              "Bağımsız kurulum: yalnızca setup-guide.md'yi izleyen üçüncü bir kişi Nook'u JDK 27.0.1'de yaklaşık 67 "
              "sn'de kurdu (19 Ara 2026, rehber v1.2); bir yapay zekâ ajanının önceki denemesi 203 sn sürdü ve rehberde "
              "v1.1 düzeltmelerine yol açtı."))

    # ---------------------------------------------------------------- 10 process
    h(d, L("10. Process (Kanban)", "10. Süreç (Kanban)"))
    para(d, L("We followed Kanban [6] with the course rules [1]: a visible board, WIP limits and explicit policies per column.",
              "Ders kurallarıyla [1] Kanban [6] uyguladık: görünür pano, WIP sınırları ve her sütun için açık kurallar."))
    table(d, [L("Column", "Sütun"), L("Leave when", "Çıkış koşulu"), L("WIP limit", "WIP sınırı")], [
        ["Backlog", L("acceptance criteria written, client has seen it", "kabul ölçütleri yazıldı, müşteri gördü"), "–"],
        [L("Ready", "Hazır"), L("someone pulls it and creates the branch NOOK-n-…", "biri çekip NOOK-n-… dalını açtı"), "–"],
        [L("In Progress", "Devam"), L("PR opened with CI green", "CI yeşil ve PR açıldı"), "3"],
        [L("Review", "İnceleme"), L("one approving review by a non-author", "yazar olmayan birinden bir onay"), "2"],
        [L("Done", "Tamam"), L("PR merged", "PR birleştirildi"), "–"],
    ], [3, 11, 3])
    para(d, L("Definition of Done (version 1.3): acceptance criteria shown by automated tests; RED before GREEN for "
              "every rule; mvnw verify green in CI with the coverage gate; one approving review; SRS, traceability and "
              "change log updated; UI walkthrough for page changes; fault injection for characterization tests; full "
              "verify before a GREEN commit; independent review of time and per-person rules.",
              "Bitti Tanımı (sürüm 1.3): kabul ölçütleri otomatik testlerle gösterilir; her kuralda GREEN'den önce RED; "
              "CI'da kapsam kapısıyla mvnw verify yeşil; bir onaylı inceleme; SRS, izlenebilirlik ve değişiklik kaydı "
              "güncel; sayfa değişikliğinde arayüz turu; sonradan yazılan testlere hata enjeksiyonu; GREEN commit'inden "
              "önce tam verify; zaman ve kişi başı kurallarına bağımsız inceleme."))
    h(d, L("10.1 Flow metrics", "10.1 Akış ölçümleri"), 2)
    para(d, L(f"Measured with tools/flow_metrics.py from GitHub on {R['flow_date']}: {R['merged']} merged pull requests; "
              f"cycle time median {R['median_cycle']} (max 45.9 h); review wait median {R['median_wait']} (max 43.2 h); "
              "throughput 28 PRs in week 50 and 9 in week 51; WIP at the end 0.",
              "tools/flow_metrics.py ile 19 Ara 2026'da GitHub'dan ölçüldü: 37 birleştirilen PR; döngü süresi ortancası "
              "18,3 sa (en çok 45,9 sa); inceleme bekleme ortancası 1,9 sa (en çok 43,2 sa); haftalık çıktı 50. haftada "
              "28, 51. haftada 9 PR; sonda WIP 0."))
    para(d, L("Bottleneck: on 10 Dec twelve stacked pull requests (#9–#20) were opened at once and waited 38–40 h each "
              "for review. After we moved to one item per pull request with fixed reviewers, the member kits (#26–#28) "
              "waited 0.2–3.3 h.",
              "Darboğaz: 10 Ara'da birbirine bağlı on iki PR (#9–#20) aynı anda açıldı ve her biri incelemede 38–40 saat "
              "bekledi. PR başına tek iş ve sabit inceleyicilere geçince üye kitleri (#26–#28) 0,2–3,3 saat bekledi."))
    h(d, L("10.2 Process improvements", "10.2 Süreç iyileştirmeleri"), 2)
    table(d, ["", L("Problem → change", "Sorun → değişiklik"), L("Evidence", "Kanıt")], [
        ["P-1", L("DEF-01 passed 87 green tests → UI walkthrough with screenshots in the DoD", "DEF-01 87 yeşil testten geçti → DoD'ye ekran görüntülü arayüz turu"), "d30c0e9"],
        ["P-2", L("a test passed on its first run → fault injection proves it can fail", "test ilk koşuda geçti → hata enjeksiyonu düşebildiğini kanıtlıyor"), "FI-01, FI-02"],
        ["P-3", L("hand-written endpoint list → security test finds endpoints itself", "elle yazılmış uç listesi → güvenlik testi uçları kendi buluyor"), "SecurityNfrIT"],
        ["P-4", L("review queue of 38–40 h → one item per PR: median 1.9 h", "38–40 sa inceleme kuyruğu → PR başına tek iş: ortanca 1,9 sa"), "flow-metrics.md"],
        ["P-5", L("'verified' hid 3 defects → independent review before each release", "'doğrulandı' 3 hatayı gizledi → her sürümden önce bağımsız inceleme"), "validation-review.md"],
    ], [1.2, 11.8, 4])
    h(d, L("10.3 Deviations from the plan", "10.3 Plandan sapmalar"), 2)
    bullets(d, [
        L("Exclusion constraint replaced by a row lock (ADR-002).", "Dışlama kısıtı yerine satır kilidi kullanıldı (ADR-002)."),
        L("Both variants of the change challenge (quota and approval) were built, not one.", "Değişiklik görevinin iki seçeneği de (kota ve onay) yapıldı, yalnız biri değil."),
        L("Kits M-1…M-4 were implemented by the AI; members did their own cycles K-5…K-8 instead.", "M-1…M-4 kitlerini yapay zekâ uyguladı; üyeler bunun yerine kendi K-5…K-8 döngülerini yaptı."),
        L("The client answered in writing on 17 Dec 2026, after the rules were built, not in weeks 1–3.", "Müşteri 1–3. haftalarda değil, kurallar yapıldıktan sonra 17 Ara 2026'da yazılı cevap verdi."),
        L("Pull requests #23, #30, #33 and #34 were merged without a prior member review.", "#23, #30, #33 ve #34 numaralı PR'lar önceden üye incelemesi olmadan birleştirildi."),
    ])

    # ---------------------------------------------------------------- 11 risks
    h(d, L("11. Risks at the end", "11. Proje sonunda riskler"))
    table(d, ["", L("Risk", "Risk"), L("Status on 20 Dec 2026", "20 Ara 2026 durumu")], [
        ["R-1", L("concurrent bookings slip through", "eşzamanlı rezervasyonlar çakışır"), L("closed – row lock, 5/5 tests, FI-01", "kapandı – satır kilidi, 5/5 test, FI-01")],
        ["R-2", L("CI/Docker eats a week", "CI/Docker bir hafta yer"), L("closed – pipeline and drill green", "kapandı – hat ve tatbikat yeşil")],
        ["R-3", L("requirements vague (simulated client)", "gereksinimler belirsiz (canlandırılan müşteri)"), L("closed late – client answered on 17 Dec", "geç kapandı – müşteri 17 Ara'da cevapladı")],
        ["R-4", L("work piles up in Review", "iş İnceleme'de birikir"), L("closed – 0 open PRs, median wait 1.9 h", "kapandı – 0 açık PR, ortanca bekleme 1,9 sa")],
        ["R-5", L("one member does all the tests", "tüm testleri tek üye yazar"), L("reduced – every member owns one cycle; most code by one account with AI", "azaldı – her üyenin bir döngüsü var; kodun çoğu yapay zekâyla tek hesaptan")],
        ["R-6", L("scope creep", "kapsam kayması"), L("controlled – deferred list kept", "kontrolde – ertelenenler listesi korundu")],
        ["R-7", L("rollback breaks on migrations", "göçler yüzünden geri alma bozulur"), L("closed – two drills passed", "kapandı – iki tatbikat geçti")],
        ["R-8", L("members cannot defend AI-written work", "üyeler yapay zekâyla yazılan işi savunamaz"), L("open – demo rehearsal and defense preparation", "açık – demo provası ve savunma hazırlığı")],
        ["R-9", L("defects hidden behind 'verified'", "'doğrulandı' arkasında gizli hata"), L("reduced – two independent reviews", "azaldı – iki bağımsız inceleme")],
    ], [1.2, 6.3, 9.5])

    # ---------------------------------------------------------------- 12 meetings
    h(d, L("12. Meetings and client sessions", "12. Toplantılar ve müşteri oturumları"))
    titles_tr = {"Weeks 1–2": "1–2. haftalar", "Weeks 3–4": "3–4. haftalar", "Weeks 5–6": "5–6. haftalar"}
    for title, m in MEETINGS.items():
        h(d, L(title, titles_tr[title]), 2)
        pic_grid(d, [(MEETINGS_DIR / n, L(f"Meeting on {m['date']}", f"Toplantı: {dt(m['date'])}")) for n in m["images"]], 7.8)
        typ = m.get("type", "team meeting")
        dec = m.get("decisions", "no written notes were kept")
        typ_tr = {"team meeting": "ekip toplantısı", "team meeting with demo": "demolu ekip toplantısı"}[typ]
        dec_tr = ("Sunum ve kalan görevler konuşuldu; sahipler ve tarihler görev planından (kullanılabilirlik testi, "
                  "müşteri cevapları, doğrulama incelemesi, bağımsız kurulum, final paketi)") if "Presentation" in dec \
            else "yazılı not tutulmadı"
        table(d, [L("Participants", "Katılımcılar"), L("Type", "Tür"), L("Decisions / actions", "Kararlar / işler")],
              [[m["participants"].replace("4 of 4", L("4 of 4", "4/4")), L(typ, typ_tr), L(dec, dec_tr)]], [5.5, 3.5, 8])
    para(d, L("Client session: written answers on 17 Dec 2026 (GitHub issue #32). Independent review 2: Berra Söyler, "
              "19 Dec 2026 (screenshot in docs/meetings/validation-review-2026-12-19.png).",
              "Müşteri oturumu: 17 Ara 2026'da yazılı cevaplar (GitHub issue #32). Bağımsız inceleme 2: Berra Söyler, "
              "19 Ara 2026 (ekran görüntüsü docs/meetings/validation-review-2026-12-19.png)."))

    # ---------------------------------------------------------------- 13 contributions
    h(d, L("13. Contributions", "13. Katkılar"))
    para(d, L("Counted from GitHub: pull requests merged into main; a review is an approval or a written review comment.",
              "GitHub'dan sayıldı: main'e birleştirilen PR'lar; inceleme = onay ya da yazılı inceleme yorumu."))
    table(d, [L("Member", "Üye"), L("Own cycle", "Kendi döngüsü"), L("PRs authored", "Açtığı PR'lar"),
              L("PRs reviewed", "İncelediği PR'lar"), L("Other work", "Diğer işler")], [
        [TEAM[0][0], L("K-5 block horizon (17), with Claude", "K-5 kapatma sınırı (17), Claude ile"), "#1–#26, #30, #31, #34",
         "#27–#29, #36", L("flow keeper: meetings, Jira board, merges; most code and documents with Claude",
                           "akış sorumlusu: toplantılar, Jira panosu, birleştirmeler; kod ve belgelerin çoğu Claude ile")],
        [TEAM[1][0], L("K-6 pending limit (18), with Claude", "K-6 bekleme sınırı (18), Claude ile"), "#27, #33",
         "#1–#8, #21, #22, #24–#26, #31, #35", L("client role and written client session; usability test; found DEF-14",
                                                 "müşteri rolü ve yazılı müşteri oturumu; kullanılabilirlik testi; DEF-14'ü buldu")],
        [TEAM[2][0], L("K-7b end-now reason (22), with Gemini", "K-7b erken bitirme gerekçesi (22), Gemini ile"), "#29, #35, #36, #37",
         "#16–#20, #38", L("client session record; validation review 2", "müşteri oturumu kaydı; doğrulama incelemesi 2")],
        [TEAM[3][0], L("K-8 started block (19), with Gemini", "K-8 başlamış kapatma (19), Gemini ile"), "#28, #38",
         "#9–#15, #30, #37", L("demo in the 16 Dec meeting; usability observer; independent setup record",
                               "16 Ara toplantısında demo; kullanılabilirlik gözlemcisi; bağımsız kurulum kaydı")],
    ], [2.8, 3.6, 2.6, 3, 5])

    # ---------------------------------------------------------------- 14 limitations
    h(d, L("14. Limitations and future work", "14. Sınırlar ve gelecek çalışmalar"))
    bullets(d, [
        L("NFR-06 not met: make the cancel step clearer and repeat the test with three new users.", "NFR-06 karşılanmadı: iptal adımını belirginleştirip testi üç yeni kullanıcıyla tekrarlamak."),
        L("The quota is per student, so a group can combine its members' quotas (A-06).", "Kota öğrenci başına; bir grup üyelerinin kotalarını birleştirebilir (A-06)."),
        L("A lapsed lab request still shows 'pending approval' in the student's list.", "Süresi dolmuş lab isteği öğrencinin listesinde hâlâ 'onay bekliyor' görünüyor."),
        L("Demo accounts exist in every environment – acceptable only for synthetic test data.", "Demo hesapları her ortamda var – yalnızca sentetik test verisi için kabul edilebilir."),
        L("HTTP Basic sends the password with each request – production needs HTTPS (ADR-003).", "HTTP Basic şifreyi her istekte gönderir – üretimde HTTPS gerekir (ADR-003)."),
        L("Rollback below v0.2.0 cannot read PENDING_APPROVAL/REJECTED rows.", "v0.2.0'ın altına geri dönüş PENDING_APPROVAL/REJECTED satırlarını okuyamaz."),
        L("Next features named by the client: no-show tracking and notifications.", "Müşterinin istediği sonraki özellikler: gelmeyen takibi ve bildirimler."),
    ])

    # ---------------------------------------------------------------- 15 lessons
    h(d, L("15. Lessons learned", "15. Öğrendiklerimiz"))
    bullets(d, [
        L("Talk to the client in week 1. Our answers came after the rules were built, so they could not shape them.",
          "Müşteriyle ilk hafta konuşun. Cevaplar kurallar yapıldıktan sonra geldi, bu yüzden kuralları şekillendiremedi."),
        L("Green tests are not proof. Reviews found five defects behind green tests; fault injection showed which tests could fail at all.",
          "Yeşil test kanıt değildir. İncelemeler yeşil testlerin arkasında beş hata buldu; hata enjeksiyonu hangi testlerin gerçekten düşebildiğini gösterdi."),
        L("Small pull requests flow. Twelve stacked PRs waited 40 hours; single items waited about two.",
          "Küçük PR akar. Birbirine bağlı on iki PR 40 saat bekledi; tek işler yaklaşık iki saat."),
        L("A pipeline must fail loudly. DEF-14 showed a green check although no test ran.",
          "Hat yüksek sesle düşmeli. DEF-14, hiç test koşmadan yeşil görünen bir kontrolü gösterdi."),
        L("Test with users early. One test at the end left no time to fix what it found.",
          "Kullanıcıyla erken test edin. Sona bırakılan tek test, bulduğunu düzeltmeye zaman bırakmadı."),
    ])

    # ---------------------------------------------------------------- 16 quick start
    h(d, L("16. Quick-start guide", "16. Hızlı başlangıç"))
    para(d, L("Developer mode (JDK 21+): mvnw.cmd verify, then mvnw.cmd spring-boot:run (Linux/macOS: ./mvnw …), open "
              "http://localhost:8080. Docker mode: docker compose up -d. Accounts: ayse, mert, zeynep, emre (students), "
              "desk (staff); password nook-demo. Full guide: docs/operations/setup-guide.md.",
              "Geliştirici modu (JDK 21+): mvnw.cmd verify, sonra mvnw.cmd spring-boot:run (Linux/macOS: ./mvnw …), "
              "http://localhost:8080 adresini açın. Docker modu: docker compose up -d. Hesaplar: ayse, mert, zeynep, "
              "emre (öğrenci), desk (görevli); şifre nook-demo. Tam rehber: docs/operations/setup-guide.md."))

    # ---------------------------------------------------------------- references
    h(d, L("References", "Kaynakça"))
    refs = [
        ("Software Engineering Semester Project 2026 Fall – course guide (§3 requirements, §6 reviews, §7–§8 testing "
         "and delivery, §13 Topic 1 change challenge).",
         "Software Engineering Semester Project 2026 Fall – ders rehberi (§3 gereksinimler, §6 incelemeler, §7–§8 test "
         "ve teslim, §13 Konu 1 değişiklik görevi)."),
        ("Nook team, “Nook – booking a study room without walking the corridors”, project proposal, Nov 2026.",
         "Nook ekibi, “Nook – booking a study room without walking the corridors”, proje teklifi, Kas 2026."),
        ("I. Sommerville, Software Engineering, 10th ed., Pearson, 2016 – Chapter 4, requirements engineering "
         "(structure of our SRS).",
         "I. Sommerville, Software Engineering, 10. baskı, Pearson, 2016 – 4. bölüm, gereksinim mühendisliği "
         "(SRS'imizin yapısı)."),
        ("ISO/IEC/IEEE 29148:2018, Systems and software engineering – Life cycle processes – Requirements engineering "
         "(used as a checklist for requirement quality, not as a compliance claim).",
         "ISO/IEC/IEEE 29148:2018, Systems and software engineering – Life cycle processes – Requirements engineering "
         "(gereksinim kalitesi için kontrol listesi olarak kullanıldı; uyumluluk iddiası yoktur)."),
        ("K. Beck, Test-Driven Development: By Example, Addison-Wesley, 2002 (red–green–refactor cycle).",
         "K. Beck, Test-Driven Development: By Example, Addison-Wesley, 2002 (kırmızı–yeşil–yeniden düzenleme döngüsü)."),
        ("D. J. Anderson, Kanban: Successful Evolutionary Change for Your Technology Business, Blue Hole Press, 2010 "
         "(WIP limits, explicit policies, flow metrics).",
         "D. J. Anderson, Kanban: Successful Evolutionary Change for Your Technology Business, Blue Hole Press, 2010 "
         "(WIP sınırları, açık kurallar, akış ölçümleri)."),
        ("Spring Boot reference documentation, https://docs.spring.io/spring-boot/",
         "Spring Boot başvuru belgeleri, https://docs.spring.io/spring-boot/"),
        ("JUnit 5 user guide, https://junit.org/junit5/docs/current/user-guide/",
         "JUnit 5 kullanıcı rehberi, https://junit.org/junit5/docs/current/user-guide/"),
        ("Flyway documentation, https://documentation.red-gate.com/flyway", "Flyway belgeleri, https://documentation.red-gate.com/flyway"),
        ("JaCoCo documentation, https://www.jacoco.org/jacoco/trunk/doc/", "JaCoCo belgeleri, https://www.jacoco.org/jacoco/trunk/doc/"),
        ("GitHub Actions documentation, https://docs.github.com/actions", "GitHub Actions belgeleri, https://docs.github.com/actions"),
        ("Docker Compose documentation, https://docs.docker.com/compose/", "Docker Compose belgeleri, https://docs.docker.com/compose/"),
        ("Project repository (code, documents, evidence, CI runs): https://github.com/SessizMuezzin/nook; "
         "board: Jira project NOOK, https://nook-swe.atlassian.net",
         "Proje deposu (kod, belgeler, kanıtlar, CI koşuları): https://github.com/SessizMuezzin/nook; "
         "pano: Jira NOOK projesi, https://nook-swe.atlassian.net"),
    ]
    for i, (en, tr) in enumerate(refs, 1):
        q = d.add_paragraph()
        q.paragraph_format.left_indent = Cm(0.8)
        q.paragraph_format.first_line_indent = Cm(-0.8)
        q.add_run(f"[{i}]  ").bold = True
        q.add_run(L(en, tr))

    # ---------------------------------------------------------------- AI
    h(d, L("Use of AI assistance", "Yapay zekâ kullanımı"))
    para(d, L("We used AI assistants: Claude (Anthropic) wrote most of the code, tests and first drafts of the documents; "
              "Umut Türk and Sema Çakıcı used Gemini for their own cycles. Every test, fault injection and pipeline run "
              "reported here is a real run whose raw output is in the repository; commits made with Claude carry a "
              "Co-Authored-By trailer. Meetings, the usability test, "
              "review 2 and the second setup attempt were done by people. The client's written answers were drafted by Claude from "
              "the implemented rules and posted by Sinem Işık as the client. Details per work item: docs/process/ai-usage.md.",
              "Yapay zekâ asistanları kullandık: kodun, testlerin ve belgelerin ilk taslaklarının çoğunu Claude "
              "(Anthropic) yazdı; Umut Türk ve Sema Çakıcı kendi döngüleri için Gemini kullandı. Burada anlatılan her "
              "test, hata enjeksiyonu ve hat koşusu gerçektir ve ham çıktısı depodadır; Claude ile yapılan commit'lerde "
              "Co-Authored-By satırı vardır. Toplantılar, kullanılabilirlik testi, inceleme 2 ve "
              "ikinci kurulum denemesi insanlar tarafından yapıldı. Müşterinin yazılı cevaplarını Claude uygulanmış kurallardan "
              "taslak olarak yazdı, Sinem Işık müşteri olarak yayımladı. İş bazında ayrıntı: "
              "docs/process/ai-usage.md."))
    h(d, L("Appendix: where to find the evidence", "Ek: kanıtlar nerede"), 1)
    para(d, L("docs/evidence-index.md maps every grading item to its file, commit or run.",
              "docs/evidence-index.md her puanlama maddesini dosyasına, commit'ine veya koşusuna bağlar."))
    return d


if __name__ == "__main__":
    targets = sys.argv[1:] or ["en", "tr"]
    for lang in targets:
        name = "Nook-Final-Report.docx" if lang == "en" else "Nook-Final-Report-TR.docx"
        report(lang).save(OUT / name)
        print("wrote", OUT / name)
